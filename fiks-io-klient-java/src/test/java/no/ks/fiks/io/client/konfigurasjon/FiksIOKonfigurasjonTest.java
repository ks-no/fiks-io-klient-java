package no.ks.fiks.io.client.konfigurasjon;

import no.ks.fiks.io.client.TestUtil;
import no.ks.fiks.io.client.model.KontoId;
import org.junit.jupiter.api.Test;

import java.security.KeyStore;
import java.security.PrivateKey;
import java.util.Arrays;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FiksIOKonfigurasjonTest {

    @Test
    void defaultProdConfiguration() {
        final String clientId = UUID.randomUUID().toString();
        final UUID integrationId = UUID.randomUUID();
        final String integrationPassword = UUID.randomUUID().toString();
        final PrivateKey privateKey1 = TestUtil.generatePrivateKey();
        final PrivateKey privateKey2 = TestUtil.generateDifferentPrivateKey();
        final UUID kontoId = UUID.randomUUID();
        final String keyStorePassword = UUID.randomUUID().toString();
        final String keyAlias = UUID.randomUUID().toString();
        final String keyPassword = UUID.randomUUID().toString();
        final KeyStore keyStore = TestUtil.readAliceVirksomhetssertifikat();

        final FiksIOKonfigurasjon fiksIOKonfigurasjon = FiksIOKonfigurasjon.defaultProdConfiguration(
            clientId,
            integrationId,
            integrationPassword,
            KontoKonfigurasjon.builder()
                .kontoId(new KontoId(kontoId))
                .privateNokler(Arrays.asList(privateKey1))
                .privatNokkel(privateKey2)
                .build(),
            VirksomhetssertifikatKonfigurasjon.builder()
                .keyAlias(keyAlias)
                .keyPassword(keyPassword)
                .keyStore(keyStore)
                .keyStorePassword(keyStorePassword)
                .build());

        assertEquals(clientId, fiksIOKonfigurasjon.getFiksIntegrasjonKonfigurasjon().getIdPortenKonfigurasjon().getKlientId());
        assertEquals(integrationId, fiksIOKonfigurasjon.getFiksIntegrasjonKonfigurasjon().getIntegrasjonId());
        assertEquals(integrationPassword, fiksIOKonfigurasjon.getFiksIntegrasjonKonfigurasjon().getIntegrasjonPassord());
        assertEquals(privateKey1, fiksIOKonfigurasjon.getKontoKonfigurasjon().getPrivateNokler().get(0));
        assertEquals(privateKey2, fiksIOKonfigurasjon.getKontoKonfigurasjon().getPrivateNokler().get(1));
        assertEquals(kontoId, fiksIOKonfigurasjon.getKontoKonfigurasjon().getKontoId().getUuid());
        assertEquals(keyStorePassword, fiksIOKonfigurasjon.getVirksomhetssertifikatKonfigurasjon().getKeyStorePassword());
        assertEquals(keyAlias, fiksIOKonfigurasjon.getVirksomhetssertifikatKonfigurasjon().getKeyAlias());
        assertEquals(keyPassword, fiksIOKonfigurasjon.getVirksomhetssertifikatKonfigurasjon().getKeyPassword());
        assertEquals(keyStore, fiksIOKonfigurasjon.getVirksomhetssertifikatKonfigurasjon().getKeyStore());

        assertEquals("api.fiks.ks.no", fiksIOKonfigurasjon.getFiksApiKonfigurasjon().getHost());
        assertEquals(443, fiksIOKonfigurasjon.getFiksApiKonfigurasjon().getPort());
        assertEquals("io.fiks.ks.no", fiksIOKonfigurasjon.getAmqpKonfigurasjon().getHost());
        assertEquals(5671, fiksIOKonfigurasjon.getAmqpKonfigurasjon().getPort());
    }

    @Test
    void defaultTestConfiguration() {
        final String clientId = UUID.randomUUID().toString();
        final UUID integrationId = UUID.randomUUID();
        final String integrationPassword = UUID.randomUUID().toString();
        final PrivateKey privateKey = TestUtil.generatePrivateKey();
        final UUID kontoId = UUID.randomUUID();
        final String keyStorePassword = UUID.randomUUID().toString();
        final String keyAlias = UUID.randomUUID().toString();
        final String keyPassword = UUID.randomUUID().toString();
        final KeyStore keyStore = TestUtil.readAliceVirksomhetssertifikat();

        final FiksIOKonfigurasjon fiksIOKonfigurasjon = FiksIOKonfigurasjon.defaultTestConfiguration(
            clientId,
            integrationId,
            integrationPassword,
            KontoKonfigurasjon.builder()
                .kontoId(new KontoId(kontoId))
                .privatNokkel(privateKey)
                .build(),
            VirksomhetssertifikatKonfigurasjon.builder()
                .keyAlias(keyAlias)
                .keyPassword(keyPassword)
                .keyStore(keyStore)
                .keyStorePassword(keyStorePassword)
                .build());

        assertEquals(clientId, fiksIOKonfigurasjon.getFiksIntegrasjonKonfigurasjon().getIdPortenKonfigurasjon().getKlientId());
        assertEquals(integrationId, fiksIOKonfigurasjon.getFiksIntegrasjonKonfigurasjon().getIntegrasjonId());
        assertEquals(integrationPassword, fiksIOKonfigurasjon.getFiksIntegrasjonKonfigurasjon().getIntegrasjonPassord());
        assertEquals(privateKey, fiksIOKonfigurasjon.getKontoKonfigurasjon().getPrivateNokler().get(0));
        assertEquals(kontoId, fiksIOKonfigurasjon.getKontoKonfigurasjon().getKontoId().getUuid());
        assertEquals(keyStorePassword, fiksIOKonfigurasjon.getVirksomhetssertifikatKonfigurasjon().getKeyStorePassword());
        assertEquals(keyAlias, fiksIOKonfigurasjon.getVirksomhetssertifikatKonfigurasjon().getKeyAlias());
        assertEquals(keyPassword, fiksIOKonfigurasjon.getVirksomhetssertifikatKonfigurasjon().getKeyPassword());
        assertEquals(keyStore, fiksIOKonfigurasjon.getVirksomhetssertifikatKonfigurasjon().getKeyStore());

        assertEquals("api.fiks.test.ks.no", fiksIOKonfigurasjon.getFiksApiKonfigurasjon().getHost());
        assertEquals(443, fiksIOKonfigurasjon.getFiksApiKonfigurasjon().getPort());
        assertEquals("io.fiks.test.ks.no", fiksIOKonfigurasjon.getAmqpKonfigurasjon().getHost());
        assertEquals(5671, fiksIOKonfigurasjon.getAmqpKonfigurasjon().getPort());
    }

    @Test
    void defaultProdConfigurationMedAsymmetriskNokkel() {
        final AsymmetriskNokkelKonfigurasjon asymmetriskNokkelKonfigurasjon = asymmetriskNokkelKonfigurasjon();

        final FiksIOKonfigurasjon fiksIOKonfigurasjon = FiksIOKonfigurasjon.defaultProdConfiguration(
            UUID.randomUUID().toString(),
            UUID.randomUUID(),
            UUID.randomUUID().toString(),
            kontoKonfigurasjon(),
            virksomhetssertifikatKonfigurasjon(),
            asymmetriskNokkelKonfigurasjon);

        assertSame(asymmetriskNokkelKonfigurasjon, fiksIOKonfigurasjon.getAsymmetriskNokkelKonfigurasjon());
        assertEquals("https://maskinporten.no/token", fiksIOKonfigurasjon.getFiksIntegrasjonKonfigurasjon().getIdPortenKonfigurasjon().getAccessTokenUri());
        assertEquals("https://maskinporten.no/", fiksIOKonfigurasjon.getFiksIntegrasjonKonfigurasjon().getIdPortenKonfigurasjon().getIdPortenAudience());
    }

    @Test
    void defaultTestConfigurationMedAsymmetriskNokkel() {
        final AsymmetriskNokkelKonfigurasjon asymmetriskNokkelKonfigurasjon = asymmetriskNokkelKonfigurasjon();

        final FiksIOKonfigurasjon fiksIOKonfigurasjon = FiksIOKonfigurasjon.defaultTestConfiguration(
            UUID.randomUUID().toString(),
            UUID.randomUUID(),
            UUID.randomUUID().toString(),
            kontoKonfigurasjon(),
            virksomhetssertifikatKonfigurasjon(),
            asymmetriskNokkelKonfigurasjon);

        assertSame(asymmetriskNokkelKonfigurasjon, fiksIOKonfigurasjon.getAsymmetriskNokkelKonfigurasjon());
        assertEquals("https://test.maskinporten.no/token", fiksIOKonfigurasjon.getFiksIntegrasjonKonfigurasjon().getIdPortenKonfigurasjon().getAccessTokenUri());
        assertEquals("https://test.maskinporten.no/", fiksIOKonfigurasjon.getFiksIntegrasjonKonfigurasjon().getIdPortenKonfigurasjon().getIdPortenAudience());
    }

    @Test
    void defaultConfigurationUtenAsymmetriskNokkelBrukerVirksomhetssertifikat() {
        final FiksIOKonfigurasjon fiksIOKonfigurasjon = FiksIOKonfigurasjon.defaultTestConfiguration(
            UUID.randomUUID().toString(),
            UUID.randomUUID(),
            UUID.randomUUID().toString(),
            kontoKonfigurasjon(),
            virksomhetssertifikatKonfigurasjon());

        assertNull(fiksIOKonfigurasjon.getAsymmetriskNokkelKonfigurasjon());
    }

    @Test
    void defaultConfigurationMedAsymmetriskNokkelAvviserNull() {
        final String klientId = UUID.randomUUID().toString();
        final UUID integrasjonId = UUID.randomUUID();
        final String integrasjonPassord = UUID.randomUUID().toString();
        final KontoKonfigurasjon kontoKonfigurasjon = kontoKonfigurasjon();
        final VirksomhetssertifikatKonfigurasjon virksomhetssertifikatKonfigurasjon = virksomhetssertifikatKonfigurasjon();

        assertThrows(NullPointerException.class, () -> FiksIOKonfigurasjon.defaultProdConfiguration(
            klientId, integrasjonId, integrasjonPassord, kontoKonfigurasjon, virksomhetssertifikatKonfigurasjon, null));
        assertThrows(NullPointerException.class, () -> FiksIOKonfigurasjon.defaultTestConfiguration(
            klientId, integrasjonId, integrasjonPassord, kontoKonfigurasjon, virksomhetssertifikatKonfigurasjon, null));
    }

    @Test
    void prodOgTestGirNyBuilderForHvertKall() {
        assertNotSame(IdPortenKonfigurasjon.prod(), IdPortenKonfigurasjon.prod());
        assertNotSame(IdPortenKonfigurasjon.test(), IdPortenKonfigurasjon.test());
    }

    private static KontoKonfigurasjon kontoKonfigurasjon() {
        return KontoKonfigurasjon.builder()
            .kontoId(new KontoId(UUID.randomUUID()))
            .privatNokkel(TestUtil.generatePrivateKey())
            .build();
    }

    private static VirksomhetssertifikatKonfigurasjon virksomhetssertifikatKonfigurasjon() {
        return VirksomhetssertifikatKonfigurasjon.builder()
            .keyAlias("et alias")
            .keyPassword("PASSWORD")
            .keyStore(TestUtil.readAliceVirksomhetssertifikat())
            .keyStorePassword("PASSWORD")
            .build();
    }

    private static AsymmetriskNokkelKonfigurasjon asymmetriskNokkelKonfigurasjon() {
        return AsymmetriskNokkelKonfigurasjon.builder()
            .privatNokkel(TestUtil.generatePrivateKey())
            .keyIdentifier("min-key-id")
            .build();
    }
}