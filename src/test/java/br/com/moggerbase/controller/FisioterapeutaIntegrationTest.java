package br.com.moggerbase.controller;

import br.com.moggerbase.model.Fisioterapeuta;
import br.com.moggerbase.repository.FisioterapeutaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser(username = "admin.teste@moggerbase.com.br", roles = "ADMINISTRADOR")
class FisioterapeutaIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FisioterapeutaRepository fisioterapeutaRepository;

    @Test
    void deveCadastrarAlterarListarEExcluirFisioterapeuta() throws Exception {
        mockMvc.perform(post("/fisioterapeuta/salvar")
                        .param("nome", "Fernanda Lima")
                        .param("email", "fernanda.fisio@exemplo.com")
                        .param("crefito", "123456-F/SP")
                        .param("especialidade", "Fisioterapia esportiva")
                        .param("cidade", "Sorocaba")
                        .param("ativo", "true")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/fisioterapeuta/listar"));

        Fisioterapeuta fisioterapeuta = fisioterapeutaRepository.findAll().stream()
                .filter(item -> item.getEmail().equals("fernanda.fisio@exemplo.com"))
                .findFirst()
                .orElseThrow();

        mockMvc.perform(get("/fisioterapeuta/listar"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Fernanda Lima")));

        mockMvc.perform(post("/fisioterapeuta/salvar")
                        .param("id", fisioterapeuta.getId().toString())
                        .param("nome", "Fernanda Lima Atualizada")
                        .param("email", "fernanda.fisio@exemplo.com")
                        .param("crefito", "123456-F/SP")
                        .param("especialidade", "Fisioterapia ortopédica")
                        .param("cidade", "Votorantim")
                        .param("ativo", "true")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/fisioterapeuta/listar"));

        Fisioterapeuta alterado = fisioterapeutaRepository.findById(fisioterapeuta.getId()).orElseThrow();
        assertThat(alterado.getNome()).isEqualTo("Fernanda Lima Atualizada");
        assertThat(alterado.getCidade()).isEqualTo("Votorantim");

        mockMvc.perform(post("/fisioterapeuta/excluir/{id}", fisioterapeuta.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/fisioterapeuta/listar"));
        assertThat(fisioterapeutaRepository.existsById(fisioterapeuta.getId())).isFalse();
    }
}
