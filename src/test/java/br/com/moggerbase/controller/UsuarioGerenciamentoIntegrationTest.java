package br.com.moggerbase.controller;

import br.com.moggerbase.model.Usuario;
import br.com.moggerbase.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser(username = "admin.teste@moggerbase.com.br", roles = "ADMINISTRADOR")
class UsuarioGerenciamentoIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void deveRealizarGerenciamentoCompletoDeUsuario() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("MOGGER BASE")));

        mockMvc.perform(get("/usuario/form-inserir"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Cadastrar usuário")));

        mockMvc.perform(post("/usuario/salvar")
                        .param("nome", "Carlos Oliveira")
                        .param("cpf", "222.222.222-22")
                        .param("email", "carlos.teste@exemplo.com")
                        .param("telefone", "(15) 98888-2222")
                        .param("dataNascimento", "1998-07-15")
                        .param("cidade", "Sorocaba")
                        .param("estado", "SP")
                        .param("tipoUsuario", "USUARIO")
                        .param("novaSenha", "Usuario@123")
                        .param("ativo", "true")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/usuario/listar"));

        Usuario usuarioSalvo = null;

        for (Usuario usuario : usuarioRepository.findAll()) {
            if (usuario.getEmail().equals("carlos.teste@exemplo.com")) {
                usuarioSalvo = usuario;
            }
        }

        assertThat(usuarioSalvo).isNotNull();
        assertThat(usuarioSalvo.getSenha()).isNotEqualTo("Usuario@123");
        assertThat(passwordEncoder.matches("Usuario@123", usuarioSalvo.getSenha())).isTrue();
        String senhaCriptografada = usuarioSalvo.getSenha();

        mockMvc.perform(get("/usuario/listar"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Carlos Oliveira")));

        mockMvc.perform(get("/usuario/form-alterar/{id}", usuarioSalvo.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Alterar usuário")));

        mockMvc.perform(post("/usuario/salvar")
                        .param("id", usuarioSalvo.getId().toString())
                        .param("nome", "Carlos Oliveira Atualizado")
                        .param("cpf", "222.222.222-22")
                        .param("email", "carlos.teste@exemplo.com")
                        .param("telefone", "(15) 97777-3333")
                        .param("dataNascimento", "1998-07-15")
                        .param("cidade", "Votorantim")
                        .param("estado", "SP")
                        .param("tipoUsuario", "USUARIO")
                        .param("ativo", "true")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/usuario/listar"));

        Usuario usuarioAlterado = usuarioRepository.findById(usuarioSalvo.getId()).orElseThrow();
        assertThat(usuarioAlterado.getNome()).isEqualTo("Carlos Oliveira Atualizado");
        assertThat(usuarioAlterado.getCidade()).isEqualTo("Votorantim");
        assertThat(usuarioAlterado.getSenha()).isEqualTo(senhaCriptografada);

        mockMvc.perform(post("/usuario/excluir/{id}", usuarioSalvo.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/usuario/listar"));

        assertThat(usuarioRepository.existsById(usuarioSalvo.getId())).isFalse();
    }
}
