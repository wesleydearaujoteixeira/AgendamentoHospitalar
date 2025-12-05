package com.example.demo.repositories;

import com.example.demo.entities.EspecialidadeMedica;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EspecialidadeMedicaRepository extends JpaRepository<EspecialidadeMedica, Long> {
    Optional<EspecialidadeMedica> findByEspecialidade(String especialidade);

}
