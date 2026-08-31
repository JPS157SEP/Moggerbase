package br.com.moggerbase.controller;

import br.com.moggerbase.model.Usuario;
import br.com.moggerbase.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AutenticacaoIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void deveExigirLoginParaOsCadastros() throws Exception {
        mockMvc.perform(get("/cadastros"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void deveAutenticarAdministradorEPermitirCadastros() throws Exception {
        Usuario administrador = usuarioRepository.findByEmailIgnoreCase("admin.teste@moggerbase.com.br")
                .orElseThrow();
        assertThat(passwordEncoder.matches("Teste@123", administrador.getSenha())).isTrue();

        MvcResult resultadoLogin = mockMvc.perform(post("/login")
                        .param("email", "admin.teste@moggerbase.com.br")
                        .param("senha", "Teste@123")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andReturn();

        MockHttpSession sessao = (MockHttpSession) resultadoLogin.getRequest().getSession(false);
        assertThat(sessao).isNotNull();

        mockMvc.perform(get("/cadastros").session(sessao))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("GERENCIAMENTO")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Usuários e acessos")));
    }

    @Test
    @WithMockUser(username = "usuario@exemplo.com", roles = "USUARIO")
    void deveBloquearCadastrosParaUsuarioComum() throws Exception {
        mockMvc.perform(get("/cadastros"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@exemplo.com", roles = "ADMINISTRADOR")
    void devePermitirCadastrosParaAdministrador() throws Exception {
        mockMvc.perform(get("/cadastros"))
                .andExpect(status().isOk());
    }
}
