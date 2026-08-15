package br.com.crisishub.repository;

import br.com.crisishub.model.CanalAtendimento;
import br.com.crisishub.model.enums.TipoCanalAtendimento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CanalAtendimentoRepository
        extends JpaRepository<CanalAtendimento, Long> {

    // Busca um canal pelo tipo
    Optional<CanalAtendimento> findByTipoCanal(
        TipoCanalAtendimento tipoCanal
    );

    // Lista somente os canais ativos
    List<CanalAtendimento> findByAtivoTrue();
}