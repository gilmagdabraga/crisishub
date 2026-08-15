package br.com.crisishub.repository;

import br.com.crisishub.model.Incidente;
import br.com.crisishub.model.enums.StatusIncidente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface IncidenteRepository extends JpaRepository<Incidente, Long> {

    // Busca incidentes por status
    List<Incidente> findByStatus(StatusIncidente status);

    // Busca incidentes iniciados dentro de um período
    List<Incidente> findByDataHoraInicioBetween(
        LocalDateTime inicio,
        LocalDateTime fim
    );

    // Busca incidentes que afetaram determinado produto
    List<Incidente> findDistinctByProdutosId(Long produtoId);

    // Busca incidentes de um produto dentro de um período
    List<Incidente> findDistinctByProdutosIdAndDataHoraInicioBetween(
        Long produtoId,
        LocalDateTime inicio,
        LocalDateTime fim
    );

    // Lista os incidentes mais recentes primeiro
    List<Incidente> findAllByOrderByDataHoraInicioDesc();
}