package sn.ecole221.sunucredit.domain.enums;

public enum StatutDemande {
    NOUVEAU,
    EN_ANALYSE,
    VALIDE,
    REJETE;

    public boolean estFinal() {
        return this == VALIDE || this == REJETE;
    }

    public boolean peutPasserEnAnalyse() {
        return this == NOUVEAU;
    }

    public boolean peutEtreDecide() {
        return this == EN_ANALYSE;
    }
}