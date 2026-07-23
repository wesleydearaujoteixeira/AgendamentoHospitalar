package com.example.demo.services;

import com.example.demo.common.exception.BusinessException;
import com.example.demo.common.exception.ResourceNotFoundException;
import com.example.demo.dtos.ConsultaDTO;
import com.example.demo.dtos.ConsultaResponseDTO;
import com.example.demo.entities.Consulta;
import com.example.demo.entities.Medico;
import com.example.demo.entities.Paciente;
import com.example.demo.repositories.ConsultaRepository;
import com.example.demo.repositories.EspecialidadeMedicaRepository;
import com.example.demo.repositories.MedicoRepository;
import com.example.demo.repositories.PacienteRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class ConsultaService {

    private final ConsultaRepository consultaRepository;
    private final PacienteRepository pacienteRepository;
    private final MedicoRepository medicoRepository;
    private final EspecialidadeMedicaRepository especialidadeRepository;
    private final RegraAgendamento regraAgendamento;
    private final NotificacaoService notificacaoService;

    public ConsultaService(ConsultaRepository consultaRepository,
                           PacienteRepository pacienteRepository,
                           MedicoRepository medicoRepository,
                           EspecialidadeMedicaRepository especialidadeRepository,
                           RegraAgendamento regraAgendamento,
                           NotificacaoService notificacaoService) {
        this.consultaRepository = consultaRepository;
        this.pacienteRepository = pacienteRepository;
        this.medicoRepository = medicoRepository;
        this.especialidadeRepository = especialidadeRepository;
        this.regraAgendamento = regraAgendamento;
        this.notificacaoService = notificacaoService;
    }

    @Transactional
    public Consulta marcarConsulta(ConsultaDTO dto) {

        // 0. Não permite agendar no passado
        regraAgendamento.validarNaoPassado(dto.data(), dto.horario());

        // 1. Verificar se paciente existe
        Paciente paciente = pacienteRepository.findById(dto.pacienteId())
                .orElseThrow(() -> ResourceNotFoundException.de("Paciente", dto.pacienteId()));

        // 2. Escolher o médico: o que o cliente indicou (medicoId) ou, se não indicou,
        //    o primeiro disponível da especialidade.
        Medico medicoEscolhido = (dto.medicoId() != null)
                ? escolherMedicoIndicado(dto)
                : escolherMedicoDaEspecialidade(dto);

        Consulta consulta = new Consulta();
        consulta.setPaciente(paciente);
        consulta.setMedico(medicoEscolhido);
        consulta.setData(dto.data());
        consulta.setHorario(dto.horario());
        consulta.setStatus("MARCADA");

        Consulta salva = consultaRepository.save(consulta);

        // Notifica em tempo real (WebSocket) quem estiver conectado
        String especialidade = medicoEscolhido.getEspecialidade() != null
                ? medicoEscolhido.getEspecialidade().getEspecialidade()
                : dto.especialidade();
        notificacaoService.notificarNovaConsulta(
                medicoEscolhido.getNome(),
                especialidade,
                salva.getData().toString(),
                salva.getHorario().toString());

        return salva;
    }

    /** O cliente escolheu um médico específico: valida esse médico com mensagens claras. */
    private Medico escolherMedicoIndicado(ConsultaDTO dto) {
        Medico medico = medicoRepository.findById(dto.medicoId())
                .orElseThrow(() -> ResourceNotFoundException.de("Médico", dto.medicoId()));

        if (!regraAgendamento.dentroDaDisponibilidade(medico.getDisponibilidades(), dto.data(), dto.horario())) {
            throw new BusinessException(
                    medico.getNome() + " não atende nesse dia/horário. Escolha outro dia.");
        }
        if (regraAgendamento.agendaLotada(consultaRepository.countByMedicoIdAndData(medico.getId(), dto.data()))) {
            throw new BusinessException("Agenda lotada: " + medico.getNome() + " já atingiu o limite de "
                    + RegraAgendamento.LIMITE_PACIENTES_DIA + " pacientes em " + dto.data() + ".");
        }
        if (consultaRepository.existsByMedicoIdAndDataAndHorario(medico.getId(), dto.data(), dto.horario())) {
            throw new BusinessException("Esse horário já está ocupado. Escolha outro horário.");
        }
        return medico;
    }

    /** Sem médico indicado: procura o primeiro da especialidade que atenda e tenha vaga. */
    private Medico escolherMedicoDaEspecialidade(ConsultaDTO dto) {
        var especialidade = especialidadeRepository.findByEspecialidade(dto.especialidade())
                .orElseThrow(() -> ResourceNotFoundException.de("Especialidade", dto.especialidade()));

        List<Medico> medicos = medicoRepository.findByEspecialidadeId(especialidade.getId());
        if (medicos.isEmpty()) {
            throw new BusinessException("Nenhum médico cadastrado para a especialidade " + dto.especialidade());
        }

        boolean algumAtendeNoDia = false;
        for (Medico m : medicos) {
            if (!regraAgendamento.dentroDaDisponibilidade(m.getDisponibilidades(), dto.data(), dto.horario())) {
                continue;
            }
            algumAtendeNoDia = true;
            boolean lotado = regraAgendamento.agendaLotada(
                    consultaRepository.countByMedicoIdAndData(m.getId(), dto.data()));
            boolean ocupado = consultaRepository.existsByMedicoIdAndDataAndHorario(
                    m.getId(), dto.data(), dto.horario());
            if (!lotado && !ocupado) {
                return m;
            }
        }

        if (!algumAtendeNoDia) {
            throw new BusinessException("Nenhum médico de " + dto.especialidade()
                    + " atende nesse dia. Escolha outro dia.");
        }
        throw new BusinessException("Não há vaga de " + dto.especialidade()
                + " nesse dia/horário (agenda lotada ou horário já ocupado). Tente outro horário.");
    }

    /** Lista as consultas do paciente logado (para "Minhas consultas"). */
    public List<ConsultaResponseDTO> listarDoPaciente(Long pacienteId) {
        return consultaRepository.findByPacienteIdOrderByDataAscHorarioAsc(pacienteId).stream()
                .map(this::toResponse)
                .toList();
    }

    /** Desmarca (remove) uma consulta do próprio paciente, liberando o horário. */
    @Transactional
    public void desmarcar(Long consultaId, Long pacienteId) {
        Consulta consulta = consultaRepository.findById(consultaId)
                .orElseThrow(() -> ResourceNotFoundException.de("Consulta", consultaId));
        if (consulta.getPaciente() == null || !consulta.getPaciente().getId().equals(pacienteId)) {
            throw new BusinessException("Você só pode desmarcar as suas próprias consultas.");
        }
        consultaRepository.delete(consulta);
    }

    private ConsultaResponseDTO toResponse(Consulta c) {
        Medico medico = c.getMedico();
        return new ConsultaResponseDTO(
                c.getId(),
                c.getData() != null ? c.getData().toString() : null,
                c.getHorario() != null ? c.getHorario().toString() : null,
                c.getStatus(),
                medico != null ? medico.getId() : null,
                medico != null ? medico.getNome() : null,
                medico != null && medico.getEspecialidade() != null
                        ? medico.getEspecialidade().getEspecialidade() : null
        );
    }
}
