package com.gestao.repository;

import com.gestao.model.RequisicaoCompra;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RequisicaoCompraRepository extends JpaRepository<RequisicaoCompra, Long> {
    Optional<RequisicaoCompra> findByNumeroRequisicao(String numeroRequisicao);
    List<RequisicaoCompra> findByStatus(String status);
    List<RequisicaoCompra> findBySolicitante(String solicitante);
    List<RequisicaoCompra> findByDepartamento(String departamento);
    List<RequisicaoCompra> findByPrioridade(String prioridade);
}



