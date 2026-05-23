package sn.ecole221.sunucredit.app;

import sn.ecole221.sunucredit.application.ImportateurFluxCredit;
import sn.ecole221.sunucredit.domain.entity.DemandeCredit;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

public class Main {

    public static void main(String[] args) throws IOException {
        ImportateurFluxCredit importateur = new ImportateurFluxCredit();
        Path cheminFlux = Path.of("src/main/resources/demandes-credit.txt");

        try (Stream<String> lignes = Files.lines(cheminFlux)) {
            List<DemandeCredit> demandesValides = importateur.traiterFlux(lignes);

            System.out.println("Nombre de demandes valides : " + demandesValides.size());

            demandesValides.forEach(demande ->
                    System.out.println(
                            demande.id().valeur()
                                    + " | "
                                    + demande.montant().valeur()
                                    + " FCFA | "
                                    + demande.duree().nombreDeMois()
                                    + " mois | "
                                    + demande.documentsGarantie().size()
                                    + " garanties"
                    )
            );
        }
    }
}
