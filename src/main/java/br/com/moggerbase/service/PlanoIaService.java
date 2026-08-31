package br.com.moggerbase.service;

import br.com.moggerbase.model.AreaProfissional;
import br.com.moggerbase.model.HistoricoValidacaoPlano;
import br.com.moggerbase.model.PlanoIa;
import br.com.moggerbase.model.PrioridadePlano;
import br.com.moggerbase.model.QuestionarioAluno;
import br.com.moggerbase.model.StatusPlano;
import br.com.moggerbase.repository.HistoricoValidacaoPlanoRepository;
import br.com.moggerbase.repository.PlanoIaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class PlanoIaService {

    private static final List<StatusPlano> STATUS_FILA = List.of(
            StatusPlano.AGUARDANDO_VALIDACAO, StatusPlano.MAIS_INFORMACOES);

    private final PlanoIaRepository planoRepository;
    private final HistoricoValidacaoPlanoRepository historicoRepository;
    private final GeradorPlanoInteligenteService geradorPlano;

    public PlanoIaService(PlanoIaRepository planoRepository,
                          HistoricoValidacaoPlanoRepository historicoRepository,
                          GeradorPlanoInteligenteService geradorPlano) {
        this.planoRepository = planoRepository;
        this.historicoRepository = historicoRepository;
        this.geradorPlano = geradorPlano;
    }

    public PlanoIa buscarPorId(Long id) {
        return planoRepository.findById(id).orElse(null);
    }

    public List<PlanoIa> listarPorAluno(Long alunoId) {
        return planoRepository.findByAlunoIdOrderByDataGeracaoDesc(alunoId);
    }

    public List<HistoricoValidacaoPlano> listarHistorico(Long planoId) {
        return historicoRepository.findByPlanoIdOrderByDataHoraDesc(planoId);
    }

    public List<PlanoIa> listarFila(AreaProfissional area) {
        List<PlanoIa> planos = area == null
                ? planoRepository.findByStatusIn(STATUS_FILA)
                : planoRepository.findByAreaProfissionalAndStatusIn(area, STATUS_FILA);
        planos.sort(Comparator
                .comparing((PlanoIa plano) -> plano.getPrioridade() == PrioridadePlano.ALTA ? 0 : 1)
                .thenComparing(PlanoIa::getDataGeracao));
        return planos;
    }

    @Transactional
    public List<PlanoIa> gerarPropostas(QuestionarioAluno questionario) {
        List<PlanoIa> existentes = planoRepository
                .findByQuestionarioIdOrderByVersaoDescDataGeracaoDesc(questionario.getId());
        int proximaVersao = existentes.stream()
                .map(PlanoIa::getVersao)
                .max(Integer::compareTo)
                .orElse(0) + 1;

        existentes.stream()
                .filter(plano -> plano.getStatus() == StatusPlano.AGUARDANDO_VALIDACAO
                        || plano.getStatus() == StatusPlano.MAIS_INFORMACOES)
                .forEach(plano -> plano.setStatus(StatusPlano.SUBSTITUIDO));
        planoRepository.saveAll(existentes);

        return planoRepository.saveAll(geradorPlano.gerarPropostas(questionario, proximaVersao));
    }

    @Transactional
    public void registrarDecisao(PlanoIa plano, ProfissionalAutenticado profissional,
                                 StatusPlano decisao, String conteudoRevisado, String observacao) {
        if (!profissional.ativo()) {
            throw new IllegalStateException("O registro profissional está inativo.");
        }
        if (plano.getAreaProfissional() != profissional.area()) {
            throw new IllegalStateException("Este plano pertence a outra área profissional.");
        }
        if (plano.getStatus() != StatusPlano.AGUARDANDO_VALIDACAO
                && plano.getStatus() != StatusPlano.MAIS_INFORMACOES) {
            throw new IllegalStateException("Este plano não está disponível para uma nova decisão.");
        }
        if (decisao != StatusPlano.APROVADO && decisao != StatusPlano.REPROVADO
                && decisao != StatusPlano.MAIS_INFORMACOES) {
            throw new IllegalArgumentException("Decisão profissional inválida.");
        }
        if ((decisao == StatusPlano.REPROVADO || decisao == StatusPlano.MAIS_INFORMACOES)
                && (observacao == null || observacao.isBlank())) {
            throw new IllegalArgumentException("Explique o motivo da decisão ou os dados necessários.");
        }

        String revisado = conteudoRevisado == null || conteudoRevisado.isBlank()
                ? plano.getConteudoProposto() : conteudoRevisado.trim();
        if (decisao == StatusPlano.APROVADO) {
            revisado = revisado.replaceFirst(
                    "(?m)^PROPOSTA AUTOMÁTICA — AGUARDANDO VALIDAÇÃO[^\\r\\n]*",
                    "PLANO VALIDADO PELO PROFISSIONAL RESPONSÁVEL");
        }
        if (revisado.length() > 12000) {
            throw new IllegalArgumentException("O conteúdo revisado deve ter no máximo 12000 caracteres.");
        }
        if (observacao != null && observacao.length() > 2000) {
            throw new IllegalArgumentException("A observação deve ter no máximo 2000 caracteres.");
        }

        plano.setConteudoRevisado(revisado);
        plano.setObservacaoProfissional(observacao == null ? null : observacao.trim());
        plano.setStatus(decisao);
        plano.setDataValidacao(LocalDateTime.now());
        plano.setProfissionalNome(profissional.nome());
        plano.setProfissionalEmail(profissional.email());
        plano.setProfissionalRegistro(profissional.registro());
        planoRepository.save(plano);

        HistoricoValidacaoPlano historico = new HistoricoValidacaoPlano();
        historico.setPlano(plano);
        historico.setAcao(decisao);
        historico.setAreaProfissional(profissional.area());
        historico.setProfissionalNome(profissional.nome());
        historico.setProfissionalEmail(profissional.email());
        historico.setProfissionalRegistro(profissional.registro());
        historico.setObservacao(observacao == null ? null : observacao.trim());
        historico.setDataHora(LocalDateTime.now());
        historicoRepository.save(historico);
    }
}
