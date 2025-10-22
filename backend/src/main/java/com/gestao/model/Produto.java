package com.gestao.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "produtos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Produto {
    
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    
    @NotBlank(message = "Nome do produto é obrigatório")
    @Column(nullable = false)
    private String nome;
    
    @Column(length = 2000)
    private String descricao;
    
    private String codigo; // Código interno do produto
    
    private String categoria;
    
    @Positive(message = "Preço deve ser positivo", groups = {})
    private Double precoReferencia;
    
    private String unidadeMedida; // UN, KG, MT, LT, etc
    
    private Integer quantidadeEstoque;
    
    private Integer estoqueMinimo;
    
    private String status; // ATIVO, INATIVO
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "fornecedor_preferencial_id")
    private Fornecedor fornecedorPreferencial;
    
    @Column(name = "data_cadastro")
    private LocalDateTime dataCadastro;
    
    @Column(name = "ultima_atualizacao")
    private LocalDateTime ultimaAtualizacao;
    
    @PrePersist
    protected void onCreate() {
        dataCadastro = LocalDateTime.now();
        ultimaAtualizacao = LocalDateTime.now();
        if (status == null) {
            status = "ATIVO";
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        ultimaAtualizacao = LocalDateTime.now();
    }
}



