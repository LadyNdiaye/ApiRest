package sn.edu.isep.ApiRest.exception;

public enum ErrorCode {
    ETUDIANT_INVALID_DATA("ETU-001"),
    ETUDIANT_MATRICULE_EXISTS("ETU-002"),
    ETUDIANT_EMAIL_EXISTS("ETU-003"),
    ETUDIANT_NOT_FOUND("ETU-004"),
    UTILISATEUR_EMAIL_EXISTS("UTILISATEUR-005"),
    AUTHENTIFICATION_INVALID("");



    private final String code;

    ErrorCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}