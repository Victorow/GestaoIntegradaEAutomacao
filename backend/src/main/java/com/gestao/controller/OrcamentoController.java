package com.gestao.controller;

import com.gestao.model.Orcamento;
import com.gestao.repository.OrcamentoRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orcamentos")
@CrossOrigin(origins = "*")
public class OrcamentoController {
    
    @Autowired
    private OrcamentoRepository orcamentoRepository;
    
    @GetMapping
    public ResponseEntity<List<Orcamento>> listarTodos() {
        List<Orcamento> orcamentos = orcamentoRepository.findAll();
        return ResponseEntity.ok(orcamentos);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Orcamento> buscarPorId(@PathVariable Long id) {
        return orcamentoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/numero/{numero}")
    public ResponseEntity<Orcamento> buscarPorNumero(@PathVariable String numero) {
        return orcamentoRepository.findByNumeroOrcamento(numero)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/fornecedor/{fornecedorId}")
    public ResponseEntity<List<Orcamento>> buscarPorFornecedor(@PathVariable Long fornecedorId) {
        return ResponseEntity.ok(orcamentoRepository.findByFornecedorId(fornecedorId));
    }
    
    @GetMapping("/requisicao/{requisicaoId}")
    public ResponseEntity<List<Orcamento>> buscarPorRequisicao(@PathVariable Long requisicaoId) {
        return ResponseEntity.ok(orcamentoRepository.findByRequisicaoId(requisicaoId));
    }
    
    @PostMapping
    public ResponseEntity<Orcamento> criar(@Valid @RequestBody Orcamento orcamento) {
        try {
            Orcamento novoOrcamento = orcamentoRepository.save(orcamento);
            return ResponseEntity.status(HttpStatus.CREATED).body(novoOrcamento);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Orcamento> atualizar(@PathVariable Long id, @Valid @RequestBody Orcamento orcamentoAtualizado) {
        return orcamentoRepository.findById(id)
                .map(orcamento -> {
                    orcamento.setRequisicao(orcamentoAtualizado.getRequisicao());
                    orcamento.setFornecedor(orcamentoAtualizado.getFornecedor());
                    orcamento.setValorUnitario(orcamentoAtualizado.getValorUnitario());
                    orcamento.setQuantidade(orcamentoAtualizado.getQuantidade());
                    orcamento.setValorTotal(orcamentoAtualizado.getValorTotal());
                    orcamento.setPrazoEntrega(orcamentoAtualizado.getPrazoEntrega());
                    orcamento.setCondicoesPagamento(orcamentoAtualizado.getCondicoesPagamento());
                    orcamento.setStatus(orcamentoAtualizado.getStatus());
                    orcamento.setDataValidade(orcamentoAtualizado.getDataValidade());
                    orcamento.setObservacoes(orcamentoAtualizado.getObservacoes());
                    return ResponseEntity.ok(orcamentoRepository.save(orcamento));
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deletar(@PathVariable Long id) {
        return orcamentoRepository.findById(id)
                .map(orcamento -> {
                    orcamentoRepository.delete(orcamento);
                    Map<String, String> response = new HashMap<>();
                    response.put("message", "Orçamento deletado com sucesso");
                    return ResponseEntity.ok(response);
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/estatisticas")
    public ResponseEntity<Map<String, Object>> estatisticas() {
        Map<String, Object> stats = new HashMap<>();
        List<Orcamento> orcamentos = orcamentoRepository.findAll();
        stats.put("total", orcamentos.size());
        stats.put("pendentes", orcamentoRepository.findByStatus("PENDENTE").size());
        stats.put("aprovados", orcamentoRepository.findByStatus("APROVADO").size());
        
        Double valorTotal = orcamentos.stream()
                .filter(o -> o.getValorTotal() != null)
                .mapToDouble(Orcamento::getValorTotal)
                .sum();
        stats.put("valor_total", valorTotal);
        
        return ResponseEntity.ok(stats);
    }
}



