package com.example.demo.controler;

import com.example.demo.entities.EspecialidadeMedica;
import com.example.demo.entities.Paciente;
import com.example.demo.repositories.EspecialidadeMedicaRepository;
import com.example.demo.services.PacienteServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/")
public class ControlerMain {

    @Autowired
    private PacienteServices pacienteService;

    @Autowired
    private EspecialidadeMedicaRepository especialidadeRepository;


    @GetMapping("/pacientes")
    public List<Paciente> listar() {
        return pacienteService.listarTodos();
    }



    @GetMapping("/pacientes/{idPaciente}")
    public Paciente encontrarUmPaciente(@PathVariable Long idPaciente) {
        return pacienteService.buscarPorId(idPaciente);
    }


    @PostMapping("/especialidades")
    public ResponseEntity<?> criarEspecialidade(@RequestBody EspecialidadeMedica especialidade) {
        EspecialidadeMedica salva = especialidadeRepository.save(especialidade);
        return ResponseEntity.ok(salva);
    }
}
