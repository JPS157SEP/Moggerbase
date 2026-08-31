package br.com.moggerbase.model;

public enum NivelAtividade {
    SEDENTARIO("Sedentário — ainda não pratica atividade física"),
    INICIANTE("Iniciante — pratica há menos de 6 meses"),
    INTERMEDIARIO("Intermediário — pratica regularmente"),
    AVANCADO("Avançado — treino intenso ou competitivo");

    private final String descricao;

    NivelAtividade(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
