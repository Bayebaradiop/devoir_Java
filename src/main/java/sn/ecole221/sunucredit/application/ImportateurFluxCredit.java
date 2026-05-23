package sn.ecole221.sunucredit.application;

import sn.ecole221.sunucredit.domain.entity.DemandeCredit;
import sn.ecole221.sunucredit.domain.valueobject.DocumentGarantie;
import sn.ecole221.sunucredit.domain.valueobject.DureeCredit;
import sn.ecole221.sunucredit.domain.valueobject.IdDemande;
import sn.ecole221.sunucredit.domain.valueobject.MontantCredit;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Stream;

public class ImportateurFluxCredit {

    public List<DemandeCredit> traiterFlux(Stream<String> lignesBrutes) {
        return Objects.requireNonNull(lignesBrutes, "Le flux de lignes est obligatoire")
                .map(String::trim)
                .filter(ligne -> !ligne.isBlank())
                .map(this::convertirLigne)
                .flatMap(Optional::stream)
                .toList();
    }

    private Optional<DemandeCredit> convertirLigne(String ligne) {
        return Optional.of(ligne.split(";"))
                .filter(colonnes -> colonnes.length == 4)
                .filter(this::contientAuMoinsDeuxGaranties)
                .flatMap(colonnes -> tenterCreation(() -> creerDemande(colonnes)));
    }

    private boolean contientAuMoinsDeuxGaranties(String[] colonnes) {
        return extraireGaranties(colonnes[3]).size() >= 2;
    }

    private DemandeCredit creerDemande(String[] colonnes) {
        return DemandeCredit.creer(
                new IdDemande(colonnes[0].trim()),
                new MontantCredit(new BigDecimal(colonnes[1].trim())),
                new DureeCredit(Integer.parseInt(colonnes[2].trim())),
                extraireGaranties(colonnes[3])
        );
    }

    private List<DocumentGarantie> extraireGaranties(String garantiesBrutes) {
        return Arrays.stream(garantiesBrutes.split(","))
                .map(String::trim)
                .filter(garantie -> !garantie.isBlank())
                .map(DocumentGarantie::new)
                .toList();
    }

    private Optional<DemandeCredit> tenterCreation(Supplier<DemandeCredit> creation) {
        try {
            return Optional.of(creation.get());
        } catch (RuntimeException exception) {
            return Optional.empty();
        }
    }
}
