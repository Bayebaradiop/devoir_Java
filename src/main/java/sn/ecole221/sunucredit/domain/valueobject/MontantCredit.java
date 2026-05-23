package sn.ecole221.sunucredit.domain.valueobject;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.function.Predicate;

public record MontantCredit(BigDecimal valeur) {

    private static final BigDecimal MINIMUM = new BigDecimal("50000");
    private static final BigDecimal MAXIMUM = new BigDecimal("5000000");
    private static final BigDecimal TAUX_FRAIS_DOSSIER = new BigDecimal("0.02");

    private static final Predicate<BigDecimal> EST_DANS_LA_PLAGE =
            montant -> montant.compareTo(MINIMUM) > 0 && montant.compareTo(MAXIMUM) < 0;

    public MontantCredit {
        Objects.requireNonNull(valeur, "Le montant du crédit est obligatoire");

        if (!EST_DANS_LA_PLAGE.test(valeur)) {
            throw new IllegalArgumentException(
                    "Le montant doit être strictement compris entre 50 000 et 5 000 000 FCFA"
            );
        }
    }

    public BigDecimal calculerFraisDossier() {
        return valeur.multiply(TAUX_FRAIS_DOSSIER);
    }

    public BigDecimal montantTotalAvecFrais() {
        return valeur.add(calculerFraisDossier());
    }
}
