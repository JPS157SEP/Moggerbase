package br.com.moggerbase.controller;

import br.com.moggerbase.model.Nutricionista;
import br.com.moggerbase.service.NutricionistaService;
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
@RequestMapping("/nutricionista")
public class NutricionistaController {

    private final NutricionistaService nutricionistaService;

    public NutricionistaController(NutricionistaService nutricionistaService) {
        this.nutricionistaService = nutricionistaService;
    }

    @GetMapping("/listar")
    public String listar(Model model) {
        model.addAttribute("nutricionistas", nutricionistaService.listarTodos());
        return "nutricionista/listagem";
    }

    @GetMapping("/form-inserir")
    public String abrirFormularioInserir(Model model) {
        Nutricionista nutricionista = new Nutricionista();
        nutricionista.setAtivo(true);
        model.addAttribute("nutricionista", nutricionista);
        prepararFormulario(model, false);
        return "nutricionista/formulario";
    }

    @GetMapping("/form-alterar/{id}")
    public String abrirFormularioAlterar(@PathVariable Long id, Model model,
                                         RedirectAttributes redirectAttributes) {
        Nutricionista nutricionista = nutricionistaService.buscarPorId(id);

        if (nutricionista == null) {
            redirectAttributes.addFlashAttribute("mensagemErro", "Nutricionista não encontrado.");
            return "redirect:/nutricionista/listar";
        }

        model.addAttribute("nutricionista", nutricionista);
        prepararFormulario(model, true);
        return "nutricionista/formulario";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("nutricionista") Nutricionista nutricionista,
                         BindingResult resultado, Model model,
                         RedirectAttributes redirectAttributes) {
        if (nutricionista.getId() != null && nutricionistaService.buscarPorId(nutricionista.getId()) == null) {
            redirectAttributes.addFlashAttribute("mensagemErro", "Nutricionista não encontrado.");
            return "redirect:/nutricionista/listar";
        }

        if (!resultado.hasFieldErrors("email") && nutricionistaService.emailJaCadastrado(nutricionista)) {
            resultado.rejectValue("email", "email.duplicado", "Este e-mail já está cadastrado.");
        }

        if (!resultado.hasFieldErrors("crn") && nutricionistaService.crnJaCadastrado(nutricionista)) {
            resultado.rejectValue("crn", "crn.duplicado", "Este CRN já está cadastrado.");
        }

        if (resultado.hasErrors()) {
            prepararFormulario(model, nutricionista.getId() != null);
            return "nutricionista/formulario";
        }

        boolean alteracao = nutricionista.getId() != null;
        nutricionistaService.salvar(nutricionista);

        if (alteracao) {
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Nutricionista alterado com sucesso.");
        } else {
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Nutricionista cadastrado com sucesso.");
        }

        return "redirect:/nutricionista/listar";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (nutricionistaService.buscarPorId(id) != null) {
            nutricionistaService.excluir(id);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Nutricionista excluído com sucesso.");
        } else {
            redirectAttributes.addFlashAttribute("mensagemErro", "Nutricionista não encontrado.");
        }
        return "redirect:/nutricionista/listar";
    }

    private void prepararFormulario(Model model, boolean alteracao) {
        if (alteracao) {
            model.addAttribute("tituloFormulario", "Alterar nutricionista");
            model.addAttribute("textoBotao", "Salvar alterações");
        } else {
            model.addAttribute("tituloFormulario", "Cadastrar nutricionista");
            model.addAttribute("textoBotao", "Cadastrar");
        }
    }
}
