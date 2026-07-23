package com.example.demo.controler;

import com.example.demo.entities.EspecialidadeMedica;
import com.example.demo.repositories.EspecialidadeMedicaRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Catálogo de especialidades — leitura pública para os selects do front.
 */
@RestController
@RequestMapping("/especialidades")
public class EspecialidadeController {

    private final EspecialidadeMedicaRepository especialidadeRepository;

    public EspecialidadeController(EspecialidadeMedicaRepository especialidadeRepository) {
        this.especialidadeRepository = especialidadeRepository;
    }

    @GetMapping
    public List<String> listar() {
        return especialidadeRepository.findAll().stream()
                .map(EspecialidadeMedica::getEspecialidade)
                .sorted()
                .toList();
    }
}
