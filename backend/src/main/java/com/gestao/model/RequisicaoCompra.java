package com.gestao.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "requisicoes_compra")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RequisicaoCompra {
    
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    
    @Column(unique = true)
    private String numeroRequisicao;
    
    @NotBlank(message = "Solicitante é obrigatório")
    private String solicitante;
    
    private String departamento;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "produto_id")
    private Produto produto;
    
    @Positive(message = "Quantidade deve ser positiva", groups = {})
    private Integer quantidade;
    
    @Column(length = 2000)
    private String justificativa;
    
    private String prioridade; // BAIXA, MEDIA, ALTA, URGENTE
    
    private String status; // PENDENTE, APROVADA, REJEITADA, EM_COTACAO, FINALIZADA
    
    private LocalDateTime dataRequisicao;
    
    private LocalDateTime dataNecessidade;
    
    private String aprovador;
    
    private LocalDateTime dataAprovacao;
    
    @Column(length = 1000)
    private String observacoes;
    
    @Column(name = "data_cadastro")
    private LocalDateTime dataCadastro;
    
    @Column(name = "ultima_atualizacao")
    private LocalDateTime ultimaAtualizacao;
    
    @PrePersist
    protected void onCreate() {
        dataCadastro = LocalDateTime.now();
        ultimaAtualizacao = LocalDateTime.now();
        dataRequisicao = LocalDateTime.now();
        if (status == null) {
            status = "PENDENTE";
        }
        if (numeroRequisicao == null) {
            numeroRequisicao = "REQ" + System.currentTimeMillis();
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        ultimaAtualizacao = LocalDateTime.now();
    }
}



