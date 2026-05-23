package sn.ecole221.sunucredit.domain.entity;

import sn.ecole221.sunucredit.domain.enums.StatutDemande;
import sn.ecole221.sunucredit.domain.valueobject.DocumentGarantie;
import sn.ecole221.sunucredit.domain.valueobject.DureeCredit;
import sn.ecole221.sunucredit.domain.valueobject.IdDemande;
import sn.ecole221.sunucredit.domain.valueobject.MontantCredit;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public final class DemandeCredit {

    private static final int NOMBRE_MINIMUM_GARANTIES = 2;

    private static final Function<MontantCredit, BigDecimal> CALCULER_TOTAL =
            MontantCredit::montantTotalAvecFrais;

    private final IdDemande id;
    private final MontantCredit montant;
    private final DureeCredit duree;
    private final List<DocumentGarantie> documentsGarantie;

    private StatutDemande statut;

    private DemandeCredit(
            IdDemande id,
            MontantCredit montant,
            DureeCredit duree,
            List<DocumentGarantie> documentsGarantie
    ) {
        this.id = Objects.requireNonNull(id, "L'identifiant est obligatoire");
        this.montant = Objects.requireNonNull(montant, "Le montant est obligatoire");
        this.duree = Objects.requireNonNull(duree, "La durée est obligatoire");
        this.documentsGarantie = protegerGaranties(documentsGarantie);
        this.statut = StatutDemande.NOUVEAU;
    }

    public static DemandeCredit creer(
            IdDemande id,
            MontantCredit montant,
            DureeCredit duree,
            List<DocumentGarantie> documentsGarantie
    ) {
        return new DemandeCredit(id, montant, duree, documentsGarantie);
    }

    public void demarrerAnalyse() {
        verifierTransition(
                statut::peutPasserEnAnalyse,
                "Une demande doit être à l'état NOUVEAU pour passer en analyse"
        );

        if (!aAssezDeGaranties()) {
            throw new IllegalStateException("Il faut au moins 2 garanties pour étudier la demande");
        }

        changerStatut(StatutDemande.EN_ANALYSE);
    }

    public void valider() {
        verifierTransition(
                statut::peutEtreDecide,
                "Une demande doit être EN_ANALYSE avant d'être validée"
        );

        changerStatut(StatutDemande.VALIDE);
    }

    public void rejeter() {
        verifierTransition(
                statut::peutEtreDecide,
                "Une demande doit être EN_ANALYSE avant d'être rejetée"
        );

        changerStatut(StatutDemande.REJETE);
    }

    public boolean aAssezDeGaranties() {
        return documentsGarantie.size() >= NOMBRE_MINIMUM_GARANTIES;
    }

    public BigDecimal montantTotalAvecFrais() {
        return CALCULER_TOTAL.apply(montant);
    }

    public Optional<DocumentGarantie> chercherGarantie(String nom) {
        Objects.requireNonNull(nom, "Le nom du document est obligatoire");

        return documentsGarantie.stream()
                .filter(document -> document.nom().equalsIgnoreCase(nom))
                .findFirst();
    }

    public IdDemande id() {
        return id;
    }

    public MontantCredit montant() {
        return montant;
    }

    public DureeCredit duree() {
        return duree;
    }

    public StatutDemande statut() {
        return statut;
    }

    public List<DocumentGarantie> documentsGarantie() {
        return documentsGarantie;
    }

    private static List<DocumentGarantie> protegerGaranties(List<DocumentGarantie> documentsGarantie) {
        Objects.requireNonNull(documentsGarantie, "Les documents de garantie sont obligatoires");

        if (documentsGarantie.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("Un document de garantie ne peut pas être null");
        }

        return List.copyOf(documentsGarantie);
    }

    private void verifierTransition(Supplier<Boolean> regle, String messageErreur) {
        if (statut.estFinal()) {
            throw new IllegalStateException("Un état final est irréversible");
        }

        if (!regle.get()) {
            throw new IllegalStateException(messageErreur);
        }
    }

    private void changerStatut(StatutDemande nouveauStatut) {
        Consumer<StatutDemande> transition = statut -> this.statut = statut;
        transition.accept(nouveauStatut);
    }
}
