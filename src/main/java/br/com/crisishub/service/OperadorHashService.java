package br.com.crisishub.service;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Service
public class OperadorHashService {

    public String gerarHash(String identificadorOperador) {

        if (identificadorOperador == null ||
            identificadorOperador.isBlank()) {

            throw new IllegalArgumentException(
                "O identificador do operador é obrigatório."
            );
        }

        try {
            MessageDigest digest =
                MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                identificadorOperador
                    .trim()
                    .getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {

            throw new IllegalStateException(
                "Não foi possível gerar o hash do operador.",
                e
            );
        }
    }
}