package br.com.moggerbase.service;

import br.com.moggerbase.model.AreaProfissional;

public record ProfissionalAutenticado(
        String nome,
        String email,
        String registro,
        AreaProfissional area,
        boolean ativo) {
}
