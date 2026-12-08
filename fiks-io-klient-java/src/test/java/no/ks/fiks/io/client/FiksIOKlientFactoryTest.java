package no.ks.fiks.io.client;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import no.ks.fiks.io.client.FiksIOKlientFactory.MaskinportenNokkel;
import no.ks.fiks.io.client.konfigurasjon.AsymmetriskNokkelKonfigurasjon;
import no.ks.fiks.io.client.konfigurasjon.FiksApiKonfigurasjon;
import no.ks.fiks.io.client.konfigurasjon.FiksIOKonfigurasjon;
import no.ks.fiks.io.client.konfigurasjon.FiksIntegrasjonKonfigurasjon;
import no.ks.fiks.io.client.konfigurasjon.IdPortenKonfigurasjon;
import no.ks.fiks.io.client.konfigurasjon.KontoKonfigurasjon;
import no.ks.fiks.io.client.konfigurasjon.VirksomhetssertifikatKonfigurasjon;
import no.ks.fiks.io.client.model.KontoId;
import org.junit.jupiter.api.Test;

import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.util.Arrays;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FiksIOKlientFactoryTest {

    private static KontoKonfigurasjon kontoKonfigurasjon() {
        return KontoKonfigurasjon.builder()
            .kontoId(new KontoId(UUID.randomUUID()))
            .privateNokler(Arrays.asList(TestUtil.generatePrivateKey()))
            .build();
    }

    private static VirksomhetssertifikatKonfigurasjon virksomhetssertifikatKonfigurasjon() {
        return VirksomhetssertifikatKonfigurasjon.builder()
            .keyStorePassword("PASSWORD")
            .keyStore(TestUtil.readAliceVirksomhetssertifikat())
            .keyAlias("et alias")
            .keyPassword("PASSWORD")
            .build();
    }

    private static FiksIntegrasjonKonfigurasjon fiksIntegrasjonKonfigurasjon() {
        return FiksIntegrasjonKonfigurasjon.builder()
            .integrasjonId(UUID.randomUUID())
            .integrasjonPassord(UUID.randomUUID().toString())
            .idPortenKonfigurasjon(IdPortenKonfigurasjon.builder()
                .accessTokenUri("http://localhost")
                .idPortenAudience("audience")
                .klientId(UUID.randomUUID().toString())
                .build())
            .build();
    }

    private static PrivateKey nyPrivatNokkel() {
        try {
            final KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            return generator.generateKeyPair().getPrivate();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void build() {
        final FiksApiKonfigurasjon fiksApiKonfigurasjon = FiksApiKonfigurasjon.builder()
            .host("localhost")
            .port(9190)
            .build();
        final FiksIOKonfigurasjon fiksIOKonfigurasjon = FiksIOKonfigurasjon.builder()
            .kontoKonfigurasjon(kontoKonfigurasjon())
            .virksomhetssertifikatKonfigurasjon(virksomhetssertifikatKonfigurasjon())
            .fiksIntegrasjonKonfigurasjon(fiksIntegrasjonKonfigurasjon())
            .fiksApiKonfigurasjon(fiksApiKonfigurasjon)
            .build();
        assertThrows(RuntimeException.class, () -> new FiksIOKlientFactory(fiksIOKonfigurasjon).build());
    }

    @Test
    void hentMaskinportenNokkelBrukerVirksomhetssertifikatUtenAsymmetriskNokkel() {
        final FiksIOKonfigurasjon fiksIOKonfigurasjon = FiksIOKonfigurasjon.builder()
            .kontoKonfigurasjon(kontoKonfigurasjon())
            .virksomhetssertifikatKonfigurasjon(virksomhetssertifikatKonfigurasjon())
            .fiksIntegrasjonKonfigurasjon(fiksIntegrasjonKonfigurasjon())
            .build();

        final MaskinportenNokkel maskinportenNokkel = FiksIOKlientFactory.hentMaskinportenNokkel(fiksIOKonfigurasjon);

        assertNotNull(maskinportenNokkel.privatNokkel());
        final JWSHeader jwsHeader = maskinportenNokkel.jwsHeaderProvider().buildJWSHeader();
        assertEquals(JWSAlgorithm.RS256, jwsHeader.getAlgorithm());
        assertEquals(1, jwsHeader.getX509CertChain().size());
        assertNull(jwsHeader.getKeyID());
    }

    @Test
    void hentMaskinportenNokkelBrukerAsymmetriskNokkelNarDenErSatt() {
        final PrivateKey privatNokkel = nyPrivatNokkel();
        final FiksIOKonfigurasjon fiksIOKonfigurasjon = FiksIOKonfigurasjon.builder()
            .kontoKonfigurasjon(kontoKonfigurasjon())
            .virksomhetssertifikatKonfigurasjon(virksomhetssertifikatKonfigurasjon())
            .fiksIntegrasjonKonfigurasjon(fiksIntegrasjonKonfigurasjon())
            .asymmetriskNokkelKonfigurasjon(AsymmetriskNokkelKonfigurasjon.builder()
                .privatNokkel(privatNokkel)
                .keyIdentifier("min-key-id")
                .build())
            .build();

        final MaskinportenNokkel maskinportenNokkel = FiksIOKlientFactory.hentMaskinportenNokkel(fiksIOKonfigurasjon);

        assertSame(privatNokkel, maskinportenNokkel.privatNokkel());
        final JWSHeader jwsHeader = maskinportenNokkel.jwsHeaderProvider().buildJWSHeader();
        assertEquals(JWSAlgorithm.RS256, jwsHeader.getAlgorithm());
        assertEquals("min-key-id", jwsHeader.getKeyID());
        assertNull(jwsHeader.getX509CertChain());
    }

    @Test
    void hentMaskinportenNokkelFeilerMedUkjentKeyAlias() {
        final FiksIOKonfigurasjon fiksIOKonfigurasjon = FiksIOKonfigurasjon.builder()
            .kontoKonfigurasjon(kontoKonfigurasjon())
            .virksomhetssertifikatKonfigurasjon(VirksomhetssertifikatKonfigurasjon.builder()
                .keyStorePassword("PASSWORD")
                .keyStore(TestUtil.readAliceVirksomhetssertifikat())
                .keyAlias("ukjent alias")
                .keyPassword("PASSWORD")
                .build())
            .fiksIntegrasjonKonfigurasjon(fiksIntegrasjonKonfigurasjon())
            .build();

        final IllegalStateException feil = assertThrows(IllegalStateException.class, () -> FiksIOKlientFactory.hentMaskinportenNokkel(fiksIOKonfigurasjon));
        assertTrue(feil.getMessage().contains("'ukjent alias'"));
    }

    @Test
    void hentMaskinportenNokkelFeilerNarAliasBareHarSertifikat() throws Exception {
        final KeyStore aliceKeyStore = TestUtil.readAliceVirksomhetssertifikat();
        final KeyStore keyStoreUtenPrivatNokkel = KeyStore.getInstance("PKCS12");
        keyStoreUtenPrivatNokkel.load(null, null);
        keyStoreUtenPrivatNokkel.setCertificateEntry("bare sertifikat", aliceKeyStore.getCertificate("et alias"));

        final FiksIOKonfigurasjon fiksIOKonfigurasjon = FiksIOKonfigurasjon.builder()
            .kontoKonfigurasjon(kontoKonfigurasjon())
            .virksomhetssertifikatKonfigurasjon(VirksomhetssertifikatKonfigurasjon.builder()
                .keyStorePassword("PASSWORD")
                .keyStore(keyStoreUtenPrivatNokkel)
                .keyAlias("bare sertifikat")
                .keyPassword("PASSWORD")
                .build())
            .fiksIntegrasjonKonfigurasjon(fiksIntegrasjonKonfigurasjon())
            .build();

        final IllegalStateException feil = assertThrows(IllegalStateException.class, () -> FiksIOKlientFactory.hentMaskinportenNokkel(fiksIOKonfigurasjon));
        assertTrue(feil.getMessage().contains("privat nøkkel"));
        assertTrue(feil.getMessage().contains("'bare sertifikat'"));
    }

}
