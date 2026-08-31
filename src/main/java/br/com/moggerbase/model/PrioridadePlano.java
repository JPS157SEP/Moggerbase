package br.com.moggerbase.model;

public enum PrioridadePlano {
    NORMAL("Normal"),
    ALTA("Prioridade alta");

    private final String descricao;

    PrioridadePlano(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
