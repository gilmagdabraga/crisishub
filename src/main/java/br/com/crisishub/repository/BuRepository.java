package br.com.crisishub.repository;

import br.com.crisishub.model.Bu;
import br.com.crisishub.model.enums.BuTipo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BuRepository extends JpaRepository<Bu, Long> {

    Optional<Bu> findByNome(BuTipo nome);
}