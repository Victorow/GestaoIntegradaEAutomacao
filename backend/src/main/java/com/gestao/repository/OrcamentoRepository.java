package com.gestao.repository;

import com.gestao.model.Orcamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrcamentoRepository extends JpaRepository<Orcamento, Long> {
    Optional<Orcamento> findByNumeroOrcamento(String numeroOrcamento);
    List<Orcamento> findByStatus(String status);
    List<Orcamento> findByFornecedorId(Long fornecedorId);
    List<Orcamento> findByRequisicaoId(Long requisicaoId);
}



