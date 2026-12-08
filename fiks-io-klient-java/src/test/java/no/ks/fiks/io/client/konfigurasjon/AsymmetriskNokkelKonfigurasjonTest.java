package no.ks.fiks.io.client.konfigurasjon;

import no.ks.fiks.io.client.TestUtil;
import org.junit.jupiter.api.Test;

import java.security.PrivateKey;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AsymmetriskNokkelKonfigurasjonTest {

    private final PrivateKey privatNokkel = TestUtil.generatePrivateKey();

    @Test
    void byggerMedPrivatNokkelOgKeyIdentifier() {
        final AsymmetriskNokkelKonfigurasjon konfigurasjon = AsymmetriskNokkelKonfigurasjon.builder()
            .privatNokkel(privatNokkel)
            .keyIdentifier("min-key-id")
            .build();

        assertEquals(privatNokkel, konfigurasjon.getPrivatNokkel());
        assertEquals("min-key-id", konfigurasjon.getKeyIdentifier());
    }

    @Test
    void avviserManglendeKeyIdentifier() {
        final AsymmetriskNokkelKonfigurasjon.AsymmetriskNokkelKonfigurasjonBuilder builder = AsymmetriskNokkelKonfigurasjon.builder()
            .privatNokkel(privatNokkel);

        assertThrows(NullPointerException.class, builder::build);
    }

    @Test
    void avviserTomKeyIdentifier() {
        for (final String keyIdentifier : new String[]{"", " ", "\t\n"}) {
            final AsymmetriskNokkelKonfigurasjon.AsymmetriskNokkelKonfigurasjonBuilder builder = AsymmetriskNokkelKonfigurasjon.builder()
                .privatNokkel(privatNokkel)
                .keyIdentifier(keyIdentifier);

            assertThrows(IllegalArgumentException.class, builder::build, "keyIdentifier='" + keyIdentifier + "'");
        }
    }

    @Test
    void avviserKeyIdentifierMedMellomromForstEllerSist() {
        for (final String keyIdentifier : new String[]{" min-key-id", "min-key-id ", "min-key-id\n", "\tmin-key-id"}) {
            final AsymmetriskNokkelKonfigurasjon.AsymmetriskNokkelKonfigurasjonBuilder builder = AsymmetriskNokkelKonfigurasjon.builder()
                .privatNokkel(privatNokkel)
                .keyIdentifier(keyIdentifier);

            final IllegalArgumentException feil = assertThrows(IllegalArgumentException.class, builder::build, "keyIdentifier='" + keyIdentifier + "'");
            assertTrue(feil.getMessage().contains("først eller sist"));
        }
    }

    @Test
    void avviserManglendePrivatNokkel() {
        final AsymmetriskNokkelKonfigurasjon.AsymmetriskNokkelKonfigurasjonBuilder builder = AsymmetriskNokkelKonfigurasjon.builder()
            .keyIdentifier("min-key-id");

        assertThrows(NullPointerException.class, builder::build);
    }

    @Test
    void toStringSkjulerPrivatNokkel() {
        final String tekst = AsymmetriskNokkelKonfigurasjon.builder()
            .privatNokkel(privatNokkel)
            .keyIdentifier("min-key-id")
            .build()
            .toString();

        assertTrue(tekst.contains("privatNokkel=*****"));
        assertTrue(tekst.contains("min-key-id"));
        assertFalse(tekst.contains(privatNokkel.toString()));
    }
}
