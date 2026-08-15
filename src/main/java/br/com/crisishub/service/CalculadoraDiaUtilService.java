package br.com.crisishub.service;

import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
public class CalculadoraDiaUtilService {

    public LocalDate calcularProximoDiaUtil(
        LocalDate dataBase
    ) {

        if (dataBase == null) {
            throw new IllegalArgumentException(
                "A data base é obrigatória."
            );
        }

        LocalDate proximoDia =
            dataBase.plusDays(1);

        while (
            proximoDia.getDayOfWeek() == DayOfWeek.SATURDAY
            ||
            proximoDia.getDayOfWeek() == DayOfWeek.SUNDAY
        ) {
            proximoDia =
                proximoDia.plusDays(1);
        }

        return proximoDia;
    }

    public LocalDateTime calcularDisponibilidadeDados(
        LocalDateTime dataNormalizacao
    ) {

        if (dataNormalizacao == null) {
            throw new IllegalArgumentException(
                "A data de normalização é obrigatória."
            );
        }

        LocalDate proximoDiaUtil =
            calcularProximoDiaUtil(
                dataNormalizacao.toLocalDate()
            );

        return LocalDateTime.of(
            proximoDiaUtil,
            LocalTime.MIN
        );
    }
}