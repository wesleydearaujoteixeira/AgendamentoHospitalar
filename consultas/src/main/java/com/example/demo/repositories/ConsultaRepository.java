package com.example.demo.repositories;

import com.example.demo.entities.Consulta;
import com.example.demo.entities.Medico;
import com.example.demo.entities.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {
    boolean existsByMedicoAndDataAndHorario(Medico medico, LocalDate data, LocalTime horario);
    boolean existsByPacienteAndDataAndHorario(Paciente paciente, LocalDate data, LocalTime horario);

    boolean existsByMedicoIdAndDataAndHorario(Long aLong, LocalDate data, LocalTime horario);
}
