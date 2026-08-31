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
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Entity
@Table(name = "planos_ia")
public class PlanoIa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "questionario_id", nullable = false)
    private QuestionarioAluno questionario;

    @ManyToOne(optional = false)
    @JoinColumn(name = "aluno_id", nullable = false)
    private Aluno aluno;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AreaProfissional areaProfissional;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusPlano status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PrioridadePlano prioridade;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Lob
    @Column(nullable = false)
    private String conteudoProposto;

    @Size(max = 12000, message = "O conteúdo revisado deve ter no máximo 12000 caracteres.")
    @Lob
    private String conteudoRevisado;

    @Size(max = 2000, message = "A observação deve ter no máximo 2000 caracteres.")
    @Lob
    private String observacaoProfissional;

    @Column(length = 1000)
    private String motivoPrioridade;

    @Column(nullable = false)
    private Integer versao;

    @Column(nullable = false)
    private LocalDateTime dataGeracao;

    private LocalDateTime dataValidacao;

    @Column(length = 120)
    private String profissionalNome;

    @Column(length = 120)
    private String profissionalEmail;

    @Column(length = 30)
    private String profissionalRegistro;

    @Transient
    public String getConteudoFinal() {
        if (status == StatusPlano.APROVADO && conteudoRevisado != null && !conteudoRevisado.isBlank()) {
            return conteudoRevisado;
        }
        return null;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public QuestionarioAluno getQuestionario() { return questionario; }
    public void setQuestionario(QuestionarioAluno questionario) { this.questionario = questionario; }
    public Aluno getAluno() { return aluno; }
    public void setAluno(Aluno aluno) { this.aluno = aluno; }
    public AreaProfissional getAreaProfissional() { return areaProfissional; }
    public void setAreaProfissional(AreaProfissional areaProfissional) { this.areaProfissional = areaProfissional; }
    public StatusPlano getStatus() { return status; }
    public void setStatus(StatusPlano status) { this.status = status; }
    public PrioridadePlano getPrioridade() { return prioridade; }
    public void setPrioridade(PrioridadePlano prioridade) { this.prioridade = prioridade; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getConteudoProposto() { return conteudoProposto; }
    public void setConteudoProposto(String conteudoProposto) { this.conteudoProposto = conteudoProposto; }
    public String getConteudoRevisado() { return conteudoRevisado; }
    public void setConteudoRevisado(String conteudoRevisado) { this.conteudoRevisado = conteudoRevisado; }
    public String getObservacaoProfissional() { return observacaoProfissional; }
    public void setObservacaoProfissional(String observacaoProfissional) { this.observacaoProfissional = observacaoProfissional; }
    public String getMotivoPrioridade() { return motivoPrioridade; }
    public void setMotivoPrioridade(String motivoPrioridade) { this.motivoPrioridade = motivoPrioridade; }
    public Integer getVersao() { return versao; }
    public void setVersao(Integer versao) { this.versao = versao; }
    public LocalDateTime getDataGeracao() { return dataGeracao; }
    public void setDataGeracao(LocalDateTime dataGeracao) { this.dataGeracao = dataGeracao; }
    public LocalDateTime getDataValidacao() { return dataValidacao; }
    public void setDataValidacao(LocalDateTime dataValidacao) { this.dataValidacao = dataValidacao; }
    public String getProfissionalNome() { return profissionalNome; }
    public void setProfissionalNome(String profissionalNome) { this.profissionalNome = profissionalNome; }
    public String getProfissionalEmail() { return profissionalEmail; }
    public void setProfissionalEmail(String profissionalEmail) { this.profissionalEmail = profissionalEmail; }
    public String getProfissionalRegistro() { return profissionalRegistro; }
    public void setProfissionalRegistro(String profissionalRegistro) { this.profissionalRegistro = profissionalRegistro; }
}
