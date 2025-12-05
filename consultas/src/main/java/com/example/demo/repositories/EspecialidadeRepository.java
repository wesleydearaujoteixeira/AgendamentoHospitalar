package com.example.demo.repositories;

import com.example.demo.entities.DisponibilidadeMedico;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EspecialidadeRepository extends JpaRepository<DisponibilidadeMedico, Long> {
}
