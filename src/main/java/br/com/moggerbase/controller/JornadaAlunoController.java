package br.com.moggerbase.controller;

import br.com.moggerbase.model.Aluno;
import br.com.moggerbase.repository.AlunoRepository;
import br.com.moggerbase.service.PlanoIaService;
import br.com.moggerbase.service.QuestionarioAlunoService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/minha-jornada")
public class JornadaAlunoController {

    private final AlunoRepository alunoRepository;
    private final QuestionarioAlunoService questionarioService;
    private final PlanoIaService planoIaService;

    public JornadaAlunoController(AlunoRepository alunoRepository,
                                  QuestionarioAlunoService questionarioService,
                                  PlanoIaService planoIaService) {
        this.alunoRepository = alunoRepository;
        this.questionarioService = questionarioService;
        this.planoIaService = planoIaService;
    }

    @GetMapping
    public String abrir(Model model, Authentication authentication) {
        Aluno aluno = alunoRepository.findByEmailIgnoreCase(authentication.getName()).orElse(null);
        model.addAttribute("aluno", aluno);
        if (aluno != null) {
            model.addAttribute("questionario", questionarioService.buscarPorAluno(aluno.getId()));
            model.addAttribute("planos", planoIaService.listarPorAluno(aluno.getId()));
        }
        return "jornada/painel";
    }
}
