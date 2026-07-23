package com.example.demo.controler;

import com.example.demo.dtos.ConsultaDTO;
import com.example.demo.dtos.ConsultaResponseDTO;
import com.example.demo.dtos.ResponseMessageDTO;
import com.example.demo.entities.Consulta;
import com.example.demo.services.ConsultaService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/consultas")
public class ConsultaController {

    private final ConsultaService consultaService;

    public ConsultaController(ConsultaService consultaService) {
        this.consultaService = consultaService;
    }

    /** Lista as consultas do paciente logado ("Minhas consultas"). */
    @GetMapping("/minhas")
    public List<ConsultaResponseDTO> minhasConsultas(Authentication auth) {
        Long pacienteId = (Long) auth.getPrincipal();
        return consultaService.listarDoPaciente(pacienteId);
    }

    /** Desmarca uma consulta do próprio paciente. */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> desmarcar(@PathVariable Long id, Authentication auth) {
        try {
            Long pacienteId = (Long) auth.getPrincipal();
            consultaService.desmarcar(id, pacienteId);
            return ResponseEntity.ok(new ResponseMessageDTO("Consulta desmarcada com sucesso.", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ResponseMessageDTO(e.getMessage(), null));
        }
    }

    @PostMapping
    public ResponseEntity<?> marcarConsulta(@RequestBody ConsultaDTO dto,
                                            org.springframework.security.core.Authentication auth) {
        try {

            // Segurança: o paciente é sempre o do token JWT (ignora o pacienteId do cliente)
            Long pacienteId = (Long) auth.getPrincipal();
            ConsultaDTO dtoSeguro = new ConsultaDTO(
                    pacienteId, dto.medicoId(), dto.data(), dto.horario(),
                    dto.status(), dto.medicoNome(), dto.especialidade());

            Consulta consulta = consultaService.marcarConsulta(dtoSeguro);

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