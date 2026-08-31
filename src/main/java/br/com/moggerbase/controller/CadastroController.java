package br.com.moggerbase.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class CadastroController {

    @GetMapping("/cadastros")
    public String abrirCadastros() {
        return "cadastros";
    }
}
