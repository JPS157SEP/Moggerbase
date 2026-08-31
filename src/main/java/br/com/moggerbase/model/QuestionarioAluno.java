package br.com.moggerbase.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "questionarios_aluno")
public class QuestionarioAluno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "aluno_id", nullable = false, unique = true)
    private Aluno aluno;

    @NotNull(message = "Selecione o nível de atividade.")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private NivelAtividade nivelAtividade;

    @NotNull(message = "Informe quantos dias por semana estão disponíveis.")
    @Min(value = 1, message = "Informe ao menos 1 dia por semana.")
    @Max(value = 7, message = "O máximo é 7 dias por semana.")
    private Integer diasTreino;

    @NotNull(message = "Informe a duração disponível para cada atividade.")
    @Min(value = 15, message = "A duração mínima é de 15 minutos.")
    @Max(value = 180, message = "A duração máxima é de 180 minutos.")
    private Integer minutosPorTreino;

    @NotNull(message = "Selecione onde pretende realizar as atividades.")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private LocalTreino localTreino;

    @Size(max = 500, message = "Os equipamentos devem ter no máximo 500 caracteres.")
    @Column(length = 500)
    private String equipamentosDisponiveis;

    @NotNull(message = "Informe a média de horas de sono.")
    @Min(value = 1, message = "Informe ao menos 1 hora de sono.")
    @Max(value = 14, message = "Informe no máximo 14 horas de sono.")
    private Integer horasSono;

    @NotNull(message = "Informe o consumo aproximado de água.")
    @DecimalMin(value = "0.5", message = "Informe ao menos 0,5 litro.")
    @DecimalMax(value = "10.0", message = "Informe no máximo 10 litros.")
    @Column(precision = 4, scale = 1)
    private BigDecimal aguaLitros;

    @NotNull(message = "Informe quantas refeições costuma fazer.")
    @Min(value = 1, message = "Informe ao menos 1 refeição.")
    @Max(value = 10, message = "Informe no máximo 10 refeições.")
    private Integer refeicoesPorDia;

    @Size(max = 1000, message = "As restrições devem ter no máximo 1000 caracteres.")
    @Lob
    private String restricoesAlimentares;

    @Size(max = 1000, message = "As preferências devem ter no máximo 1000 caracteres.")
    @Lob
    private String preferenciasAlimentares;

    private boolean deficienciaVisual;
    private boolean deficienciaAuditiva;
    private boolean deficienciaMotora;
    private boolean deficienciaIntelectual;
    private boolean emReabilitacao;
    private boolean condicaoCardiaca;
    private boolean hipertensao;
    private boolean diabetes;
    private boolean sequelaNeurologica;
    private boolean gestante;

    @Size(max = 1500, message = "As condições clínicas devem ter no máximo 1500 caracteres.")
    @Lob
    private String condicoesClinicas;

    @Size(max = 1000, message = "Os medicamentos devem ter no máximo 1000 caracteres.")
    @Lob
    private String medicamentos;

    @Size(max = 1000, message = "O histórico de lesões deve ter no máximo 1000 caracteres.")
    @Lob
    private String historicoLesoes;

    @Size(max = 1500, message = "As limitações devem ter no máximo 1500 caracteres.")
    @Lob
    private String limitacoes;

    @NotNull(message = "Selecione o nível de estresse.")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NivelEstresse nivelEstresse;

    private boolean buscaApoioPsicologico;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private RecursoAcessibilidade recursoAcessibilidade;

    @Size(max = 1500, message = "As observações devem ter no máximo 1500 caracteres.")
    @Lob
    private String observacoes;

    @AssertTrue(message = "É necessário confirmar o consentimento para tratar os dados de saúde.")
    @Column(nullable = false)
    private boolean consentimentoDados;

    @Column(nullable = false)
    private LocalDateTime dataAtualizacao;

    @PrePersist
    @PreUpdate
    public void atualizarData() {
        dataAtualizacao = LocalDateTime.now();
    }

    public boolean possuiDeficiencia() {
        return deficienciaVisual || deficienciaAuditiva || deficienciaMotora || deficienciaIntelectual;
    }

    public boolean possuiAtencaoClinica() {
        return emReabilitacao || condicaoCardiaca || hipertensao || diabetes
                || sequelaNeurologica || gestante || possuiDeficiencia();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Aluno getAluno() { return aluno; }
    public void setAluno(Aluno aluno) { this.aluno = aluno; }
    public NivelAtividade getNivelAtividade() { return nivelAtividade; }
    public void setNivelAtividade(NivelAtividade nivelAtividade) { this.nivelAtividade = nivelAtividade; }
    public Integer getDiasTreino() { return diasTreino; }
    public void setDiasTreino(Integer diasTreino) { this.diasTreino = diasTreino; }
    public Integer getMinutosPorTreino() { return minutosPorTreino; }
    public void setMinutosPorTreino(Integer minutosPorTreino) { this.minutosPorTreino = minutosPorTreino; }
    public LocalTreino getLocalTreino() { return localTreino; }
    public void setLocalTreino(LocalTreino localTreino) { this.localTreino = localTreino; }
    public String getEquipamentosDisponiveis() { return equipamentosDisponiveis; }
    public void setEquipamentosDisponiveis(String equipamentosDisponiveis) { this.equipamentosDisponiveis = equipamentosDisponiveis; }
    public Integer getHorasSono() { return horasSono; }
    public void setHorasSono(Integer horasSono) { this.horasSono = horasSono; }
    public BigDecimal getAguaLitros() { return aguaLitros; }
    public void setAguaLitros(BigDecimal aguaLitros) { this.aguaLitros = aguaLitros; }
    public Integer getRefeicoesPorDia() { return refeicoesPorDia; }
    public void setRefeicoesPorDia(Integer refeicoesPorDia) { this.refeicoesPorDia = refeicoesPorDia; }
    public String getRestricoesAlimentares() { return restricoesAlimentares; }
    public void setRestricoesAlimentares(String restricoesAlimentares) { this.restricoesAlimentares = restricoesAlimentares; }
    public String getPreferenciasAlimentares() { return preferenciasAlimentares; }
    public void setPreferenciasAlimentares(String preferenciasAlimentares) { this.preferenciasAlimentares = preferenciasAlimentares; }
    public boolean isDeficienciaVisual() { return deficienciaVisual; }
    public void setDeficienciaVisual(boolean deficienciaVisual) { this.deficienciaVisual = deficienciaVisual; }
    public boolean isDeficienciaAuditiva() { return deficienciaAuditiva; }
    public void setDeficienciaAuditiva(boolean deficienciaAuditiva) { this.deficienciaAuditiva = deficienciaAuditiva; }
    public boolean isDeficienciaMotora() { return deficienciaMotora; }
    public void setDeficienciaMotora(boolean deficienciaMotora) { this.deficienciaMotora = deficienciaMotora; }
    public boolean isDeficienciaIntelectual() { return deficienciaIntelectual; }
    public void setDeficienciaIntelectual(boolean deficienciaIntelectual) { this.deficienciaIntelectual = deficienciaIntelectual; }
    public boolean isEmReabilitacao() { return emReabilitacao; }
    public void setEmReabilitacao(boolean emReabilitacao) { this.emReabilitacao = emReabilitacao; }
    public boolean isCondicaoCardiaca() { return condicaoCardiaca; }
    public void setCondicaoCardiaca(boolean condicaoCardiaca) { this.condicaoCardiaca = condicaoCardiaca; }
    public boolean isHipertensao() { return hipertensao; }
    public void setHipertensao(boolean hipertensao) { this.hipertensao = hipertensao; }
    public boolean isDiabetes() { return diabetes; }
    public void setDiabetes(boolean diabetes) { this.diabetes = diabetes; }
    public boolean isSequelaNeurologica() { return sequelaNeurologica; }
    public void setSequelaNeurologica(boolean sequelaNeurologica) { this.sequelaNeurologica = sequelaNeurologica; }
    public boolean isGestante() { return gestante; }
    public void setGestante(boolean gestante) { this.gestante = gestante; }
    public String getCondicoesClinicas() { return condicoesClinicas; }
    public void setCondicoesClinicas(String condicoesClinicas) { this.condicoesClinicas = condicoesClinicas; }
    public String getMedicamentos() { return medicamentos; }
    public void setMedicamentos(String medicamentos) { this.medicamentos = medicamentos; }
    public String getHistoricoLesoes() { return historicoLesoes; }
    public void setHistoricoLesoes(String historicoLesoes) { this.historicoLesoes = historicoLesoes; }
    public String getLimitacoes() { return limitacoes; }
    public void setLimitacoes(String limitacoes) { this.limitacoes = limitacoes; }
    public NivelEstresse getNivelEstresse() { return nivelEstresse; }
    public void setNivelEstresse(NivelEstresse nivelEstresse) { this.nivelEstresse = nivelEstresse; }
    public boolean isBuscaApoioPsicologico() { return buscaApoioPsicologico; }
    public void setBuscaApoioPsicologico(boolean buscaApoioPsicologico) { this.buscaApoioPsicologico = buscaApoioPsicologico; }
    public RecursoAcessibilidade getRecursoAcessibilidade() { return recursoAcessibilidade; }
    public void setRecursoAcessibilidade(RecursoAcessibilidade recursoAcessibilidade) { this.recursoAcessibilidade = recursoAcessibilidade; }
    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }
    public boolean isConsentimentoDados() { return consentimentoDados; }
    public void setConsentimentoDados(boolean consentimentoDados) { this.consentimentoDados = consentimentoDados; }
    public LocalDateTime getDataAtualizacao() { return dataAtualizacao; }
    public void setDataAtualizacao(LocalDateTime dataAtualizacao) { this.dataAtualizacao = dataAtualizacao; }
}
