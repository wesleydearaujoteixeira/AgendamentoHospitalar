package com.example.demo.repositories;

import com.example.demo.entities.Medico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MedicoRepository extends JpaRepository<Medico, Long> {
    List<Medico> findByEspecialidadeId(Long especialidadeId);

}
