package com.gestao.controller;

import com.gestao.model.Produto;
import com.gestao.repository.ProdutoRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/produtos")
@CrossOrigin(origins = "*")
public class ProdutoController {
    
    @Autowired
    private ProdutoRepository produtoRepository;
    
    @GetMapping
    public ResponseEntity<List<Produto>> listarTodos() {
        List<Produto> produtos = produtoRepository.findAll();
        return ResponseEntity.ok(produtos);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Produto> buscarPorId(@PathVariable Long id) {
        return produtoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/codigo/{codigo}")
    public ResponseEntity<Produto> buscarPorCodigo(@PathVariable String codigo) {
        return produtoRepository.findByCodigo(codigo)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/estoque-baixo")
    public ResponseEntity<List<Produto>> produtosEstoqueBaixo() {
        List<Produto> produtos = produtoRepository.findAll().stream()
                .filter(p -> p.getQuantidadeEstoque() != null && 
                            p.getEstoqueMinimo() != null && 
                            p.getQuantidadeEstoque() <= p.getEstoqueMinimo())
                .toList();
        return ResponseEntity.ok(produtos);
    }
    
    @GetMapping("/buscar")
    public ResponseEntity<List<Produto>> buscarPorNome(@RequestParam String nome) {
        return ResponseEntity.ok(produtoRepository.findByNomeContainingIgnoreCase(nome));
    }
    
    @PostMapping
    public ResponseEntity<Produto> criar(@Valid @RequestBody Produto produto) {
        try {
            Produto novoProduto = produtoRepository.save(produto);
            return ResponseEntity.status(HttpStatus.CREATED).body(novoProduto);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Produto> atualizar(@PathVariable Long id, @Valid @RequestBody Produto produtoAtualizado) {
        return produtoRepository.findById(id)
                .map(produto -> {
                    produto.setNome(produtoAtualizado.getNome());
                    produto.setDescricao(produtoAtualizado.getDescricao());
                    produto.setCodigo(produtoAtualizado.getCodigo());
                    produto.setCategoria(produtoAtualizado.getCategoria());
                    produto.setPrecoReferencia(produtoAtualizado.getPrecoReferencia());
                    produto.setUnidadeMedida(produtoAtualizado.getUnidadeMedida());
                    produto.setQuantidadeEstoque(produtoAtualizado.getQuantidadeEstoque());
                    produto.setEstoqueMinimo(produtoAtualizado.getEstoqueMinimo());
                    produto.setStatus(produtoAtualizado.getStatus());
                    produto.setFornecedorPreferencial(produtoAtualizado.getFornecedorPreferencial());
                    return ResponseEntity.ok(produtoRepository.save(produto));
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deletar(@PathVariable Long id) {
        return produtoRepository.findById(id)
                .map(produto -> {
                    produtoRepository.delete(produto);
                    Map<String, String> response = new HashMap<>();
                    response.put("message", "Produto deletado com sucesso");
                    return ResponseEntity.ok(response);
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/estatisticas")
    public ResponseEntity<Map<String, Object>> estatisticas() {
        Map<String, Object> stats = new HashMap<>();
        List<Produto> produtos = produtoRepository.findAll();
        stats.put("total", produtos.size());
        stats.put("ativos", produtoRepository.findByStatus("ATIVO").size());
        stats.put("estoque_baixo", produtos.stream()
                .filter(p -> p.getQuantidadeEstoque() != null && 
                            p.getEstoqueMinimo() != null && 
                            p.getQuantidadeEstoque() <= p.getEstoqueMinimo())
                .count());
        return ResponseEntity.ok(stats);
    }
}



