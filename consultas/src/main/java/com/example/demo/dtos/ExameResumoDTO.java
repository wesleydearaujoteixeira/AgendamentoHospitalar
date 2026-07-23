package com.example.demo.dtos;

/**
 * Resumo de um exame do catálogo para o front (dia/horário fixo + preparo).
 */
public record ExameResumoDTO(
        Long id,
        String nome,
        String tipo,
        String diaAtendimento,
        String horaInicio,
        String horaFim,
        String preparo
) {}
