package com.example.demo.entities;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalTime;

/**
 * Catálogo de exames. Espelha a lógica do médico: cada exame é realizado num
 * dia fixo da semana, dentro de uma janela de horário, com limite diário de vagas
 * (o mesmo {@code RegraAgendamento.LIMITE_PACIENTES_DIA}).
 */
@Entity
@Data
public class Exame {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;

    @Enumerated(EnumType.STRING)
    private TipoExame tipo;

    @Enumerated(EnumType.STRING)
    private DiaDaSemana diaAtendimento;

    private LocalTime horaInicio;

    private LocalTime horaFim;

    /** Instruções de preparo (jejum etc.), exibidas ao paciente. */
    @Column(length = 500)
    private String preparo;
}
