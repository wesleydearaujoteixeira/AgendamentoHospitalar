package com.example.demo.controler;

import com.example.demo.dtos.AgendamentoExameDTO;
import com.example.demo.dtos.AgendamentoExameResponseDTO;
import com.example.demo.dtos.ExameResumoDTO;
import com.example.demo.dtos.ResponseMessageDTO;
import com.example.demo.entities.AgendamentoExame;
import com.example.demo.services.ExameService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/exames")
public class ExameController {

    private final ExameService exameService;

    public ExameController(ExameService exameService) {
        this.exameService = exameService;
    }

    /** Catálogo público de exames para o front. */
    @GetMapping
    public List<ExameResumoDTO> listar() {
        return exameService.listar();
    }

    /** Lista os exames agendados pelo paciente logado ("Meus exames"). */
    @GetMapping("/meus")
    public List<AgendamentoExameResponseDTO> meusExames(Authentication auth) {
        Long pacienteId = (Long) auth.getPrincipal();
        return exameService.listarDoPaciente(pacienteId);
    }

    /** Desmarca um exame agendado pelo próprio paciente. */
    @DeleteMapping("/agendamentos/{id}")
    public ResponseEntity<?> desmarcar(@PathVariable Long id, Authentication auth) {
        try {
            Long pacienteId = (Long) auth.getPrincipal();
            exameService.desmarcar(id, pacienteId);
            return ResponseEntity.ok(new ResponseMessageDTO("Exame desmarcado com sucesso.", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ResponseMessageDTO(e.getMessage(), null));
        }
    }

    /** Agenda um exame — protegido: o paciente é sempre o do token JWT. */
    @PostMapping("/agendar")
    public ResponseEntity<?> agendar(@RequestBody AgendamentoExameDTO dto, Authentication auth) {
        try {
            Long pacienteId = (Long) auth.getPrincipal();
            AgendamentoExame agendamento = exameService.agendar(dto, pacienteId);

            AgendamentoExameResponseDTO response = new AgendamentoExameResponseDTO(
                    agendamento.getId(),
                    agendamento.getExame().getId(),
                    agendamento.getExame().getNome(),
                    agendamento.getExame().getTipo() != null ? agendamento.getExame().getTipo().name() : null,
                    agendamento.getData().toString(),
                    agendamento.getHorario().toString(),
                    agendamento.getStatus().name()
            );

            return ResponseEntity.ok(
                    new ResponseMessageDTO("Exame agendado com sucesso!", response)
            );

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ResponseMessageDTO(e.getMessage(), null));
        }
    }
}
