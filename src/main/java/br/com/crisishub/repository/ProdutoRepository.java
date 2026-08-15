package br.com.crisishub.repository;

import br.com.crisishub.model.Bu;
import br.com.crisishub.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    Optional<Produto> findByCodigo(String codigo);

    List<Produto> findByBuAndAtivoTrue(Bu bu);

    List<Produto> findByAtivoTrueOrderByNomeAsc();
}
