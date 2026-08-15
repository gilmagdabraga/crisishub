package br.com.crisishub.repository;

import br.com.crisishub.model.Postmortem;
import br.com.crisishub.model.enums.StatusPostmortem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PostmortemRepository
        extends JpaRepository<Postmortem, Long> {

    // Busca o Postmortem de um incidente específico
    Optional<Postmortem> findByIncidenteId(Long incidenteId);

    // Busca Postmortems por status
    List<Postmortem> findByStatus(StatusPostmortem status);

    // Busca Postmortems cuja data de disponibilidade
    // dos dados esteja dentro de determinado período
    List<Postmortem> findByDataDisponibilidadeDadosBetween(
        LocalDateTime inicio,
        LocalDateTime fim
    );

    // Busca Postmortems que já podem ter os dados processados
    List<Postmortem>
        findByStatusAndDataDisponibilidadeDadosLessThanEqual(
            StatusPostmortem status,
            LocalDateTime dataHora
        );
}