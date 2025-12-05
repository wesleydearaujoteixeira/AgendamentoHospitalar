package com.example.demo.auth2;

import com.example.demo.entities.Paciente;
import com.example.demo.repositories.PacienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    @Autowired
    private PacienteRepository pacienteRepository;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) {
        OAuth2User user = super.loadUser(userRequest);

        String nome = user.getAttribute("name");
        String foto = user.getAttribute("picture");

        Paciente paciente = pacienteRepository.findByNome(nome);

        if (paciente == null) {
            paciente= new Paciente();
            paciente.setNome(nome);
        }

        paciente.setNome(nome);
        paciente.setFotoPerfil(foto);
        Long idGerado = paciente.getId();

        System.out.println("ID do usuário autenticado: " + idGerado);


        pacienteRepository.save(paciente);

        return user;
    }
}
