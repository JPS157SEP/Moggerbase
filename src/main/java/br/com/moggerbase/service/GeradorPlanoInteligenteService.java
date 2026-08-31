package br.com.moggerbase.service;

import br.com.moggerbase.model.AreaProfissional;
import br.com.moggerbase.model.NivelAtividade;
import br.com.moggerbase.model.NivelEstresse;
import br.com.moggerbase.model.PlanoIa;
import br.com.moggerbase.model.PrioridadePlano;
import br.com.moggerbase.model.QuestionarioAluno;
import br.com.moggerbase.model.StatusPlano;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

@Service
public class GeradorPlanoInteligenteService {

    public List<PlanoIa> gerarPropostas(QuestionarioAluno questionario, int versao) {
        PrioridadePlano prioridade = exigePrioridade(questionario)
                ? PrioridadePlano.ALTA : PrioridadePlano.NORMAL;
        String motivo = montarMotivoPrioridade(questionario);
        AreaProfissional areaTreino = exigeFisioterapia(questionario)
                ? AreaProfissional.FISIOTERAPIA : AreaProfissional.EDUCACAO_FISICA;

        List<PlanoIa> propostas = new ArrayList<>();
        propostas.add(criarPlano(questionario, versao, areaTreino, prioridade, motivo,
                "Proposta de atividade física", gerarTreino(questionario)));
        propostas.add(criarPlano(questionario, versao, AreaProfissional.NUTRICAO, prioridade, motivo,
                "Proposta de orientação nutricional", gerarNutricao(questionario)));
        propostas.add(criarPlano(questionario, versao, AreaProfissional.PSICOLOGIA, prioridade, motivo,
                "Proposta de apoio psicológico", gerarApoioPsicologico(questionario)));
        return propostas;
    }

    private PlanoIa criarPlano(QuestionarioAluno questionario, int versao, AreaProfissional area,
                               PrioridadePlano prioridade, String motivo, String titulo, String conteudo) {
        PlanoIa plano = new PlanoIa();
        plano.setQuestionario(questionario);
        plano.setAluno(questionario.getAluno());
        plano.setVersao(versao);
        plano.setAreaProfissional(area);
        plano.setPrioridade(prioridade);
        plano.setMotivoPrioridade(motivo);
        plano.setStatus(StatusPlano.AGUARDANDO_VALIDACAO);
        plano.setTitulo(titulo);
        plano.setConteudoProposto(conteudo);
        plano.setDataGeracao(LocalDateTime.now());
        return plano;
    }

    private boolean exigePrioridade(QuestionarioAluno q) {
        int idade = Period.between(q.getAluno().getDataNascimento(), java.time.LocalDate.now()).getYears();
        return idade >= 60 || q.possuiAtencaoClinica();
    }

    private boolean exigeFisioterapia(QuestionarioAluno q) {
        return q.isEmReabilitacao() || q.isDeficienciaMotora() || q.isSequelaNeurologica();
    }

    private String montarMotivoPrioridade(QuestionarioAluno q) {
        List<String> motivos = new ArrayList<>();
        int idade = Period.between(q.getAluno().getDataNascimento(), java.time.LocalDate.now()).getYears();
        if (idade >= 60) motivos.add("idade igual ou superior a 60 anos");
        if (q.possuiDeficiencia()) motivos.add("necessidade de acessibilidade informada");
        if (q.isEmReabilitacao()) motivos.add("processo de reabilitação");
        if (q.isCondicaoCardiaca()) motivos.add("condição cardíaca informada");
        if (q.isHipertensao()) motivos.add("hipertensão informada");
        if (q.isDiabetes()) motivos.add("diabetes informado");
        if (q.isSequelaNeurologica()) motivos.add("sequela neurológica informada");
        if (q.isGestante()) motivos.add("gestação informada");
        return motivos.isEmpty() ? "Sem sinalização especial automática." : String.join("; ", motivos) + ".";
    }

    private String gerarTreino(QuestionarioAluno q) {
        String intensidade = switch (q.getNivelAtividade()) {
            case SEDENTARIO, INICIANTE -> "progressão inicial leve e gradual";
            case INTERMEDIARIO -> "progressão moderada, respeitando recuperação e técnica";
            case AVANCADO -> "progressão compatível com experiência, sem exceder limites clínicos";
        };
        String seguranca = q.possuiAtencaoClinica()
                ? "Há sinalizações clínicas ou de acessibilidade. O profissional deve confirmar liberação médica quando aplicável e definir adaptações antes do início."
                : "Confirmar técnica, tolerância ao esforço e recuperação antes de aumentar volume ou intensidade.";
        String acessibilidade = q.getRecursoAcessibilidade() == null
                ? "Nenhum recurso específico foi selecionado."
                : "Priorizar " + q.getRecursoAcessibilidade().getDescricao().toLowerCase() + " nas instruções e no acompanhamento.";

        return "PROPOSTA AUTOMÁTICA — AGUARDANDO VALIDAÇÃO PROFISSIONAL\n\n"
                + "Objetivo informado: " + q.getAluno().getObjetivo() + ".\n"
                + "Disponibilidade: " + q.getDiasTreino() + " dia(s) por semana, até "
                + q.getMinutosPorTreino() + " minutos por sessão.\n"
                + "Local preferido: " + q.getLocalTreino().getDescricao() + ".\n"
                + "Diretriz inicial: " + intensidade + ".\n\n"
                + "Estrutura sugerida para revisão:\n"
                + "1. Preparação e mobilidade compatíveis com as limitações informadas.\n"
                + "2. Parte principal combinando força, capacidade cardiorrespiratória e coordenação conforme o objetivo.\n"
                + "3. Volta à calma e registro de percepção de esforço, dor e fadiga.\n\n"
                + "Equipamentos disponíveis: " + textoOu(q.getEquipamentosDisponiveis(), "não informados") + ".\n"
                + "Acessibilidade: " + acessibilidade + "\n"
                + "Atenção profissional: " + seguranca + "\n\n"
                + "Esta proposta é apoio à decisão e não substitui avaliação física, fisioterapêutica ou médica.";
    }

    private String gerarNutricao(QuestionarioAluno q) {
        String sono = q.getHorasSono() < 7
                ? "O sono informado está abaixo de 7 horas; considerar rotina de recuperação na avaliação."
                : "Manter regularidade de sono e observar recuperação.";
        String clinico = q.isDiabetes() || q.isHipertensao() || q.isGestante() || q.isCondicaoCardiaca()
                ? "A condição clínica sinalizada exige avaliação nutricional individual e, quando aplicável, alinhamento médico."
                : "Ajustar quantidades somente após avaliação individual do nutricionista.";

        return "PROPOSTA AUTOMÁTICA — AGUARDANDO VALIDAÇÃO DE NUTRICIONISTA\n\n"
                + "Objetivo informado: " + q.getAluno().getObjetivo() + ".\n"
                + "Rotina relatada: " + q.getRefeicoesPorDia() + " refeição(ões) por dia e aproximadamente "
                + q.getAguaLitros() + " litro(s) de água.\n\n"
                + "Diretrizes para revisão:\n"
                + "1. Organizar refeições em horários compatíveis com treino, estudo ou trabalho.\n"
                + "2. Priorizar variedade de alimentos in natura e fontes adequadas de energia e proteína.\n"
                + "3. Revisar hidratação conforme rotina, clima, atividade e condições clínicas.\n"
                + "4. Respeitar restrições, preferências culturais e acesso a alimentos.\n\n"
                + "Restrições informadas: " + textoOu(q.getRestricoesAlimentares(), "nenhuma") + ".\n"
                + "Preferências informadas: " + textoOu(q.getPreferenciasAlimentares(), "não informadas") + ".\n"
                + "Recuperação: " + sono + "\n"
                + "Atenção profissional: " + clinico + "\n\n"
                + "A proposta não contém prescrição calórica nem substitui consulta nutricional.";
    }

    private String gerarApoioPsicologico(QuestionarioAluno q) {
        String foco = q.getNivelEstresse() == NivelEstresse.ALTO || q.isBuscaApoioPsicologico()
                ? "Priorizar acolhimento, identificação de barreiras, rede de apoio e encaminhamento quando necessário."
                : "Acompanhar motivação, autopercepção e consistência sem cobrança excessiva.";

        return "PROPOSTA AUTOMÁTICA — AGUARDANDO VALIDAÇÃO DE PSICÓLOGO\n\n"
                + "Objetivo informado: " + q.getAluno().getObjetivo() + ".\n"
                + "Nível de estresse relatado: " + q.getNivelEstresse().getDescricao() + ".\n\n"
                + "Diretrizes para revisão:\n"
                + "1. Definir metas pequenas, observáveis e ajustáveis.\n"
                + "2. Registrar bem-estar, motivação e obstáculos ao longo da semana.\n"
                + "3. Reforçar autonomia e uma relação saudável com atividade física e alimentação.\n"
                + "4. Adaptar a comunicação ao recurso de acessibilidade escolhido.\n\n"
                + "Foco sugerido: " + foco + "\n"
                + "Observações do aluno: " + textoOu(q.getObservacoes(), "não informadas") + ".\n\n"
                + "Esta proposta não realiza diagnóstico e não substitui atendimento psicológico ou de emergência.";
    }

    private String textoOu(String valor, String alternativa) {
        return valor == null || valor.isBlank() ? alternativa : valor.trim();
    }
}
