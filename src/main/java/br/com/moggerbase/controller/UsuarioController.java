package br.com.moggerbase.controller;

import br.com.moggerbase.model.TipoUsuario;
import br.com.moggerbase.model.Usuario;
import br.com.moggerbase.service.UsuarioService;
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
@RequestMapping("/usuario")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping({"", "/listar"})
    public String listar(Model model) {
        model.addAttribute("usuarios", usuarioService.listarTodos());
        return "usuario/listagem";
    }

    @GetMapping("/form-inserir")
    public String abrirFormularioInserir(Model model) {
        Usuario usuario = new Usuario();
        usuario.setAtivo(true);
        usuario.setTipoUsuario(TipoUsuario.USUARIO);

        model.addAttribute("usuario", usuario);
        prepararFormulario(model, false);
        return "usuario/formulario";
    }

    @GetMapping("/form-alterar/{id}")
    public String abrirFormularioAlterar(@PathVariable Long id,
                                         Model model,
                                         RedirectAttributes redirectAttributes) {
        Usuario usuario = usuarioService.buscarPorId(id);

        if (usuario == null) {
            redirectAttributes.addFlashAttribute("mensagemErro", "Usuário não encontrado.");
            return "redirect:/usuario/listar";
        }

        model.addAttribute("usuario", usuario);
        prepararFormulario(model, true);
        return "usuario/formulario";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("usuario") Usuario usuario,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {

        if (usuario.getId() != null && usuarioService.buscarPorId(usuario.getId()) == null) {
            redirectAttributes.addFlashAttribute("mensagemErro", "Usuário não encontrado.");
            return "redirect:/usuario/listar";
        }

        if (!bindingResult.hasFieldErrors("email") && usuarioService.emailJaCadastrado(usuario)) {
            bindingResult.rejectValue("email", "email.duplicado", "Este e-mail já está cadastrado.");
        }

        if (!bindingResult.hasFieldErrors("cpf") && usuarioService.cpfJaCadastrado(usuario)) {
            bindingResult.rejectValue("cpf", "cpf.duplicado", "Este CPF já está cadastrado.");
        }

        validarSenha(usuario, bindingResult);

        if (bindingResult.hasErrors()) {
            prepararFormulario(model, usuario.getId() != null);
            return "usuario/formulario";
        }

        boolean alteracao = usuario.getId() != null;
        usuarioService.salvar(usuario);

        String mensagem;

        if (alteracao) {
            mensagem = "Usuário alterado com sucesso.";
        } else {
            mensagem = "Usuário cadastrado com sucesso.";
        }

        redirectAttributes.addFlashAttribute("mensagemSucesso", mensagem);

        return "redirect:/usuario/listar";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (usuarioService.buscarPorId(id) == null) {
            redirectAttributes.addFlashAttribute("mensagemErro", "Usuário não encontrado.");
            return "redirect:/usuario/listar";
        }

        usuarioService.excluir(id);
        redirectAttributes.addFlashAttribute("mensagemSucesso", "Usuário excluído com sucesso.");
        return "redirect:/usuario/listar";
    }

    private void prepararFormulario(Model model, boolean alteracao) {
        model.addAttribute("tiposUsuario", TipoUsuario.values());

        if (alteracao) {
            model.addAttribute("tituloFormulario", "Alterar usuário");
            model.addAttribute("textoBotao", "Salvar alterações");
        } else {
            model.addAttribute("tituloFormulario", "Cadastrar usuário");
            model.addAttribute("textoBotao", "Cadastrar");
        }
    }

    private void validarSenha(Usuario usuario, BindingResult bindingResult) {
        String novaSenha = usuario.getNovaSenha();
        boolean novoCadastro = usuario.getId() == null;

        if (novoCadastro && (novaSenha == null || novaSenha.isBlank())) {
            bindingResult.rejectValue("novaSenha", "senha.obrigatoria", "Informe uma senha de acesso.");
            return;
        }

        if (novaSenha != null && !novaSenha.isBlank()
                && (novaSenha.length() < 8 || novaSenha.length() > 72)) {
            bindingResult.rejectValue("novaSenha", "senha.tamanho",
                    "A senha deve ter entre 8 e 72 caracteres.");
        }
    }
}
