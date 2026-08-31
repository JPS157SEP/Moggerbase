package br.com.moggerbase.controller;

import br.com.moggerbase.model.Psicologo;
import br.com.moggerbase.service.PsicologoService;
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
@RequestMapping("/psicologo")
public class PsicologoController {

    private final PsicologoService psicologoService;

    public PsicologoController(PsicologoService psicologoService) {
        this.psicologoService = psicologoService;
    }

    @GetMapping("/listar")
    public String listar(Model model) {
        model.addAttribute("psicologos", psicologoService.listarTodos());
        return "psicologo/listagem";
    }

    @GetMapping("/form-inserir")
    public String abrirFormularioInserir(Model model) {
        Psicologo psicologo = new Psicologo();
        psicologo.setAtivo(true);
        model.addAttribute("psicologo", psicologo);
        prepararFormulario(model, false);
        return "psicologo/formulario";
    }

    @GetMapping("/form-alterar/{id}")
    public String abrirFormularioAlterar(@PathVariable Long id, Model model,
                                         RedirectAttributes redirectAttributes) {
        Psicologo psicologo = psicologoService.buscarPorId(id);

        if (psicologo == null) {
            redirectAttributes.addFlashAttribute("mensagemErro", "Psicólogo não encontrado.");
            return "redirect:/psicologo/listar";
        }

        model.addAttribute("psicologo", psicologo);
        prepararFormulario(model, true);
        return "psicologo/formulario";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("psicologo") Psicologo psicologo,
                         BindingResult resultado, Model model,
                         RedirectAttributes redirectAttributes) {
        if (psicologo.getId() != null && psicologoService.buscarPorId(psicologo.getId()) == null) {
            redirectAttributes.addFlashAttribute("mensagemErro", "Psicólogo não encontrado.");
            return "redirect:/psicologo/listar";
        }

        if (!resultado.hasFieldErrors("email") && psicologoService.emailJaCadastrado(psicologo)) {
            resultado.rejectValue("email", "email.duplicado", "Este e-mail já está cadastrado.");
        }

        if (!resultado.hasFieldErrors("crp") && psicologoService.crpJaCadastrado(psicologo)) {
            resultado.rejectValue("crp", "crp.duplicado", "Este CRP já está cadastrado.");
        }

        if (resultado.hasErrors()) {
            prepararFormulario(model, psicologo.getId() != null);
            return "psicologo/formulario";
        }

        boolean alteracao = psicologo.getId() != null;
        psicologoService.salvar(psicologo);

        if (alteracao) {
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Psicólogo alterado com sucesso.");
        } else {
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Psicólogo cadastrado com sucesso.");
        }

        return "redirect:/psicologo/listar";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (psicologoService.buscarPorId(id) != null) {
            psicologoService.excluir(id);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Psicólogo excluído com sucesso.");
        } else {
            redirectAttributes.addFlashAttribute("mensagemErro", "Psicólogo não encontrado.");
        }
        return "redirect:/psicologo/listar";
    }

    private void prepararFormulario(Model model, boolean alteracao) {
        if (alteracao) {
            model.addAttribute("tituloFormulario", "Alterar psicólogo");
            model.addAttribute("textoBotao", "Salvar alterações");
        } else {
            model.addAttribute("tituloFormulario", "Cadastrar psicólogo");
            model.addAttribute("textoBotao", "Cadastrar");
        }
    }
}
