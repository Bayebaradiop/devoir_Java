package sn.ecole221.sunucredit.domain.valueobject;

import java.util.Objects;

public record IdDemande(String valeur) {

    public IdDemande {
        Objects.requireNonNull(valeur, "L'identifiant de la demande est obligatoire");

        if (valeur.isBlank()) {
            throw new IllegalArgumentException("L'identifiant de la demande ne peut pas être vide");
        }
    }
}
