package com.gestao.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "pedidos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Pedido {
    
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    
    @Column(unique = true)
    private String numeroPedido;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "orcamento_id")
    private Orcamento orcamento;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fornecedor_id")
    private Fornecedor fornecedor;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "produto_id")
    private Produto produto;
    
    private Integer quantidade;
    
    @Positive(message = "Valor total deve ser positivo")
    private Double valorTotal;
    
    private String status; // AGUARDANDO, EM_TRANSITO, ENTREGUE, CANCELADO
    
    private LocalDateTime dataPedido;
    
    private LocalDateTime dataEntregaPrevista;
    
    private LocalDateTime dataEntregaReal;
    
    private String formaPagamento;
    
    private String condicoesPagamento;
    
    @Column(length = 2000)
    private String observacoes;
    
    private String responsavelRecebimento;
    
    private LocalDateTime dataRecebimento;
    
    @Column(name = "data_cadastro")
    private LocalDateTime dataCadastro;
    
    @Column(name = "ultima_atualizacao")
    private LocalDateTime ultimaAtualizacao;
    
    @PrePersist
    protected void onCreate() {
        dataCadastro = LocalDateTime.now();
        ultimaAtualizacao = LocalDateTime.now();
        dataPedido = LocalDateTime.now();
        if (status == null) {
            status = "AGUARDANDO";
        }
        if (numeroPedido == null) {
            numeroPedido = "PED" + System.currentTimeMillis();
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        ultimaAtualizacao = LocalDateTime.now();
    }
}



