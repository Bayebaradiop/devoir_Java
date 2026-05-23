package sn.ecole221.sunucredit.domain.valueobject;

import java.util.function.Predicate;

public record DureeCredit(int nombreDeMois) {

    private static final int MINIMUM = 3;
    private static final int MAXIMUM = 60;

    private static final Predicate<Integer> EST_DANS_LA_PLAGE =
            duree -> duree > MINIMUM && duree < MAXIMUM;

    public DureeCredit {
        if (!EST_DANS_LA_PLAGE.test(nombreDeMois)) {
            throw new IllegalArgumentException(
                    "La durée doit être strictement comprise entre 3 et 60 mois"
            );
        }
    }
}
