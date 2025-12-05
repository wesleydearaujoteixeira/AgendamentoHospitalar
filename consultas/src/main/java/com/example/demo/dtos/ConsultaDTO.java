package com.example.demo.dtos;

import java.time.LocalDate;
import java.time.LocalTime;

public record ConsultaDTO(
        Long pacienteId,
        Long medicoId,
        LocalDate data,
        LocalTime horario,
        String status,
        String medicoNome,
        String especialidade
) {}
