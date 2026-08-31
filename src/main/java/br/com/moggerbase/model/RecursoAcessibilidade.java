package br.com.moggerbase.model;

public enum RecursoAcessibilidade {
    LEITOR_TELA("Leitor de tela"),
    COMANDO_VOZ("Comandos de voz"),
    TEXTO_AMPLIADO("Texto e controles ampliados"),
    ALTO_CONTRASTE("Alto contraste"),
    LIBRAS("Conteúdo em Libras"),
    OUTRO("Outro recurso");

    private final String descricao;

    RecursoAcessibilidade(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
