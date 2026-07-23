package com.example.demo.entities;

/**
 * Ciclo de vida de um agendamento (consulta ou exame).
 */
public enum StatusAgendamento {
    AGENDADA,
    CONFIRMADA,
    CANCELADA,
    REALIZADA,
    NAO_COMPARECEU
}
