package br.com.moggerbase.controller;

import br.com.moggerbase.model.Parceiro;
import br.com.moggerbase.model.TipoParceiro;
import br.com.moggerbase.service.ParceiroService;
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
@RequestMapping("/parceiro")
public class ParceiroController {

    private final ParceiroService parceiroService;

    public ParceiroController(ParceiroService parceiroService) {
        this.parceiroService = parceiroService;
    }

    @GetMapping("/listar")
    public String listar(Model model) {
        model.addAttribute("parceiros", parceiroService.listarTodos());
        return "parceiro/listagem";
    }

    @GetMapping("/form-inserir")
    public String abrirFormularioInserir(Model model) {
        Parceiro parceiro = new Parceiro();
        parceiro.setAtivo(true);
        model.addAttribute("parceiro", parceiro);
        prepararFormulario(model, false);
        return "parceiro/formulario";
    }

    @GetMapping("/form-alterar/{id}")
    public String abrirFormularioAlterar(@PathVariable Long id, Model model,
                                         RedirectAttributes redirectAttributes) {
        Parceiro parceiro = parceiroService.buscarPorId(id);

        if (parceiro == null) {
            redirectAttributes.addFlashAttribute("mensagemErro", "Parceiro não encontrado.");
            return "redirect:/parceiro/listar";
        }

        model.addAttribute("parceiro", parceiro);
        prepararFormulario(model, true);
        return "parceiro/formulario";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("parceiro") Parceiro parceiro,
                         BindingResult resultado, Model model,
                         RedirectAttributes redirectAttributes) {
        if (parceiro.getId() != null && parceiroService.buscarPorId(parceiro.getId()) == null) {
            redirectAttributes.addFlashAttribute("mensagemErro", "Parceiro não encontrado.");
            return "redirect:/parceiro/listar";
        }

        if (!resultado.hasFieldErrors("email") && parceiroService.emailJaCadastrado(parceiro)) {
            resultado.rejectValue("email", "email.duplicado", "Este e-mail já está cadastrado.");
        }

        if (!resultado.hasFieldErrors("cnpj") && parceiroService.cnpjJaCadastrado(parceiro)) {
            resultado.rejectValue("cnpj", "cnpj.duplicado", "Este CNPJ já está cadastrado.");
        }

        if (resultado.hasErrors()) {
            prepararFormulario(model, parceiro.getId() != null);
            return "parceiro/formulario";
        }

        boolean alteracao = parceiro.getId() != null;
        parceiroService.salvar(parceiro);

        if (alteracao) {
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Parceiro alterado com sucesso.");
        } else {
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Parceiro cadastrado com sucesso.");
        }

        return "redirect:/parceiro/listar";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (parceiroService.buscarPorId(id) != null) {
            parceiroService.excluir(id);
            redirectAttributes.addFlashAttribute("mensagemSucesso", "Parceiro excluído com sucesso.");
        } else {
            redirectAttributes.addFlashAttribute("mensagemErro", "Parceiro não encontrado.");
        }
        return "redirect:/parceiro/listar";
    }

    private void prepararFormulario(Model model, boolean alteracao) {
        model.addAttribute("tiposParceiro", TipoParceiro.values());

        if (alteracao) {
            model.addAttribute("tituloFormulario", "Alterar parceiro");
            model.addAttribute("textoBotao", "Salvar alterações");
        } else {
            model.addAttribute("tituloFormulario", "Cadastrar parceiro");
            model.addAttribute("textoBotao", "Cadastrar");
        }
    }
}
