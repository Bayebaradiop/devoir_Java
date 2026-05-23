package sn.ecole221.sunucredit.app;

import sn.ecole221.sunucredit.domain.entity.DemandeCredit;
import sn.ecole221.sunucredit.domain.valueobject.DocumentGarantie;
import sn.ecole221.sunucredit.domain.valueobject.DureeCredit;
import sn.ecole221.sunucredit.domain.valueobject.IdDemande;
import sn.ecole221.sunucredit.domain.valueobject.MontantCredit;

import java.math.BigDecimal;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        DemandeCredit demande = DemandeCredit.creer(
                new IdDemande("D-001"),
                new MontantCredit(new BigDecimal("200000")),
                new DureeCredit(12),
                List.of(
                        new DocumentGarantie("Carte grise"),
                        new DocumentGarantie("Attestation de salaire")
                )
        );

        System.out.println("Statut initial : " + demande.statut());

        demande.demarrerAnalyse();
        System.out.println("Après analyse : " + demande.statut());

        demande.valider();
        System.out.println("Après décision : " + demande.statut());

        System.out.println("Montant total avec frais : " + demande.montantTotalAvecFrais() + " FCFA");

        demande.chercherGarantie("Carte grise")
                .ifPresent(document -> System.out.println("Garantie trouvée : " + document.nom()));
    }
}
