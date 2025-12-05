package com.example.demo.services;

import com.example.demo.dtos.MedicoDTO;
import com.example.demo.entities.DiaDaSemana;
import com.example.demo.entities.DisponibilidadeMedico;
import com.example.demo.entities.EspecialidadeMedica;
import com.example.demo.entities.Medico;
import com.example.demo.repositories.EspecialidadeMedicaRepository;
import com.example.demo.repositories.MedicoRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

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
}
