package br.com.moggerbase.controller;

import br.com.moggerbase.model.ResponsavelLegal;
import br.com.moggerbase.service.AlunoService;
import br.com.moggerbase.service.ResponsavelLegalService;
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

@Controller
@RequestMapping("/responsavel")
public class ResponsavelLegalController {

    private final ResponsavelLegalService responsavelLegalService;
    private final AlunoService alunoService;

    public ResponsavelLegalController(ResponsavelLegalService responsavelLegalService,
                                      AlunoService alunoService) {
        this.responsavelLegalService = responsavelLegalService;
        this.alunoService = alunoService;
    }

    @GetMapping("/listar")
    public String listar(Model model) {
        model.addAttribute("responsaveisLegais", responsavelLegalService.listarTodos());
        return "responsavel/listagem";
    }

    @GetMapping("/form-inserir")
    public String abrirFormularioInserir(Model model) {
        ResponsavelLegal responsavelLegal = new ResponsavelLegal();
        responsavelLegal.setAtivo(true);
        model.addAttribute("responsavelLegal", responsavelLegal);
        prepararFormulario(model, false);
        return "responsavel/formulario";
    }

    @GetMapping("/form-alterar/{id}")
    public String abrirFormularioAlterar(@PathVariable Long id, Model model,
                                         RedirectAttributes redirectAttributes) {
        ResponsavelLegal responsavelLegal = responsavelLegalService.buscarPorId(id);
        if (responsavelLegal == null) {
            redirectAttributes.addFlashAttribute("mensagemErro", "Responsável legal não encontrado.");
            return "redirect:/responsavel/listar";
        }

        model.addAttribute("responsavelLegal", responsavelLegal);
        prepararFormulario(model, true);
        return "responsavel/formulario";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("responsavelLegal") ResponsavelLegal responsavelLegal,
                         BindingResult resultado, Model model,
                         RedirectAttributes redirectAttributes) {
        if (responsavelLegal.getId() != null
                && responsavelLegalService.buscarPorId(responsavelLegal.getId()) == null) {
            redirectAttributes.addFlashAttribute("mensagemErro", "Responsável legal não encontrado.");
            return "redirect:/responsavel/listar";
        }

        if (!resultado.hasFieldErrors("email") && responsavelLegalService.emailJaCadastrado(responsavelLegal)) {
            resultado.rejectValue("email", "email.duplicado", "Este e-mail já está cadastrado.");
        }
        if (!resultado.hasFieldErrors("cpf") && responsavelLegalService.cpfJaCadastrado(responsavelLegal)) {
            resultado.rejectValue("cpf", "cpf.duplicado", "Este CPF já está cadastrado.");
        }

        if (resultado.hasErrors()) {
            prepararFormulario(model, responsavelLegal.getId() != null);
            return "responsavel/formulario";
        }

        boolean alteracao = responsavelLegal.getId() != null;
        responsavelLegalService.salvar(responsavelLegal);
        redirectAttributes.addFlashAttribute("mensagemSucesso",
                alteracao ? "Responsável legal alterado com sucesso."
                        : "Responsável legal cadastrado com sucesso.");
        return "redirect:/responsavel/listar";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (responsavelLegalService.buscarPorId(id) == null) {
            redirectAttributes.addFlashAttribute("mensagemErro", "Responsável legal não encontrado.");
        } else if (alunoService.existeAlunoVinculadoAoResponsavel(id)) {
            redirectAttributes.addFlashAttribute("mensagemErro",
                    "Este responsável não pode ser excluído enquanto estiver ligado a um aluno.");
        } else {
            responsavelLegalService.excluir(id);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Responsável legal excluído com sucesso.");
        }
        return "redirect:/responsavel/listar";
    }

    private void prepararFormulario(Model model, boolean alteracao) {
        model.addAttribute("tituloFormulario", alteracao
                ? "Alterar responsável legal" : "Cadastrar responsável legal");
        model.addAttribute("textoBotao", alteracao ? "Salvar alterações" : "Cadastrar");
    }
}
