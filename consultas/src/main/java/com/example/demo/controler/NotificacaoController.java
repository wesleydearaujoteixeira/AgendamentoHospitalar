package com.example.demo.controler;

import com.example.demo.dtos.NotificacaoDTO;
import com.example.demo.services.NotificacaoService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/notificacoes")
public class NotificacaoController {

    private final NotificacaoService notificacaoService;

    public NotificacaoController(NotificacaoService notificacaoService) {
        this.notificacaoService = notificacaoService;
    }

    /** Dispara uma notificação de teste (útil para validar o som no front). */
    @PostMapping("/teste")
    public NotificacaoDTO teste() {
        NotificacaoDTO n = NotificacaoDTO.agora(
                "INFO",
                "Notificação de teste",
                "Se você ouviu o som, está funcionando! 🔔");
        notificacaoService.enviar(n);
        return n;
    }
}
