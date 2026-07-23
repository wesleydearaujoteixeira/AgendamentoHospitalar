package com.example.demo.dtos;

/**
 * Resposta de um exame agendado com sucesso.
 */
public record AgendamentoExameResponseDTO(
        Long id,
        Long exameId,
        String exameNome,
        String tipo,
        String data,
        String horario,
        String status
) {}
