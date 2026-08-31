package br.com.moggerbase.controller;

import br.com.moggerbase.model.Aluno;
import br.com.moggerbase.model.LocalTreino;
import br.com.moggerbase.model.NivelAtividade;
import br.com.moggerbase.model.NivelEstresse;
import br.com.moggerbase.model.QuestionarioAluno;
import br.com.moggerbase.model.RecursoAcessibilidade;
import br.com.moggerbase.service.AlunoService;
import br.com.moggerbase.service.PlanoIaService;
import br.com.moggerbase.service.QuestionarioAlunoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/questionario")
public class QuestionarioAlunoController {

    private final AlunoService alunoService;
    private final QuestionarioAlunoService questionarioService;
    private final PlanoIaService planoIaService;

    public QuestionarioAlunoController(AlunoService alunoService,
                                       QuestionarioAlunoService questionarioService,
                                       PlanoIaService planoIaService) {
        this.alunoService = alunoService;
        this.questionarioService = questionarioService;
        this.planoIaService = planoIaService;
    }

    @GetMapping("/listar")
    public String listar(Model model, Authentication authentication) {
        exigirAdministrador(authentication);
        var alunos = alunoService.listarTodos();
        Map<Long, QuestionarioAluno> questionarios = new HashMap<>();
        for (Aluno aluno : alunos) {
            QuestionarioAluno questionario = questionarioService.buscarPorAluno(aluno.getId());
            if (questionario != null) {
                questionarios.put(aluno.getId(), questionario);
            }
        }
        model.addAttribute("alunos", alunos);
        model.addAttribute("questionariosPorAluno", questionarios);
        return "questionario/listagem";
    }

    @GetMapping("/aluno/{alunoId}")
    public String abrirFormulario(@PathVariable Long alunoId, Model model,
                                  Authentication authentication,
                                  RedirectAttributes redirectAttributes) {
        Aluno aluno = alunoService.buscarPorId(alunoId);
        if (aluno == null) {
            redirectAttributes.addFlashAttribute("mensagemErro", "Aluno não encontrado.");
            return "redirect:/questionario/listar";
        }
        exigirAcessoAoAluno(aluno, authentication);

        model.addAttribute("questionario", questionarioService.prepararParaAluno(aluno));
        prepararFormulario(model, aluno, authentication);
        return "questionario/formulario";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("questionario") QuestionarioAluno questionario,
                         BindingResult resultado,
                         @RequestParam Long alunoId,
                         Model model,
                         Authentication authentication,
                         RedirectAttributes redirectAttributes) {
        Aluno aluno = alunoService.buscarPorId(alunoId);
        if (aluno == null) {
            redirectAttributes.addFlashAttribute("mensagemErro", "Aluno não encontrado.");
            return "redirect:/";
        }
        exigirAcessoAoAluno(aluno, authentication);

        QuestionarioAluno existente = questionarioService.buscarPorAluno(alunoId);
        if (questionario.getId() != null
                && (existente == null || !questionario.getId().equals(existente.getId()))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        if (questionario.possuiDeficiencia() && questionario.getRecursoAcessibilidade() == null) {
            resultado.rejectValue("recursoAcessibilidade", "acessibilidade.obrigatoria",
                    "Selecione o recurso de acessibilidade preferido.");
        }

        if (resultado.hasErrors()) {
            questionario.setAluno(aluno);
            prepararFormulario(model, aluno, authentication);
            return "questionario/formulario";
        }

        QuestionarioAluno salvo = questionarioService.salvar(questionario, aluno);
        redirectAttributes.addFlashAttribute("mensagemSucesso",
                "Questionário salvo. Agora a proposta automática pode ser gerada.");
        return "redirect:/questionario/resumo/" + salvo.getId();
    }

    @GetMapping("/resumo/{id}")
    public String resumo(@PathVariable Long id, Model model,
                         Authentication authentication,
                         RedirectAttributes redirectAttributes) {
        QuestionarioAluno questionario = questionarioService.buscarPorId(id);
        if (questionario == null) {
            redirectAttributes.addFlashAttribute("mensagemErro", "Questionário não encontrado.");
            return "redirect:/";
        }
        exigirAcessoAoAluno(questionario.getAluno(), authentication);
        model.addAttribute("questionario", questionario);
        model.addAttribute("planos", planoIaService.listarPorAluno(questionario.getAluno().getId()));
        model.addAttribute("administrador", possuiPerfil(authentication, "ROLE_ADMINISTRADOR"));
        return "questionario/resumo";
    }

    @PostMapping("/{id}/gerar-planos")
    public String gerarPlanos(@PathVariable Long id,
                              Authentication authentication,
                              RedirectAttributes redirectAttributes) {
        QuestionarioAluno questionario = questionarioService.buscarPorId(id);
        if (questionario == null) {
            redirectAttributes.addFlashAttribute("mensagemErro", "Questionário não encontrado.");
            return "redirect:/";
        }
        exigirAcessoAoAluno(questionario.getAluno(), authentication);
        planoIaService.gerarPropostas(questionario);
        redirectAttributes.addFlashAttribute("mensagemSucesso",
                "Três propostas foram geradas e enviadas para validação profissional.");
        return "redirect:/questionario/resumo/" + id;
    }

    private void prepararFormulario(Model model, Aluno aluno, Authentication authentication) {
        model.addAttribute("aluno", aluno);
        model.addAttribute("niveisAtividade", NivelAtividade.values());
        model.addAttribute("locaisTreino", LocalTreino.values());
        model.addAttribute("niveisEstresse", NivelEstresse.values());
        model.addAttribute("recursosAcessibilidade", RecursoAcessibilidade.values());
        model.addAttribute("administrador", possuiPerfil(authentication, "ROLE_ADMINISTRADOR"));
    }

    private void exigirAcessoAoAluno(Aluno aluno, Authentication authentication) {
        boolean administrador = possuiPerfil(authentication, "ROLE_ADMINISTRADOR");
        boolean proprioAluno = possuiPerfil(authentication, "ROLE_USUARIO")
                && aluno.getEmail().equalsIgnoreCase(authentication.getName());
        if (!administrador && !proprioAluno) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }

    private void exigirAdministrador(Authentication authentication) {
        if (!possuiPerfil(authentication, "ROLE_ADMINISTRADOR")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }

    private boolean possuiPerfil(Authentication authentication, String perfil) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(autoridade -> autoridade.getAuthority().equals(perfil));
    }
}
