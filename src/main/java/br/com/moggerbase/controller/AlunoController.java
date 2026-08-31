package br.com.moggerbase.controller;

import br.com.moggerbase.model.Aluno;
import br.com.moggerbase.service.AlunoService;
import br.com.moggerbase.service.ResponsavelLegalService;
import br.com.moggerbase.service.QuestionarioAlunoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.Period;

@Controller
@RequestMapping("/aluno")
public class AlunoController {

    private final AlunoService alunoService;
    private final ResponsavelLegalService responsavelLegalService;
    private final QuestionarioAlunoService questionarioAlunoService;

    public AlunoController(AlunoService alunoService, ResponsavelLegalService responsavelLegalService,
                           QuestionarioAlunoService questionarioAlunoService) {
        this.alunoService = alunoService;
        this.responsavelLegalService = responsavelLegalService;
        this.questionarioAlunoService = questionarioAlunoService;
    }

    @GetMapping("/listar")
    public String listar(Model model) {
        model.addAttribute("alunos", alunoService.listarTodos());
        return "aluno/listagem";
    }

    @GetMapping("/form-inserir")
    public String abrirFormularioInserir(Model model) {
        Aluno aluno = new Aluno();
        aluno.setAtivo(true);
        model.addAttribute("aluno", aluno);
        prepararFormulario(model, false);
        return "aluno/formulario";
    }

    @GetMapping("/form-alterar/{id}")
    public String abrirFormularioAlterar(@PathVariable Long id, Model model,
                                         RedirectAttributes redirectAttributes) {
        Aluno aluno = alunoService.buscarPorId(id);

        if (aluno == null) {
            redirectAttributes.addFlashAttribute("mensagemErro", "Aluno não encontrado.");
            return "redirect:/aluno/listar";
        }

        model.addAttribute("aluno", aluno);
        prepararFormulario(model, true);
        return "aluno/formulario";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("aluno") Aluno aluno,
                         BindingResult resultado, Model model,
                         RedirectAttributes redirectAttributes) {
        if (aluno.getId() != null && alunoService.buscarPorId(aluno.getId()) == null) {
            redirectAttributes.addFlashAttribute("mensagemErro", "Aluno não encontrado.");
            return "redirect:/aluno/listar";
        }

        if (!resultado.hasFieldErrors("email") && alunoService.emailJaCadastrado(aluno)) {
            resultado.rejectValue("email", "email.duplicado", "Este e-mail já está cadastrado.");
        }

        if (!resultado.hasFieldErrors("dataNascimento") && aluno.getDataNascimento() != null
                && Period.between(aluno.getDataNascimento(), LocalDate.now()).getYears() < 18
                && aluno.getResponsavelLegal() == null) {
            resultado.rejectValue("responsavelLegal", "responsavel.obrigatorio",
                    "Selecione o responsável legal do aluno menor de idade.");
        }

        if (resultado.hasErrors()) {
            prepararFormulario(model, aluno.getId() != null);
            return "aluno/formulario";
        }

        boolean alteracao = aluno.getId() != null;
        alunoService.salvar(aluno);

        if (alteracao) {
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Aluno alterado com sucesso.");
        } else {
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Aluno cadastrado com sucesso.");
        }

        return "redirect:/aluno/listar";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (alunoService.buscarPorId(id) == null) {
            redirectAttributes.addFlashAttribute("mensagemErro", "Aluno não encontrado.");
        } else if (questionarioAlunoService.existeParaAluno(id)) {
            redirectAttributes.addFlashAttribute("mensagemErro",
                    "Este aluno possui questionário e planos vinculados e não pode ser excluído.");
        } else {
            alunoService.excluir(id);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Aluno excluído com sucesso.");
        }
        return "redirect:/aluno/listar";
    }

    private void prepararFormulario(Model model, boolean alteracao) {
        model.addAttribute("responsaveisLegais", responsavelLegalService.listarTodos());

        if (alteracao) {
            model.addAttribute("tituloFormulario", "Alterar aluno");
            model.addAttribute("textoBotao", "Salvar alterações");
        } else {
            model.addAttribute("tituloFormulario", "Cadastrar aluno");
            model.addAttribute("textoBotao", "Cadastrar");
        }
    }
}
