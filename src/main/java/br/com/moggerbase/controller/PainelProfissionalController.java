package br.com.moggerbase.controller;

import br.com.moggerbase.model.PlanoIa;
import br.com.moggerbase.model.StatusPlano;
import br.com.moggerbase.service.PlanoIaService;
import br.com.moggerbase.service.ProfissionalAutenticado;
import br.com.moggerbase.service.ProfissionalLogadoService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/profissional")
public class PainelProfissionalController {

    private final PlanoIaService planoIaService;
    private final ProfissionalLogadoService profissionalLogadoService;

    public PainelProfissionalController(PlanoIaService planoIaService,
                                       ProfissionalLogadoService profissionalLogadoService) {
        this.planoIaService = planoIaService;
        this.profissionalLogadoService = profissionalLogadoService;
    }

    @GetMapping("/fila")
    public String fila(Model model, Authentication authentication) {
        boolean administrador = possuiPerfil(authentication, "ROLE_ADMINISTRADOR");
        ProfissionalAutenticado profissional = administrador ? null : buscarProfissional(authentication);
        model.addAttribute("administrador", administrador);
        model.addAttribute("profissional", profissional);
        model.addAttribute("planos", planoIaService.listarFila(
                profissional == null ? null : profissional.area()));
        return "profissional/fila";
    }

    @GetMapping("/plano/{id}")
    public String revisar(@PathVariable Long id, Model model,
                          Authentication authentication,
                          RedirectAttributes redirectAttributes) {
        PlanoIa plano = planoIaService.buscarPorId(id);
        if (plano == null) {
            redirectAttributes.addFlashAttribute("mensagemErro", "Plano não encontrado.");
            return "redirect:/profissional/fila";
        }

        boolean administrador = possuiPerfil(authentication, "ROLE_ADMINISTRADOR");
        ProfissionalAutenticado profissional = administrador ? null : buscarProfissional(authentication);
        if (!administrador && plano.getAreaProfissional() != profissional.area()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        model.addAttribute("plano", plano);
        model.addAttribute("questionario", plano.getQuestionario());
        model.addAttribute("historico", planoIaService.listarHistorico(plano.getId()));
        model.addAttribute("administrador", administrador);
        model.addAttribute("profissional", profissional);
        return "profissional/revisao";
    }

    @PostMapping("/plano/{id}/decidir")
    public String decidir(@PathVariable Long id,
                          @RequestParam StatusPlano decisao,
                          @RequestParam(required = false) String conteudoRevisado,
                          @RequestParam(required = false) String observacao,
                          Authentication authentication,
                          RedirectAttributes redirectAttributes) {
        if (possuiPerfil(authentication, "ROLE_ADMINISTRADOR")) {
            redirectAttributes.addFlashAttribute("mensagemErro",
                    "O administrador pode acompanhar a fila, mas somente o profissional habilitado pode validar.");
            return "redirect:/profissional/plano/" + id;
        }

        PlanoIa plano = planoIaService.buscarPorId(id);
        if (plano == null) {
            redirectAttributes.addFlashAttribute("mensagemErro", "Plano não encontrado.");
            return "redirect:/profissional/fila";
        }

        ProfissionalAutenticado profissional = buscarProfissional(authentication);
        try {
            planoIaService.registrarDecisao(plano, profissional, decisao, conteudoRevisado, observacao);
            redirectAttributes.addFlashAttribute("mensagemSucesso",
                    "Decisão registrada com identificação do responsável técnico.");
        } catch (IllegalArgumentException | IllegalStateException excecao) {
            redirectAttributes.addFlashAttribute("mensagemErro", excecao.getMessage());
            return "redirect:/profissional/plano/" + id;
        }
        return "redirect:/profissional/fila";
    }

    private ProfissionalAutenticado buscarProfissional(Authentication authentication) {
        return profissionalLogadoService.buscarPorEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "O acesso não está ligado a um cadastro profissional."));
    }

    private boolean possuiPerfil(Authentication authentication, String perfil) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(autoridade -> autoridade.getAuthority().equals(perfil));
    }
}
