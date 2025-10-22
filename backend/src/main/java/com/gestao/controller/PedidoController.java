package com.gestao.controller;

import com.gestao.model.Pedido;
import com.gestao.repository.PedidoRepository;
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
@RequestMapping("/api/pedidos")
@CrossOrigin(origins = "*")
public class PedidoController {
    
    @Autowired
    private PedidoRepository pedidoRepository;
    
    @GetMapping
    public ResponseEntity<List<Pedido>> listarTodos() {
        List<Pedido> pedidos = pedidoRepository.findAll();
        return ResponseEntity.ok(pedidos);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Pedido> buscarPorId(@PathVariable Long id) {
        return pedidoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/numero/{numero}")
    public ResponseEntity<Pedido> buscarPorNumero(@PathVariable String numero) {
        return pedidoRepository.findByNumeroPedido(numero)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Pedido>> buscarPorStatus(@PathVariable String status) {
        return ResponseEntity.ok(pedidoRepository.findByStatus(status));
    }
    
    @GetMapping("/fornecedor/{fornecedorId}")
    public ResponseEntity<List<Pedido>> buscarPorFornecedor(@PathVariable Long fornecedorId) {
        return ResponseEntity.ok(pedidoRepository.findByFornecedorId(fornecedorId));
    }
    
    @PostMapping
    public ResponseEntity<Pedido> criar(@Valid @RequestBody Pedido pedido) {
        try {
            Pedido novoPedido = pedidoRepository.save(pedido);
            return ResponseEntity.status(HttpStatus.CREATED).body(novoPedido);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Pedido> atualizar(@PathVariable Long id, @Valid @RequestBody Pedido pedidoAtualizado) {
        return pedidoRepository.findById(id)
                .map(pedido -> {
                    pedido.setOrcamento(pedidoAtualizado.getOrcamento());
                    pedido.setFornecedor(pedidoAtualizado.getFornecedor());
                    pedido.setProduto(pedidoAtualizado.getProduto());
                    pedido.setQuantidade(pedidoAtualizado.getQuantidade());
                    pedido.setValorTotal(pedidoAtualizado.getValorTotal());
                    pedido.setStatus(pedidoAtualizado.getStatus());
                    pedido.setDataEntregaPrevista(pedidoAtualizado.getDataEntregaPrevista());
                    pedido.setFormaPagamento(pedidoAtualizado.getFormaPagamento());
                    pedido.setCondicoesPagamento(pedidoAtualizado.getCondicoesPagamento());
                    pedido.setObservacoes(pedidoAtualizado.getObservacoes());
                    return ResponseEntity.ok(pedidoRepository.save(pedido));
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PutMapping("/{id}/receber")
    public ResponseEntity<Pedido> receberPedido(@PathVariable Long id, @RequestParam String responsavel) {
        return pedidoRepository.findById(id)
                .map(pedido -> {
                    pedido.setStatus("ENTREGUE");
                    pedido.setResponsavelRecebimento(responsavel);
                    pedido.setDataRecebimento(LocalDateTime.now());
                    pedido.setDataEntregaReal(LocalDateTime.now());
                    return ResponseEntity.ok(pedidoRepository.save(pedido));
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deletar(@PathVariable Long id) {
        return pedidoRepository.findById(id)
                .map(pedido -> {
                    pedidoRepository.delete(pedido);
                    Map<String, String> response = new HashMap<>();
                    response.put("message", "Pedido deletado com sucesso");
                    return ResponseEntity.ok(response);
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/estatisticas")
    public ResponseEntity<Map<String, Object>> estatisticas() {
        Map<String, Object> stats = new HashMap<>();
        List<Pedido> pedidos = pedidoRepository.findAll();
        stats.put("total", pedidos.size());
        stats.put("aguardando", pedidoRepository.findByStatus("AGUARDANDO").size());
        stats.put("em_transito", pedidoRepository.findByStatus("EM_TRANSITO").size());
        stats.put("entregues", pedidoRepository.findByStatus("ENTREGUE").size());
        
        Double valorTotal = pedidos.stream()
                .filter(p -> p.getValorTotal() != null)
                .mapToDouble(Pedido::getValorTotal)
                .sum();
        stats.put("valor_total", valorTotal);
        
        return ResponseEntity.ok(stats);
    }
}



