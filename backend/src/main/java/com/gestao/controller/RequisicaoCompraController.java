package com.gestao.controller;

import com.gestao.model.RequisicaoCompra;
import com.gestao.repository.RequisicaoCompraRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/requisicoes")
@CrossOrigin(origins = "*")
public class RequisicaoCompraController {
    
    @Autowired
    private RequisicaoCompraRepository requisicaoRepository;
    
    @GetMapping
    public ResponseEntity<List<RequisicaoCompra>> listarTodas() {
        List<RequisicaoCompra> requisicoes = requisicaoRepository.findAll();
        return ResponseEntity.ok(requisicoes);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<RequisicaoCompra> buscarPorId(@PathVariable Long id) {
        return requisicaoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/numero/{numero}")
    public ResponseEntity<RequisicaoCompra> buscarPorNumero(@PathVariable String numero) {
        return requisicaoRepository.findByNumeroRequisicao(numero)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/status/{status}")
    public ResponseEntity<List<RequisicaoCompra>> buscarPorStatus(@PathVariable String status) {
        return ResponseEntity.ok(requisicaoRepository.findByStatus(status));
    }
    
    @GetMapping("/solicitante/{solicitante}")
    public ResponseEntity<List<RequisicaoCompra>> buscarPorSolicitante(@PathVariable String solicitante) {
        return ResponseEntity.ok(requisicaoRepository.findBySolicitante(solicitante));
    }
    
    @PostMapping
    public ResponseEntity<RequisicaoCompra> criar(@Valid @RequestBody RequisicaoCompra requisicao) {
        try {
            RequisicaoCompra novaRequisicao = requisicaoRepository.save(requisicao);
            return ResponseEntity.status(HttpStatus.CREATED).body(novaRequisicao);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<RequisicaoCompra> atualizar(@PathVariable Long id, @Valid @RequestBody RequisicaoCompra requisicaoAtualizada) {
        return requisicaoRepository.findById(id)
                .map(requisicao -> {
                    requisicao.setSolicitante(requisicaoAtualizada.getSolicitante());
                    requisicao.setDepartamento(requisicaoAtualizada.getDepartamento());
                    requisicao.setProduto(requisicaoAtualizada.getProduto());
                    requisicao.setQuantidade(requisicaoAtualizada.getQuantidade());
                    requisicao.setJustificativa(requisicaoAtualizada.getJustificativa());
                    requisicao.setPrioridade(requisicaoAtualizada.getPrioridade());
                    requisicao.setStatus(requisicaoAtualizada.getStatus());
                    requisicao.setDataNecessidade(requisicaoAtualizada.getDataNecessidade());
                    requisicao.setObservacoes(requisicaoAtualizada.getObservacoes());
                    return ResponseEntity.ok(requisicaoRepository.save(requisicao));
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PutMapping("/{id}/aprovar")
    public ResponseEntity<RequisicaoCompra> aprovar(@PathVariable Long id, @RequestParam String aprovador) {
        return requisicaoRepository.findById(id)
                .map(requisicao -> {
                    requisicao.setStatus("APROVADA");
                    requisicao.setAprovador(aprovador);
                    requisicao.setDataAprovacao(LocalDateTime.now());
                    return ResponseEntity.ok(requisicaoRepository.save(requisicao));
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PutMapping("/{id}/rejeitar")
    public ResponseEntity<RequisicaoCompra> rejeitar(@PathVariable Long id, @RequestParam String aprovador) {
        return requisicaoRepository.findById(id)
                .map(requisicao -> {
                    requisicao.setStatus("REJEITADA");
                    requisicao.setAprovador(aprovador);
                    requisicao.setDataAprovacao(LocalDateTime.now());
                    return ResponseEntity.ok(requisicaoRepository.save(requisicao));
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deletar(@PathVariable Long id) {
        return requisicaoRepository.findById(id)
                .map(requisicao -> {
                    requisicaoRepository.delete(requisicao);
                    Map<String, String> response = new HashMap<>();
                    response.put("message", "Requisição deletada com sucesso");
                    return ResponseEntity.ok(response);
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/estatisticas")
    public ResponseEntity<Map<String, Object>> estatisticas() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", requisicaoRepository.count());
        stats.put("pendentes", requisicaoRepository.findByStatus("PENDENTE").size());
        stats.put("aprovadas", requisicaoRepository.findByStatus("APROVADA").size());
        stats.put("rejeitadas", requisicaoRepository.findByStatus("REJEITADA").size());
        return ResponseEntity.ok(stats);
    }
}



