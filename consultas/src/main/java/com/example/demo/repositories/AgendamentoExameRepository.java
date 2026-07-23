package com.example.demo.repositories;

import com.example.demo.entities.AgendamentoExame;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface AgendamentoExameRepository extends JpaRepository<AgendamentoExame, Long> {

    boolean existsByExameIdAndDataAndHorario(Long exameId, LocalDate data, LocalTime horario);

    /** Quantos exames já marcados nesse dia (limite diário de vagas). */
    int countByExameIdAndData(Long exameId, LocalDate data);

    /** Agendamentos de exame do paciente, dos mais próximos aos mais distantes. */
    List<AgendamentoExame> findByPacienteIdOrderByDataAscHorarioAsc(Long pacienteId);
}
