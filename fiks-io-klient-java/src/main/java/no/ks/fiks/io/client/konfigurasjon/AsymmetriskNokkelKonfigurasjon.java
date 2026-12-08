package no.ks.fiks.io.client.konfigurasjon;

import lombok.Builder;
import lombok.NonNull;
import lombok.Value;

import java.security.PrivateKey;

/**
 * Konfigurasjon for Maskinporten-autentisering med asymmetrisk nøkkel (RSA-nøkkelpar), som et alternativ
 * til virksomhetssertifikat. Den offentlige nøkkelen må være registrert på Maskinporten-klienten, og
 * {@code keyIdentifier} er nøkkelens {@code kid} der.
 * <p>
 * Merk at ASiC-E-signering fortsatt bruker {@link VirksomhetssertifikatKonfigurasjon}.
 */
@Value
public class AsymmetriskNokkelKonfigurasjon {

    /**
     * Påkrevd. Privat nøkkel som hører til den offentlige nøkkelen som er registrert på Maskinporten-klienten.
     */
    @NonNull PrivateKey privatNokkel;

    /**
     * Påkrevd. Nøkkelens {@code kid} slik den er registrert på Maskinporten-klienten. Settes som
     * {@code kid}-header i JWT-granten. Kan ikke være tom, og kan ikke ha mellomrom eller linjeskift
     * først eller sist.
     */
    @NonNull String keyIdentifier;

    @Builder
    private AsymmetriskNokkelKonfigurasjon(@NonNull PrivateKey privatNokkel, @NonNull String keyIdentifier) {
        if (keyIdentifier.isBlank()) {
            throw new IllegalArgumentException("keyIdentifier kan ikke være tom. Oppgi kid-en nøkkelen er registrert med på Maskinporten-klienten.");
        }
        if (!keyIdentifier.equals(keyIdentifier.strip())) {
            throw new IllegalArgumentException("keyIdentifier har mellomrom eller linjeskift først eller sist. Fjern dem, slik at kid-en er nøyaktig lik den som er registrert på Maskinporten-klienten.");
        }
        this.privatNokkel = privatNokkel;
        this.keyIdentifier = keyIdentifier;
    }

    @Override
    public String toString() {
        return "AsymmetriskNokkelKonfigurasjon{" +
            "privatNokkel=*****" +
            ", keyIdentifier='" + keyIdentifier + '\'' +
            '}';
    }
}
