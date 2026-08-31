package br.com.moggerbase.model;

public enum TipoUsuario {
    USUARIO("Usuário/Cliente"),
    RESPONSAVEL_LEGAL("Responsável legal"),
    PROFISSIONAL_SAUDE("Profissional de saúde"),
    ADMINISTRADOR("Administrador");

    private final String descricao;

    TipoUsuario(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
