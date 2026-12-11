package com.financas.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

@Entity
@Table(name = "despesas")
public class Despesa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "A descrição é obrigatória")
    @Column(nullable = false)
    private String descricao;

    @NotNull(message = "A categoria é obrigatória")
    @ManyToOne(optional = false)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    @NotNull(message = "O valor total é obrigatório")
    @Positive(message = "O valor total deve ser maior que zero")
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valorTotal;

    @NotBlank
    @Pattern(regexp = "^(0[1-9]|1[0-2])/\\d{4}$", message = "Use o formato MM/AAAA")
    @Column(nullable = false, length = 7)
    private String mesReferencia;

    @NotNull(message = "O pagador é obrigatório")
    @ManyToOne(optional = false)
    @JoinColumn(name = "pagador_id")
    private Pessoa pagador;

    @ManyToOne
    @JoinColumn(name = "participante_id")
    private Pessoa participante;

    @NotNull
    @DecimalMin("0.00") @DecimalMax("100.00")
    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal percentualPagador = new BigDecimal("100.00");

    @NotNull
    @DecimalMin("0.00") @DecimalMax("100.00")
    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal percentualParticipante = BigDecimal.ZERO;

    @Column(precision = 12, scale = 2)
    private BigDecimal valorPagador;

    @Column(precision = 12, scale = 2)
    private BigDecimal valorParticipante;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusDespesa status = StatusDespesa.PENDENTE;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    public Despesa() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(BigDecimal valorTotal) {
        this.valorTotal = valorTotal;
    }

    public String getMesReferencia() {
        return mesReferencia;
    }

    public void setMesReferencia(String mesReferencia) {
        this.mesReferencia = mesReferencia;
    }

    public Pessoa getPagador() {
        return pagador;
    }

    public void setPagador(Pessoa pagador) {
        this.pagador = pagador;
    }

    public Pessoa getParticipante() {
        return participante;
    }

    public void setParticipante(Pessoa participante) {
        this.participante = participante;
    }

    public BigDecimal getPercentualPagador() {
        return percentualPagador;
    }

    public void setPercentualPagador(BigDecimal percentualPagador) {
        this.percentualPagador = percentualPagador;
    }

    public BigDecimal getPercentualParticipante() {
        return percentualParticipante;
    }

    public void setPercentualParticipante(BigDecimal percentualParticipante) {
        this.percentualParticipante = percentualParticipante;
    }

    public BigDecimal getValorPagador() {
        return valorPagador;
    }

    public void setValorPagador(BigDecimal valorPagador) {
        this.valorPagador = valorPagador;
    }

    public BigDecimal getValorParticipante() {
        return valorParticipante;
    }

    public void setValorParticipante(BigDecimal valorParticipante) {
        this.valorParticipante = valorParticipante;
    }

    public StatusDespesa getStatus() {
        return status;
    }

    public void setStatus(StatusDespesa status) {
        this.status = status;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
}
