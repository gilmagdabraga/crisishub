package br.com.crisishub.repository;

import br.com.crisishub.model.ImpactoCanal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ImpactoCanalRepository
        extends JpaRepository<ImpactoCanal, Long> {

    List<ImpactoCanal> findByPostmortemId(
        Long postmortemId
    );

    Optional<ImpactoCanal> findByPostmortemIdAndCanalId(
        Long postmortemId,
        Long canalId
    );

    boolean existsByPostmortemIdAndCanalId(
        Long postmortemId,
        Long canalId
    );
}