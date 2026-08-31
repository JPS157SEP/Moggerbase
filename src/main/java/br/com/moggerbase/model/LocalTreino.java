package br.com.moggerbase.model;

public enum LocalTreino {
    CASA("Em casa"),
    ACADEMIA("Academia"),
    AR_LIVRE("Ao ar livre"),
    CLINICA_REABILITACAO("Clínica ou centro de reabilitação");

    private final String descricao;

    LocalTreino(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
