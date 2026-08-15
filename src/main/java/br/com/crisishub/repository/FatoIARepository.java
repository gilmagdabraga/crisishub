package br.com.crisishub.repository;

import br.com.crisishub.model.FatoIA;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FatoIARepository
        extends JpaRepository<FatoIA, Long> {

    List<FatoIA> findByAtivoTrue();

    List<FatoIA> findByTemaContainingIgnoreCaseAndAtivoTrue(
        String tema
    );

    List<FatoIA> findByAtivoTrueOrderByTemaAsc();
}