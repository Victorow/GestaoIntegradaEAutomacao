package com.gestao.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "orcamentos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Orcamento {
    
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    
    @Column(unique = true)
    private String numeroOrcamento;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "requisicao_id")
    private RequisicaoCompra requisicao;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fornecedor_id")
    private Fornecedor fornecedor;
    
    @Positive(message = "Valor unitário deve ser positivo")
    private Double valorUnitario;
    
    private Integer quantidade;
    
    private Double valorTotal;
    
    private Integer prazoEntrega; // em dias
    
    private String condicoesPagamento;
    
    private String status; // PENDENTE, APROVADO, REJEITADO, VENCIDO
    
    private LocalDateTime dataOrcamento;
    
    private LocalDateTime dataValidade;
    
    @Column(length = 2000)
    private String observacoes;
    
    @Column(name = "data_cadastro")
    private LocalDateTime dataCadastro;
    
    @Column(name = "ultima_atualizacao")
    private LocalDateTime ultimaAtualizacao;
    
    @PrePersist
    protected void onCreate() {
        dataCadastro = LocalDateTime.now();
        ultimaAtualizacao = LocalDateTime.now();
        dataOrcamento = LocalDateTime.now();
        if (status == null) {
            status = "PENDENTE";
        }
        if (numeroOrcamento == null) {
            numeroOrcamento = "ORC" + System.currentTimeMillis();
        }
        if (valorTotal == null && valorUnitario != null && quantidade != null) {
            valorTotal = valorUnitario * quantidade;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        ultimaAtualizacao = LocalDateTime.now();
        if (valorTotal == null && valorUnitario != null && quantidade != null) {
            valorTotal = valorUnitario * quantidade;
        }
    }
}



