package br.com.moggerbase.controller;

import br.com.moggerbase.model.Aluno;
import br.com.moggerbase.model.AreaProfissional;
import br.com.moggerbase.model.LocalTreino;
import br.com.moggerbase.model.NivelAtividade;
import br.com.moggerbase.model.NivelEstresse;
import br.com.moggerbase.model.Personal;
import br.com.moggerbase.model.PlanoIa;
import br.com.moggerbase.model.PrioridadePlano;
import br.com.moggerbase.model.QuestionarioAluno;
import br.com.moggerbase.model.StatusPlano;
import br.com.moggerbase.repository.AlunoRepository;
import br.com.moggerbase.repository.HistoricoValidacaoPlanoRepository;
import br.com.moggerbase.repository.PersonalRepository;
import br.com.moggerbase.repository.PlanoIaRepository;
import br.com.moggerbase.repository.QuestionarioAlunoRepository;
import br.com.moggerbase.service.PlanoIaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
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
class QuestionarioIaProfissionalIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private AlunoRepository alunoRepository;
    @Autowired private QuestionarioAlunoRepository questionarioRepository;
    @Autowired private PlanoIaRepository planoRepository;
    @Autowired private PersonalRepository personalRepository;
    @Autowired private HistoricoValidacaoPlanoRepository historicoRepository;
    @Autowired private PlanoIaService planoIaService;

    @Test
    @WithMockUser(username = "admin@exemplo.com", roles = "ADMINISTRADOR")
    void deveSalvarQuestionarioAdaptadoEGerarTresPropostasPrioritarias() throws Exception {
        Aluno aluno = novoAluno("marta.questionario@exemplo.com", "Marta Ferreira");

        mockMvc.perform(get("/questionario/aluno/{id}", aluno.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("QUESTIONÁRIO DO ALUNO")));

        mockMvc.perform(post("/questionario/salvar")
                        .param("alunoId", aluno.getId().toString())
                        .param("nivelAtividade", "INICIANTE")
                        .param("diasTreino", "3")
                        .param("minutosPorTreino", "45")
                        .param("localTreino", "CLINICA_REABILITACAO")
                        .param("equipamentosDisponiveis", "Elásticos e apoio de marcha")
                        .param("horasSono", "7")
                        .param("aguaLitros", "2.0")
                        .param("refeicoesPorDia", "4")
                        .param("restricoesAlimentares", "Sem restrições conhecidas")
                        .param("preferenciasAlimentares", "Alimentos caseiros")
                        .param("deficienciaVisual", "true")
                        .param("deficienciaMotora", "true")
                        .param("emReabilitacao", "true")
                        .param("sequelaNeurologica", "true")
                        .param("condicoesClinicas", "Sequela de AVC")
                        .param("limitacoes", "Mobilidade reduzida no lado direito")
                        .param("nivelEstresse", "MODERADO")
                        .param("buscaApoioPsicologico", "true")
                        .param("recursoAcessibilidade", "LEITOR_TELA")
                        .param("consentimentoDados", "true")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/questionario/resumo/*"));

        QuestionarioAluno questionario = questionarioRepository.findByAlunoId(aluno.getId()).orElseThrow();
        mockMvc.perform(post("/questionario/{id}/gerar-planos", questionario.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/questionario/resumo/" + questionario.getId()));

        var planos = planoRepository.findByAlunoIdOrderByDataGeracaoDesc(aluno.getId());
        assertThat(planos).hasSize(3);
        assertThat(planos).allMatch(plano -> plano.getPrioridade() == PrioridadePlano.ALTA);
        assertThat(planos).allMatch(plano -> plano.getStatus() == StatusPlano.AGUARDANDO_VALIDACAO);
        assertThat(planos).anyMatch(plano -> plano.getAreaProfissional() == AreaProfissional.FISIOTERAPIA);
        assertThat(planos).anyMatch(plano -> plano.getAreaProfissional() == AreaProfissional.NUTRICAO);
        assertThat(planos).anyMatch(plano -> plano.getAreaProfissional() == AreaProfissional.PSICOLOGIA);

        mockMvc.perform(get("/questionario/resumo/{id}", questionario.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Proposta automática — ainda não liberada")));
    }

    @Test
    @WithMockUser(username = "validador.educador@exemplo.com", roles = "PROFISSIONAL_SAUDE")
    void devePermitirSomenteValidacaoDaAreaERegistrarResponsavelTecnico() throws Exception {
        Personal profissional = new Personal();
        profissional.setNome("Rafael Educador");
        profissional.setEmail("validador.educador@exemplo.com");
        profissional.setCref("654321-G/SP");
        profissional.setEspecialidade("Treinamento funcional");
        profissional.setCidade("Sorocaba");
        profissional.setAtivo(true);
        personalRepository.save(profissional);

        Aluno aluno = novoAluno("aluno.validacao@exemplo.com", "Lucas Validação");
        QuestionarioAluno questionario = questionarioRepository.save(novoQuestionario(aluno));
        var planos = planoIaService.gerarPropostas(questionario);
        PlanoIa treino = planos.stream()
                .filter(plano -> plano.getAreaProfissional() == AreaProfissional.EDUCACAO_FISICA)
                .findFirst().orElseThrow();
        PlanoIa nutricao = planos.stream()
                .filter(plano -> plano.getAreaProfissional() == AreaProfissional.NUTRICAO)
                .findFirst().orElseThrow();

        mockMvc.perform(get("/profissional/fila"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Lucas Validação")))
                .andExpect(content().string(not(containsString("Proposta de orientação nutricional"))));

        mockMvc.perform(get("/profissional/plano/{id}", treino.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Revisão do profissional")));

        mockMvc.perform(get("/profissional/plano/{id}", nutricao.getId()))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/profissional/plano/{id}/decidir", treino.getId())
                        .param("decisao", "APROVADO")
                        .param("conteudoRevisado", treino.getConteudoProposto())
                        .param("observacao", "Reavaliar percepção de esforço em duas semanas.")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profissional/fila"));

        PlanoIa aprovado = planoRepository.findById(treino.getId()).orElseThrow();
        assertThat(aprovado.getStatus()).isEqualTo(StatusPlano.APROVADO);
        assertThat(aprovado.getConteudoRevisado())
                .startsWith("PLANO VALIDADO PELO PROFISSIONAL RESPONSÁVEL")
                .doesNotContain("AGUARDANDO VALIDAÇÃO");
        assertThat(aprovado.getProfissionalNome()).isEqualTo("Rafael Educador");
        assertThat(aprovado.getProfissionalRegistro()).isEqualTo("654321-G/SP");
        assertThat(historicoRepository.findByPlanoIdOrderByDataHoraDesc(treino.getId())).hasSize(1);
    }

    @Test
    @WithMockUser(username = "aluno.privacidade@exemplo.com", roles = "USUARIO")
    void alunoNaoDeveVerConteudoAutomaticoAntesDaAprovacao() throws Exception {
        Aluno aluno = novoAluno("aluno.privacidade@exemplo.com", "Aluno Privacidade");
        QuestionarioAluno questionario = questionarioRepository.save(novoQuestionario(aluno));
        planoIaService.gerarPropostas(questionario);

        mockMvc.perform(get("/minha-jornada"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Aluno Privacidade")));

        mockMvc.perform(get("/questionario/resumo/{id}", questionario.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("ainda não pode ser usada como plano final")))
                .andExpect(content().string(not(containsString("Estrutura sugerida para revisão"))));
    }

    @Test
    @WithMockUser(username = "usuario.comum@exemplo.com", roles = "USUARIO")
    void usuarioComumNaoDeveAcessarFilaProfissional() throws Exception {
        mockMvc.perform(get("/profissional/fila"))
                .andExpect(status().isForbidden());
    }

    private Aluno novoAluno(String email, String nome) {
        Aluno aluno = new Aluno();
        aluno.setNome(nome);
        aluno.setEmail(email);
        aluno.setTelefone("(15) 97777-1111");
        aluno.setDataNascimento(LocalDate.of(1980, 5, 10));
        aluno.setObjetivo("Saúde e condicionamento físico");
        aluno.setAtivo(true);
        return alunoRepository.save(aluno);
    }

    private QuestionarioAluno novoQuestionario(Aluno aluno) {
        QuestionarioAluno questionario = new QuestionarioAluno();
        questionario.setAluno(aluno);
        questionario.setNivelAtividade(NivelAtividade.INICIANTE);
        questionario.setDiasTreino(3);
        questionario.setMinutosPorTreino(45);
        questionario.setLocalTreino(LocalTreino.ACADEMIA);
        questionario.setHorasSono(7);
        questionario.setAguaLitros(new BigDecimal("2.0"));
        questionario.setRefeicoesPorDia(4);
        questionario.setNivelEstresse(NivelEstresse.MODERADO);
        questionario.setConsentimentoDados(true);
        return questionario;
    }
}
