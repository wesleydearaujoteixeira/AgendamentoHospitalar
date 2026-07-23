package com.example.demo.services;

import com.example.demo.dtos.NotificacaoDTO;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

/**
 * Publica notificações no tópico WebSocket. Reutilizável por qualquer fluxo
 * (consultas, exames, lembretes...).
 */
@Service
public class NotificacaoService {

    public static final String TOPICO = "/topic/notificacoes";

    private final SimpMessagingTemplate messagingTemplate;

    public NotificacaoService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    /** Envia uma notificação já pronta para todos os clientes conectados. */
    public void enviar(NotificacaoDTO notificacao) {
        messagingTemplate.convertAndSend(TOPICO, notificacao);
    }

    /** Atalho para o evento "consulta agendada". */
    public void notificarNovaConsulta(String medicoNome, String especialidade,
                                      String data, String horario) {
        enviar(NotificacaoDTO.agora(
                "CONSULTA",
                "Consulta agendada",
                "Consulta com " + medicoNome + " (" + especialidade + ") em "
                        + data + " às " + horario + "."));
    }

    /** Atalho para o evento "exame agendado". */
    public void notificarNovoExame(String exameNome, String data, String horario) {
        enviar(NotificacaoDTO.agora(
                "EXAME",
                "Exame agendado",
                "Exame de " + exameNome + " agendado para " + data + " às " + horario + "."));
    }

    /** Atalho para o evento "usuário entrou" (presença). */
    public void notificarLogin(String nome) {
        enviar(NotificacaoDTO.agora(
                "LOGIN",
                "Novo acesso",
                nome + " acabou de entrar no VidaMais."));
    }
}
