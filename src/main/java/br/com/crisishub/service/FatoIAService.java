package br.com.crisishub.service;

import br.com.crisishub.model.FatoIA;
import br.com.crisishub.repository.FatoIARepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FatoIAService {

    private final FatoIARepository fatoIARepository;

    public FatoIAService(FatoIARepository fatoIARepository) {
        this.fatoIARepository = fatoIARepository;
    }

    @Transactional
    public FatoIA cadastrar(
        String tema,
        String conteudo
    ) {

        FatoIA fatoIA = new FatoIA(
            tema,
            conteudo
        );

        return fatoIARepository.save(fatoIA);
    }

    @Transactional(readOnly = true)
    public List<FatoIA> buscarPorTema(String tema) {

        if (tema == null || tema.isBlank()) {
            return fatoIARepository
                .findByAtivoTrueOrderByTemaAsc();
        }

        return fatoIARepository
            .findByTemaContainingIgnoreCaseAndAtivoTrue(
                tema.trim()
            );
    }

    @Transactional(readOnly = true)
    public FatoIA buscarPorId(Long id) {

        return fatoIARepository
            .findById(id)
            .orElseThrow(
                () -> new IllegalArgumentException(
                    "Fato de IA não encontrado."
                )
            );
    }

    @Transactional(readOnly = true)
    public List<FatoIA> listarAtivos() {

        return fatoIARepository
            .findByAtivoTrueOrderByTemaAsc();
    }

    @Transactional
    public FatoIA atualizarConteudo(
        Long id,
        String novoConteudo
    ) {

        FatoIA fatoIA = buscarPorId(id);

        fatoIA.atualizarConteudo(novoConteudo);

        return fatoIARepository.save(fatoIA);
    }

    @Transactional
    public FatoIA inativar(Long id) {

        FatoIA fatoIA = buscarPorId(id);

        fatoIA.inativar();

        return fatoIARepository.save(fatoIA);
    }

    @Transactional
    public FatoIA reativar(Long id) {

        FatoIA fatoIA = buscarPorId(id);

        fatoIA.ativar();

        return fatoIARepository.save(fatoIA);
    }
}