package com.example.demo.dtos;


public record ConsultaResponseDTO(
        Long id,
        String data,
        String horario,
        String status,
        Long medicoId,
        String medicoNome,
        String especialidade
) {}
