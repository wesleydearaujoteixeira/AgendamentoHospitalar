package com.example.demo.auth2;

import com.example.demo.entities.Paciente;
import com.example.demo.repositories.PacienteRepository;
import com.example.demo.services.NotificacaoService;
import com.example.demo.config.TokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {

    @Autowired
    private PacienteRepository pacienteRepository;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private NotificacaoService notificacaoService;

    /** URL do frontend para onde redirecionar apos o login (app.frontend-url). */
    @Value("${app.frontend-url}")
    private String frontendUrl;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException {

        OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();

        String nome = oauthUser.getAttribute("name");
        if (nome == null || nome.isBlank()) {
            nome = "Alguém";
        }

        Paciente paciente = pacienteRepository.findByNome(nome);

        // segurança extra
        if (paciente == null) {
            paciente = new Paciente();
            paciente.setNome(nome);
            paciente = pacienteRepository.save(paciente);
        }

        Long id = paciente.getId();

        // GERAR TOKEN COM O ID
        String token = tokenService.gerarToken(id);

        // Notifica em tempo real quem já está conectado que essa pessoa entrou
        notificacaoService.notificarLogin(nome);

        // REDIRECIONAR PARA O ANGULAR (com o nome para a saudação de boas-vindas)
        String nomeEncoded = URLEncoder.encode(nome, StandardCharsets.UTF_8);
        String base = frontendUrl.endsWith("/")
                ? frontendUrl.substring(0, frontendUrl.length() - 1)
                : frontendUrl;
        response.sendRedirect(
                base + "/login/sucesso?token=" + token + "&nome=" + nomeEncoded);
    }
}
