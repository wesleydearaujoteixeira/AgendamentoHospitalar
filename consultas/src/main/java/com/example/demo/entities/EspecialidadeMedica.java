package com.example.demo.entities;


import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "especialidadeMedica")
public class EspecialidadeMedica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String especialidade;


}
