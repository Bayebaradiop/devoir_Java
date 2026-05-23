package sn.ecole221.sunucredit.domain.valueobject;

import java.util.Objects;

public record DocumentGarantie(String nom) {

    public DocumentGarantie {
        Objects.requireNonNull(nom, "Le nom du document de garantie est obligatoire");

        if (nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du document de garantie ne peut pas être vide");
        }
    }
}
