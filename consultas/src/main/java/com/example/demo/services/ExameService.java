package com.example.demo.services;

import com.example.demo.common.exception.BusinessException;
import com.example.demo.common.exception.ResourceNotFoundException;
import com.example.demo.dtos.AgendamentoExameDTO;
import com.example.demo.dtos.AgendamentoExameResponseDTO;
import com.example.demo.dtos.ExameResumoDTO;
import com.example.demo.entities.AgendamentoExame;
import com.example.demo.entities.Exame;
import com.example.demo.entities.Paciente;
import com.example.demo.repositories.AgendamentoExameRepository;
import com.example.demo.repositories.ExameRepository;
import com.example.demo.repositories.PacienteRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Agendamento de exames — espelha o {@link ConsultaService}, reaproveitando as
 * mesmas {@link RegraAgendamento} (data futura, dia/horário válido, limite diário
 * e horário não ocupado).
 */
@Service
public class ExameService {

    private final ExameRepository exameRepository;
    private final AgendamentoExameRepository agendamentoRepository;
    private final PacienteRepository pacienteRepository;
    private final RegraAgendamento regraAgendamento;
    private final NotificacaoService notificacaoService;

    public ExameService(ExameRepository exameRepository,
                        AgendamentoExameRepository agendamentoRepository,
                        PacienteRepository pacienteRepository,
                        RegraAgendamento regraAgendamento,
                        NotificacaoService notificacaoService) {
        this.exameRepository = exameRepository;
        this.agendamentoRepository = agendamentoRepository;
        this.pacienteRepository = pacienteRepository;
        this.regraAgendamento = regraAgendamento;
        this.notificacaoService = notificacaoService;
    }

    /** Catálogo de exames (resumo) para o front. */
    @Transactional
    public List<ExameResumoDTO> listar() {
        return exameRepository.findAll().stream().map(this::toResumo).toList();
    }

    @Transactional
    public AgendamentoExame agendar(AgendamentoExameDTO dto, Long pacienteId) {

        // 0. Não permite agendar no passado
        regraAgendamento.validarNaoPassado(dto.data(), dto.horario());

        // 1. Paciente (vem do token) e exame do catálogo
        Paciente paciente = pacienteRepository.findById(pacienteId)
                .orElseThrow(() -> ResourceNotFoundException.de("Paciente", pacienteId));
        Exame exame = exameRepository.findById(dto.exameId())
                .orElseThrow(() -> ResourceNotFoundException.de("Exame", dto.exameId()));

        // 2. O exame é realizado nesse dia/horário?
        if (!regraAgendamento.atendeNoDiaHorario(exame.getDiaAtendimento(),
                exame.getHoraInicio(), exame.getHoraFim(), dto.data(), dto.horario())) {
            throw new BusinessException("O exame de " + exame.getNome()
                    + " não é realizado nesse dia/horário. Escolha outro dia.");
        }

        // 3. Ainda há vaga no dia?
        if (regraAgendamento.agendaLotada(
                agendamentoRepository.countByExameIdAndData(exame.getId(), dto.data()))) {
            throw new BusinessException("Agenda de " + exame.getNome()
                    + " lotada em " + dto.data() + " (limite de "
                    + RegraAgendamento.LIMITE_PACIENTES_DIA + " por dia). Escolha outro dia.");
        }

        // 4. O horário está livre?
        if (agendamentoRepository.existsByExameIdAndDataAndHorario(
                exame.getId(), dto.data(), dto.horario())) {
            throw new BusinessException("Esse horário já está ocupado. Escolha outro horário.");
        }

        AgendamentoExame agendamento = new AgendamentoExame();
        agendamento.setPaciente(paciente);
        agendamento.setExame(exame);
        agendamento.setData(dto.data());
        agendamento.setHorario(dto.horario());

        AgendamentoExame salvo = agendamentoRepository.save(agendamento);

        notificacaoService.notificarNovoExame(
                exame.getNome(),
                salvo.getData().toString(),
                salvo.getHorario().toString());

        return salvo;
    }

    /** Lista os agendamentos de exame do paciente logado. */
    public List<AgendamentoExameResponseDTO> listarDoPaciente(Long pacienteId) {
        return agendamentoRepository.findByPacienteIdOrderByDataAscHorarioAsc(pacienteId).stream()
                .map(this::toResponse)
                .toList();
    }

    /** Desmarca (remove) um agendamento de exame do próprio paciente. */
    @Transactional
    public void desmarcar(Long agendamentoId, Long pacienteId) {
        AgendamentoExame ag = agendamentoRepository.findById(agendamentoId)
                .orElseThrow(() -> ResourceNotFoundException.de("Agendamento de exame", agendamentoId));
        if (ag.getPaciente() == null || !ag.getPaciente().getId().equals(pacienteId)) {
            throw new BusinessException("Você só pode desmarcar os seus próprios exames.");
        }
        agendamentoRepository.delete(ag);
    }

    private AgendamentoExameResponseDTO toResponse(AgendamentoExame a) {
        Exame e = a.getExame();
        return new AgendamentoExameResponseDTO(
                a.getId(),
                e != null ? e.getId() : null,
                e != null ? e.getNome() : null,
                e != null && e.getTipo() != null ? e.getTipo().name() : null,
                a.getData() != null ? a.getData().toString() : null,
                a.getHorario() != null ? a.getHorario().toString() : null,
                a.getStatus() != null ? a.getStatus().name() : null
        );
    }

    private ExameResumoDTO toResumo(Exame e) {
        return new ExameResumoDTO(
                e.getId(),
                e.getNome(),
                e.getTipo() != null ? e.getTipo().name() : null,
                e.getDiaAtendimento() != null ? e.getDiaAtendimento().name() : null,
                e.getHoraInicio() != null ? e.getHoraInicio().toString() : null,
                e.getHoraFim() != null ? e.getHoraFim().toString() : null,
                e.getPreparo()
        );
    }
}
