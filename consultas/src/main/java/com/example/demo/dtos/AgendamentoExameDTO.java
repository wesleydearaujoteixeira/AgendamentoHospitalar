package com.example.demo.dtos;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Pedido de agendamento de exame. O paciente vem sempre do token JWT
 * (não deste DTO), igual ao fluxo de consultas.
 */
public record AgendamentoExameDTO(
        Long exameId,
        LocalDate data,
        LocalTime horario
) {}
