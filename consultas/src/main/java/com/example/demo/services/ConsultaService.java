package com.example.demo.services;

import com.example.demo.dtos.ConsultaDTO;
import com.example.demo.entities.Consulta;
import com.example.demo.entities.Medico;
import com.example.demo.entities.Paciente;
import com.example.demo.repositories.ConsultaRepository;
import com.example.demo.repositories.EspecialidadeMedicaRepository;
import com.example.demo.repositories.MedicoRepository;
import com.example.demo.repositories.PacienteRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
@Service
public class ConsultaService {

    private final ConsultaRepository consultaRepository;
    private final PacienteRepository pacienteRepository;
    private final MedicoRepository medicoRepository;
    private final EspecialidadeMedicaRepository especialidadeRepository;

    public ConsultaService(ConsultaRepository consultaRepository,
                           PacienteRepository pacienteRepository,
                           MedicoRepository medicoRepository,
                           EspecialidadeMedicaRepository especialidadeRepository) {
        this.consultaRepository = consultaRepository;
        this.pacienteRepository = pacienteRepository;
        this.medicoRepository = medicoRepository;
        this.especialidadeRepository = especialidadeRepository;
    }

    @Transactional
    public Consulta marcarConsulta(ConsultaDTO dto) {

        // 1. Verificar se paciente existe
        Paciente paciente = pacienteRepository.findById(dto.pacienteId())
                .orElseThrow(() -> new RuntimeException("Paciente não encontrado"));

        // 2. Buscar especialidade pelo nome vindo do select
        var especialidade = especialidadeRepository.findByEspecialidade(dto.especialidade())
                .orElseThrow(() -> new RuntimeException("Especialidade não encontrada: " + dto.especialidade()));

        // 3. Buscar médicos cadastrados nessa especialidade
        var medicos = medicoRepository.findByEspecialidadeId(especialidade.getId());

        if (medicos.isEmpty()) {
            throw new RuntimeException("Nenhum médico encontrado para a especialidade " + dto.especialidade());
        }

        // 4. Procurar médico disponível
        Medico medicoEscolhido = null;

        for (Medico m : medicos) {
            boolean ocupado = consultaRepository.existsByMedicoIdAndDataAndHorario(
                    m.getId(),
                    dto.data(),
                    dto.horario()
            );

            if (!ocupado) {
                medicoEscolhido = m;
                break;
            }
        }

        if (medicoEscolhido == null) {
            throw new RuntimeException("Nenhum médico disponível nesse horário para " + dto.especialidade());
        }

        Consulta consulta = new Consulta();
        consulta.setPaciente(paciente);
        consulta.setMedico(medicoEscolhido);
        consulta.setData(dto.data());
        consulta.setHorario(dto.horario());
        consulta.setStatus("MARCADA");

        return consultaRepository.save(consulta);
    }
}
