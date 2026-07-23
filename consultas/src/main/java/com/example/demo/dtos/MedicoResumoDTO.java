package com.example.demo.dtos;

/**
 * Resumo de um médico para o front escolher com quem se consultar.
 */
public record MedicoResumoDTO(
        Long id,
        String nome,
        String sexo,
        String especialidade,
        String diaAtendimento,
        String horaInicio,
        String horaFim
) {}
