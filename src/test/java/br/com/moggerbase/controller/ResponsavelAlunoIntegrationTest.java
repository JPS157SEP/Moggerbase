package br.com.moggerbase.controller;

import br.com.moggerbase.model.Aluno;
import br.com.moggerbase.model.ResponsavelLegal;
import br.com.moggerbase.repository.AlunoRepository;
import br.com.moggerbase.repository.ResponsavelLegalRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser(username = "admin.teste@moggerbase.com.br", roles = "ADMINISTRADOR")
class ResponsavelAlunoIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ResponsavelLegalRepository responsavelLegalRepository;

    @Autowired
    private AlunoRepository alunoRepository;

    @Test
    void deveExigirResponsavelParaAlunoMenorEProtegerOVinculo() throws Exception {
        ResponsavelLegal responsavel = new ResponsavelLegal();
        responsavel.setNome("Marina Souza");
        responsavel.setCpf("333.333.333-33");
        responsavel.setEmail("marina.responsavel@exemplo.com");
        responsavel.setTelefone("(15) 98888-3333");
        responsavel.setParentesco("Mãe");
        responsavel.setAtivo(true);
        responsavel = responsavelLegalRepository.save(responsavel);

        String nascimentoMenor = LocalDate.now().minusYears(12).toString();

        mockMvc.perform(post("/aluno/salvar")
                        .param("nome", "Pedro Souza")
                        .param("email", "pedro.aluno@exemplo.com")
                        .param("telefone", "(15) 97777-4444")
                        .param("dataNascimento", nascimentoMenor)
                        .param("objetivo", "Condicionamento físico")
                        .param("ativo", "true")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(
                        "Selecione o responsável legal do aluno menor de idade.")));

        assertThat(alunoRepository.findAll())
                .noneMatch(aluno -> aluno.getEmail().equals("pedro.aluno@exemplo.com"));

        mockMvc.perform(post("/aluno/salvar")
                        .param("nome", "Pedro Souza")
                        .param("email", "pedro.aluno@exemplo.com")
                        .param("telefone", "(15) 97777-4444")
                        .param("dataNascimento", nascimentoMenor)
                        .param("objetivo", "Condicionamento físico")
                        .param("responsavelLegal", responsavel.getId().toString())
                        .param("ativo", "true")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/aluno/listar"));

        Aluno aluno = alunoRepository.findAll().stream()
                .filter(item -> item.getEmail().equals("pedro.aluno@exemplo.com"))
                .findFirst()
                .orElseThrow();
        assertThat(aluno.getResponsavelLegal()).isNotNull();
        assertThat(aluno.getResponsavelLegal().getId()).isEqualTo(responsavel.getId());

        mockMvc.perform(post("/responsavel/excluir/{id}", responsavel.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/responsavel/listar"));
        assertThat(responsavelLegalRepository.existsById(responsavel.getId())).isTrue();

        alunoRepository.deleteById(aluno.getId());
        mockMvc.perform(post("/responsavel/excluir/{id}", responsavel.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/responsavel/listar"));
        assertThat(responsavelLegalRepository.existsById(responsavel.getId())).isFalse();
    }
}
