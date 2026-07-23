package com.example.demo.services;

import com.example.demo.dtos.NotificacaoDTO;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class NotificacaoServiceTest {

    @Test
    void notificarNovaConsultaPublicaNoTopicoCerto() {
        SimpMessagingTemplate template = mock(SimpMessagingTemplate.class);
        NotificacaoService service = new NotificacaoService(template);

        service.notificarNovaConsulta("Dra. Helena", "Cardiologia", "2026-08-01", "09:00");

        ArgumentCaptor<NotificacaoDTO> captor = ArgumentCaptor.forClass(NotificacaoDTO.class);
        verify(template).convertAndSend(eq(NotificacaoService.TOPICO), captor.capture());

        NotificacaoDTO enviada = captor.getValue();
        assertEquals("CONSULTA", enviada.tipo());
        assertEquals("Consulta agendada", enviada.titulo());
    }
}
