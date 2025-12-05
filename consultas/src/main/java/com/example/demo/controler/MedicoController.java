package com.example.demo.controler;


import com.example.demo.dtos.MedicoDTO;
import com.example.demo.entities.Medico;
import com.example.demo.services.MedicoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/medicos")
public class MedicoController {

    @Autowired
    private  MedicoService medicoService;

    @PostMapping
    public Medico cadastrar(@RequestBody MedicoDTO dto) {
        return medicoService.cadastrarMedico(dto);
    }
}
