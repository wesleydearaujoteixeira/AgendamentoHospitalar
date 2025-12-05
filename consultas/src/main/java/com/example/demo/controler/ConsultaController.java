package com.example.demo.controler;

import com.example.demo.dtos.ConsultaDTO;
import com.example.demo.dtos.ConsultaResponseDTO;
import com.example.demo.dtos.ResponseMessageDTO;
import com.example.demo.entities.Consulta;
import com.example.demo.services.ConsultaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/consultas")
public class ConsultaController {

    private final ConsultaService consultaService;

    public ConsultaController(ConsultaService consultaService) {
        this.consultaService = consultaService;
    }

    @PostMapping
    public ResponseEntity<?> marcarConsulta(@RequestBody ConsultaDTO dto) {
        try {

            Consulta consulta = consultaService.marcarConsulta(dto);

            ConsultaResponseDTO response = new ConsultaResponseDTO(
                    consulta.getId(),
                    consulta.getData().toString(),
                    consulta.getHorario().toString(),
                    consulta.getStatus(),
                    consulta.getMedico().getId(),
                    consulta.getMedico().getNome(),
                    consulta.getMedico().getEspecialidade().getEspecialidade()
            );

            return ResponseEntity.ok(
                    new ResponseMessageDTO("Consulta cadastrada com sucesso!", response)
            );

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ResponseMessageDTO(e.getMessage(), null));
        }

    }

    }