package com.example.demo.auth2;

import com.example.demo.entities.Paciente;
import com.example.demo.repositories.PacienteRepository;
import com.example.demo.config.TokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.io.IOException;

@Component
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {

    @Autowired
    private PacienteRepository pacienteRepository;

    @Autowired
    private TokenService tokenService;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException {

        OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();

        String nome = oauthUser.getAttribute("name");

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

        System.out.println(" id do usuario " + token);

        // REDIRECIONAR PARA O ANGULAR
        response.sendRedirect("http://localhost:4200/login/sucesso?token=" + token);
    }
}
