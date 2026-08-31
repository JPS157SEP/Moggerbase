package br.com.moggerbase.controller;

import br.com.moggerbase.model.Fisioterapeuta;
import br.com.moggerbase.service.FisioterapeutaService;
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
@RequestMapping("/fisioterapeuta")
public class FisioterapeutaController {

    private final FisioterapeutaService fisioterapeutaService;

    public FisioterapeutaController(FisioterapeutaService fisioterapeutaService) {
        this.fisioterapeutaService = fisioterapeutaService;
    }

    @GetMapping("/listar")
    public String listar(Model model) {
        model.addAttribute("fisioterapeutas", fisioterapeutaService.listarTodos());
        return "fisioterapeuta/listagem";
    }

    @GetMapping("/form-inserir")
    public String abrirFormularioInserir(Model model) {
        Fisioterapeuta fisioterapeuta = new Fisioterapeuta();
        fisioterapeuta.setAtivo(true);
        model.addAttribute("fisioterapeuta", fisioterapeuta);
        prepararFormulario(model, false);
        return "fisioterapeuta/formulario";
    }

    @GetMapping("/form-alterar/{id}")
    public String abrirFormularioAlterar(@PathVariable Long id, Model model,
                                         RedirectAttributes redirectAttributes) {
        Fisioterapeuta fisioterapeuta = fisioterapeutaService.buscarPorId(id);
        if (fisioterapeuta == null) {
            redirectAttributes.addFlashAttribute("mensagemErro", "Fisioterapeuta não encontrado.");
            return "redirect:/fisioterapeuta/listar";
        }

        model.addAttribute("fisioterapeuta", fisioterapeuta);
        prepararFormulario(model, true);
        return "fisioterapeuta/formulario";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("fisioterapeuta") Fisioterapeuta fisioterapeuta,
                         BindingResult resultado, Model model,
                         RedirectAttributes redirectAttributes) {
        if (fisioterapeuta.getId() != null
                && fisioterapeutaService.buscarPorId(fisioterapeuta.getId()) == null) {
            redirectAttributes.addFlashAttribute("mensagemErro", "Fisioterapeuta não encontrado.");
            return "redirect:/fisioterapeuta/listar";
        }

        if (!resultado.hasFieldErrors("email") && fisioterapeutaService.emailJaCadastrado(fisioterapeuta)) {
            resultado.rejectValue("email", "email.duplicado", "Este e-mail já está cadastrado.");
        }
        if (!resultado.hasFieldErrors("crefito")
                && fisioterapeutaService.crefitoJaCadastrado(fisioterapeuta)) {
            resultado.rejectValue("crefito", "crefito.duplicado", "Este CREFITO já está cadastrado.");
        }

        if (resultado.hasErrors()) {
            prepararFormulario(model, fisioterapeuta.getId() != null);
            return "fisioterapeuta/formulario";
        }

        boolean alteracao = fisioterapeuta.getId() != null;
        fisioterapeutaService.salvar(fisioterapeuta);
        redirectAttributes.addFlashAttribute("mensagemSucesso",
                alteracao ? "Fisioterapeuta alterado com sucesso."
                        : "Fisioterapeuta cadastrado com sucesso.");
        return "redirect:/fisioterapeuta/listar";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (fisioterapeutaService.buscarPorId(id) == null) {
            redirectAttributes.addFlashAttribute("mensagemErro", "Fisioterapeuta não encontrado.");
        } else {
            fisioterapeutaService.excluir(id);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Fisioterapeuta excluído com sucesso.");
        }
        return "redirect:/fisioterapeuta/listar";
    }

    private void prepararFormulario(Model model, boolean alteracao) {
        model.addAttribute("tituloFormulario", alteracao
                ? "Alterar fisioterapeuta" : "Cadastrar fisioterapeuta");
        model.addAttribute("textoBotao", alteracao ? "Salvar alterações" : "Cadastrar");
    }
}
