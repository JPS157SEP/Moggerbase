package br.com.moggerbase.model;

public enum AreaProfissional {
    EDUCACAO_FISICA("Educação física", "CREF"),
    NUTRICAO("Nutrição", "CRN"),
    PSICOLOGIA("Psicologia", "CRP"),
    FISIOTERAPIA("Fisioterapia", "CREFITO");

    private final String descricao;
    private final String conselho;

    AreaProfissional(String descricao, String conselho) {
        this.descricao = descricao;
        this.conselho = conselho;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getConselho() {
        return conselho;
    }
}
