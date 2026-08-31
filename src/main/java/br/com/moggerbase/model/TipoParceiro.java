package br.com.moggerbase.model;

public enum TipoParceiro {
    HOSPITAL("Hospital"),
    CLINICA_FISIOTERAPIA("Clínica de fisioterapia"),
    CENTRO_REABILITACAO("Centro de reabilitação");

    private final String descricao;

    TipoParceiro(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
