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

import java.time.LocalDateTime;

@Entity
@Table(name = "historico_validacao_planos")
public class HistoricoValidacaoPlano {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "plano_id", nullable = false)
    private PlanoIa plano;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusPlano acao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AreaProfissional areaProfissional;

    @Column(nullable = false, length = 120)
    private String profissionalNome;

    @Column(nullable = false, length = 120)
    private String profissionalEmail;

    @Column(nullable = false, length = 30)
    private String profissionalRegistro;

    @Lob
    private String observacao;

    @Column(nullable = false)
    private LocalDateTime dataHora;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public PlanoIa getPlano() { return plano; }
    public void setPlano(PlanoIa plano) { this.plano = plano; }
    public StatusPlano getAcao() { return acao; }
    public void setAcao(StatusPlano acao) { this.acao = acao; }
    public AreaProfissional getAreaProfissional() { return areaProfissional; }
    public void setAreaProfissional(AreaProfissional areaProfissional) { this.areaProfissional = areaProfissional; }
    public String getProfissionalNome() { return profissionalNome; }
    public void setProfissionalNome(String profissionalNome) { this.profissionalNome = profissionalNome; }
    public String getProfissionalEmail() { return profissionalEmail; }
    public void setProfissionalEmail(String profissionalEmail) { this.profissionalEmail = profissionalEmail; }
    public String getProfissionalRegistro() { return profissionalRegistro; }
    public void setProfissionalRegistro(String profissionalRegistro) { this.profissionalRegistro = profissionalRegistro; }
    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }
}
