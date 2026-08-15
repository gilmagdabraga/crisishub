package br.com.crisishub.config;

import br.com.crisishub.model.Bu;
import br.com.crisishub.model.CanalAtendimento;
import br.com.crisishub.model.FatoIA;
import br.com.crisishub.model.Produto;
import br.com.crisishub.model.enums.BuTipo;
import br.com.crisishub.model.enums.TipoCanalAtendimento;
import br.com.crisishub.repository.BuRepository;
import br.com.crisishub.repository.CanalAtendimentoRepository;
import br.com.crisishub.repository.FatoIARepository;
import br.com.crisishub.repository.ProdutoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
public class CargaInicialConfig {

    @Bean
    CommandLineRunner carregarDadosIniciais(
        BuRepository buRepository,
        ProdutoRepository produtoRepository,
        CanalAtendimentoRepository canalAtendimentoRepository,
        FatoIARepository fatoIARepository
    ) {

        return args -> {

            if (buRepository.count() == 0) {

                Bu wallet = new Bu(
                    BuTipo.WALLET,
                    "Business Unit Wallet"
                );

                Bu banking = new Bu(
                    BuTipo.BANKING,
                    "Business Unit Banking"
                );

                buRepository.save(wallet);
                buRepository.save(banking);

                Produto pix = new Produto(
                    "PIX",
                    "PIX",
                    banking
                );

                pix.adicionarTag("pix");
                pix.adicionarTag("transferencia_pix");

                Produto boleto = new Produto(
                    "Boleto",
                    "BOLETO",
                    banking
                );

                boleto.adicionarTag("boleto");
                boleto.adicionarTag("pagamento_boleto");

                Produto extrato = new Produto(
                    "Extrato",
                    "EXTRATO",
                    banking
                );

                extrato.adicionarTag("extrato");
                extrato.adicionarTag("consulta_extrato");

                Produto portabilidadeSalario =
                    new Produto(
                        "Portabilidade de Salário",
                        "PORTABILIDADE_SALARIO",
                        banking
                    );

                portabilidadeSalario.adicionarTag(
                    "portabilidade_salario"
                );

                produtoRepository.save(pix);
                produtoRepository.save(boleto);
                produtoRepository.save(extrato);
                produtoRepository.save(
                    portabilidadeSalario
                );
            }

            if (
                canalAtendimentoRepository.count() == 0
            ) {

                canalAtendimentoRepository.save(
                    new CanalAtendimento(
                        TipoCanalAtendimento.AUTOMATIZADO,
                        new BigDecimal("0.50")
                    )
                );

                canalAtendimentoRepository.save(
                    new CanalAtendimento(
                        TipoCanalAtendimento.BPO,
                        new BigDecimal("10.00")
                    )
                );

                canalAtendimentoRepository.save(
                    new CanalAtendimento(
                        TipoCanalAtendimento.BACKOFFICE_INTERNO,
                        new BigDecimal("38.00")
                    )
                );
            }

            if (fatoIARepository.count() == 0) {

                fatoIARepository.save(
                    new FatoIA(
                        "PIX indisponível",
                        "Identificamos uma instabilidade temporária no serviço PIX. Oriente o cliente a aguardar a normalização."
                    )
                );

                fatoIARepository.save(
                    new FatoIA(
                        "Boleto indisponível",
                        "Identificamos uma instabilidade temporária no processamento de boletos."
                    )
                );
            }
        };
    }
}