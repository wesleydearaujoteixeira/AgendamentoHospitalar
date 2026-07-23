package com.example.demo.services;

import com.example.demo.common.exception.ResourceNotFoundException;
import com.example.demo.dtos.MedicoDTO;
import com.example.demo.dtos.MedicoResumoDTO;
import com.example.demo.entities.DiaDaSemana;
import com.example.demo.entities.DisponibilidadeMedico;
import com.example.demo.entities.EspecialidadeMedica;
import com.example.demo.entities.Medico;
import com.example.demo.repositories.EspecialidadeMedicaRepository;
import com.example.demo.repositories.MedicoRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MedicoService {

    private final MedicoRepository medicoRepository;
    private final EspecialidadeMedicaRepository especialidadeRepository;

    public MedicoService(MedicoRepository medicoRepository,
                         EspecialidadeMedicaRepository especialidadeRepository) {
        this.medicoRepository = medicoRepository;
        this.especialidadeRepository = especialidadeRepository;
    }

    @Transactional
    public Medico cadastrarMedico(MedicoDTO dto) {

        // Buscar a especialidade
        EspecialidadeMedica especialidade = especialidadeRepository.findById(dto.especialidadeId())
                .orElseThrow(() -> new RuntimeException("Especialidade não encontrada"));

        // Criar médico
        Medico medico = new Medico();
        medico.setNome(dto.nome());
        medico.setEspecialidade(especialidade);

        // Criar disponibilidades
        if (dto.disponibilidades() != null && !dto.disponibilidades().isEmpty()) {

            dto.disponibilidades().forEach(d -> {

                DisponibilidadeMedico disp = new DisponibilidadeMedico();

                disp.setMedico(medico);
                disp.setDiaSemana(DiaDaSemana.valueOf(d.diaSemana()));
                disp.setHoraInicio(d.horaInicio());
                disp.setHoraFim(d.horaFim());

                medico.getDisponibilidades().add(disp);
            });
        }

        return medicoRepository.save(medico);
    }

    /** Lista todos os médicos (resumo) para o front. */
    @Transactional
    public List<MedicoResumoDTO> listarTodos() {
        return medicoRepository.findAll().stream().map(this::toResumo).toList();
    }

    /** Lista os médicos de uma especialidade (pelo nome) para o cliente escolher. */
    @Transactional
    public List<MedicoResumoDTO> listarPorEspecialidade(String nomeEspecialidade) {
        EspecialidadeMedica especialidade = especialidadeRepository.findByEspecialidade(nomeEspecialidade)
                .orElseThrow(() -> ResourceNotFoundException.de("Especialidade", nomeEspecialidade));
        return medicoRepository.findByEspecialidadeId(especialidade.getId()).stream()
                .map(this::toResumo).toList();
    }

    /** Converte a entidade em resumo, expondo o dia/horário fixo de atendimento. */
    private MedicoResumoDTO toResumo(Medico m) {
        DisponibilidadeMedico disp = m.getDisponibilidades().isEmpty()
                ? null : m.getDisponibilidades().get(0);
        return new MedicoResumoDTO(
                m.getId(),
                m.getNome(),
                m.getSexo() != null ? m.getSexo().name() : null,
                m.getEspecialidade() != null ? m.getEspecialidade().getEspecialidade() : null,
                disp != null ? disp.getDiaSemana().name() : null,
                disp != null ? disp.getHoraInicio().toString() : null,
                disp != null ? disp.getHoraFim().toString() : null
        );
    }
}
