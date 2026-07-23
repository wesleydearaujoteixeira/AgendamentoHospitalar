package com.example.demo.controler;


import com.example.demo.dtos.MedicoDTO;
import com.example.demo.dtos.MedicoResumoDTO;
import com.example.demo.entities.Medico;
import com.example.demo.services.MedicoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/medicos")
public class MedicoController {

    @Autowired
    private  MedicoService medicoService;

    @PostMapping
    public Medico cadastrar(@RequestBody MedicoDTO dto) {
        return medicoService.cadastrarMedico(dto);
    }

    /**
     * Lista os médicos para o cliente escolher. Com {@code ?especialidade=Cardiologia}
     * filtra pela especialidade; sem o parâmetro, devolve todos.
     */
    @GetMapping
    public List<MedicoResumoDTO> listar(@RequestParam(required = false) String especialidade) {
        return (especialidade == null || especialidade.isBlank())
                ? medicoService.listarTodos()
                : medicoService.listarPorEspecialidade(especialidade);
    }
}
