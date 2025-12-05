package com.example.demo.dtos;



import lombok.Data;

import java.util.List;


public record MedicoDTO(
        String nome,
        String especialidade,
        Long especialidadeId,
        List<DisponibilidadeDTO> disponibilidades
) {

}
