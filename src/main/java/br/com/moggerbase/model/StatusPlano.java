package br.com.moggerbase.model;

public enum StatusPlano {
    AGUARDANDO_VALIDACAO("Aguardando validação"),
    MAIS_INFORMACOES("Mais informações solicitadas"),
    APROVADO("Aprovado"),
    REPROVADO("Reprovado"),
    SUBSTITUIDO("Substituído por nova proposta");

    private final String descricao;

    StatusPlano(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
