package br.com.crisishub.service;

import br.com.crisishub.dto.IncidenteResponse;
import br.com.crisishub.model.Produto;
import br.com.crisishub.model.enums.Severidade;
import br.com.crisishub.model.enums.StatusIncidente;
import br.com.crisishub.repository.FatoIARepository;
import br.com.crisishub.repository.IncidenteRepository;
import br.com.crisishub.repository.ProdutoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IncidenteServiceTest {

    @Mock
    private IncidenteRepository incidenteRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private FatoIARepository fatoIARepository;

    @Mock
    private OperadorHashService operadorHashService;

    @InjectMocks
    private IncidenteService incidenteService;

    @Test
    void deveColocarIncidenteP1EmContingencia() {

        Produto produto = org.mockito.Mockito.mock(
            Produto.class
        );

        when(produto.isAtivo())
            .thenReturn(true);

        when(produto.getId())
            .thenReturn(1L);

        when(
            produtoRepository.findAllById(
                Set.of(1L)
            )
        ).thenReturn(
            List.of(produto)
        );

        when(
            operadorHashService.gerarHash(
                "analista.teste"
            )
        ).thenReturn(
            "hash-ficticio"
        );

        when(
            incidenteRepository.save(any())
        ).thenAnswer(
            invocation -> invocation.getArgument(0)
        );

        IncidenteResponse response =
            incidenteService.abrirIncidente(
                "Instabilidade no PIX",
                "Incidente fictício de teste",
                Severidade.P1,
                LocalDateTime.of(
                    2026,
                    8,
                    15,
                    14,
                    30
                ),
                "analista.teste",
                Set.of(1L),
                Set.of()
            );

        assertEquals(
            StatusIncidente.EM_CONTINGENCIA,
            response.status()
        );
    }

    @Test
    void deveManterIncidenteP3Aberto() {

        Produto produto = org.mockito.Mockito.mock(
            Produto.class
        );

        when(produto.isAtivo())
            .thenReturn(true);

        when(produto.getId())
            .thenReturn(1L);

        when(
            produtoRepository.findAllById(
                Set.of(1L)
            )
        ).thenReturn(
            List.of(produto)
        );

        when(
            operadorHashService.gerarHash(
                "analista.teste"
            )
        ).thenReturn(
            "hash-ficticio"
        );

        when(
            incidenteRepository.save(any())
        ).thenAnswer(
            invocation -> invocation.getArgument(0)
        );

        IncidenteResponse response =
            incidenteService.abrirIncidente(
                "Lentidão no PIX",
                "Incidente fictício de teste",
                Severidade.P3,
                LocalDateTime.of(
                    2026,
                    8,
                    15,
                    14,
                    30
                ),
                "analista.teste",
                Set.of(1L),
                Set.of()
            );

        assertEquals(
            StatusIncidente.ABERTO,
            response.status()
        );
    }
}
