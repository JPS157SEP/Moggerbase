package br.com.moggerbase.controller;

import br.com.moggerbase.model.Personal;
import br.com.moggerbase.service.PersonalService;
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
@RequestMapping("/personal")
public class PersonalController {

    private final PersonalService personalService;

    public PersonalController(PersonalService personalService) {
        this.personalService = personalService;
    }

    @GetMapping("/listar")
    public String listar(Model model) {
        model.addAttribute("personais", personalService.listarTodos());
        return "personal/listagem";
    }

    @GetMapping("/form-inserir")
    public String abrirFormularioInserir(Model model) {
        Personal personal = new Personal();
        personal.setAtivo(true);
        model.addAttribute("personal", personal);
        prepararFormulario(model, false);
        return "personal/formulario";
    }

    @GetMapping("/form-alterar/{id}")
    public String abrirFormularioAlterar(@PathVariable Long id, Model model,
                                         RedirectAttributes redirectAttributes) {
        Personal personal = personalService.buscarPorId(id);

        if (personal == null) {
            redirectAttributes.addFlashAttribute("mensagemErro", "Educador físico não encontrado.");
            return "redirect:/personal/listar";
        }

        model.addAttribute("personal", personal);
        prepararFormulario(model, true);
        return "personal/formulario";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("personal") Personal personal,
                         BindingResult resultado, Model model,
                         RedirectAttributes redirectAttributes) {
        if (personal.getId() != null && personalService.buscarPorId(personal.getId()) == null) {
            redirectAttributes.addFlashAttribute("mensagemErro", "Educador físico não encontrado.");
            return "redirect:/personal/listar";
        }

        if (!resultado.hasFieldErrors("email") && personalService.emailJaCadastrado(personal)) {
            resultado.rejectValue("email", "email.duplicado", "Este e-mail já está cadastrado.");
        }

        if (!resultado.hasFieldErrors("cref") && personalService.crefJaCadastrado(personal)) {
            resultado.rejectValue("cref", "cref.duplicado", "Este CREF já está cadastrado.");
        }

        if (resultado.hasErrors()) {
            prepararFormulario(model, personal.getId() != null);
            return "personal/formulario";
        }

        boolean alteracao = personal.getId() != null;
        personalService.salvar(personal);

        if (alteracao) {
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Educador físico alterado com sucesso.");
        } else {
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Educador físico cadastrado com sucesso.");
        }

        return "redirect:/personal/listar";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (personalService.buscarPorId(id) != null) {
            personalService.excluir(id);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Educador físico excluído com sucesso.");
        } else {
            redirectAttributes.addFlashAttribute("mensagemErro", "Educador físico não encontrado.");
        }
        return "redirect:/personal/listar";
    }

    private void prepararFormulario(Model model, boolean alteracao) {
        if (alteracao) {
            model.addAttribute("tituloFormulario", "Alterar educador físico");
            model.addAttribute("textoBotao", "Salvar alterações");
        } else {
            model.addAttribute("tituloFormulario", "Cadastrar educador físico");
            model.addAttribute("textoBotao", "Cadastrar");
        }
    }
}
