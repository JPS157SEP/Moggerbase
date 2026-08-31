package br.com.moggerbase.model;

public enum NivelEstresse {
    BAIXO("Baixo"),
    MODERADO("Moderado"),
    ALTO("Alto");

    private final String descricao;

    NivelEstresse(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
