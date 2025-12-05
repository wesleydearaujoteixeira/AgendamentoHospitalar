package com.example.demo.dtos;

import java.time.LocalTime;

public record DisponibilidadeDTO(
        String diaSemana,
        LocalTime horaInicio,
        LocalTime horaFim
) {}