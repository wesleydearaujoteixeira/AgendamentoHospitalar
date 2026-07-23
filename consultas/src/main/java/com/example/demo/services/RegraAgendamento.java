package com.example.demo.services;

import com.example.demo.common.exception.BusinessException;
import com.example.demo.entities.DiaDaSemana;
import com.example.demo.entities.DisponibilidadeMedico;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Regras de negócio de agendamento, isoladas do JPA para serem 100% testáveis
 * por unidade (sem Spring, sem banco). Reutilizável por consultas e exames.
 */
@Component
public class RegraAgendamento {

    /** Limite de pacientes que um médico (ou exame) atende por dia. */
    public static final int LIMITE_PACIENTES_DIA = 4;

    /** {@code true} quando o total já marcado no dia atingiu o limite diário. */
    public boolean agendaLotada(int jaMarcadosNoDia) {
        return jaMarcadosNoDia >= LIMITE_PACIENTES_DIA;
    }

    /**
     * {@code true} se a data cai no dia de atendimento e o horário dentro da janela
     * [inicio, fim). Genérico: serve tanto para a disponibilidade do médico quanto
     * para a janela de um exame.
     */
    public boolean atendeNoDiaHorario(DiaDaSemana diaAtendimento, LocalTime inicio, LocalTime fim,
                                      LocalDate data, LocalTime horario) {
        return diaDaSemanaDe(data) == diaAtendimento
                && !horario.isBefore(inicio)
                && horario.isBefore(fim);
    }

    /** Converte o dia da data para o enum de domínio. */
    public DiaDaSemana diaDaSemanaDe(LocalDate data) {
        return switch (data.getDayOfWeek()) {
            case MONDAY -> DiaDaSemana.SEGUNDA;
            case TUESDAY -> DiaDaSemana.TERCA;
            case WEDNESDAY -> DiaDaSemana.QUARTA;
            case THURSDAY -> DiaDaSemana.QUINTA;
            case FRIDAY -> DiaDaSemana.SEXTA;
            case SATURDAY -> DiaDaSemana.SABADO;
            case SUNDAY -> DiaDaSemana.DOMINGO;
        };
    }

    /** Não permite agendar em data/horário já passados. */
    public void validarNaoPassado(LocalDate data, LocalTime horario) {
        if (LocalDateTime.of(data, horario).isBefore(LocalDateTime.now())) {
            throw new BusinessException("Não é possível agendar em uma data/horário no passado.");
        }
    }

    /** {@code true} se o horário cai dentro de alguma janela de expediente do dia. */
    public boolean dentroDaDisponibilidade(List<DisponibilidadeMedico> disponibilidades,
                                           LocalDate data, LocalTime horario) {
        return disponibilidades.stream().anyMatch(d ->
                atendeNoDiaHorario(d.getDiaSemana(), d.getHoraInicio(), d.getHoraFim(), data, horario));
    }

    /**
     * Gera os horários livres numa data a partir das janelas de disponibilidade e da
     * duração do slot, descartando os já ocupados.
     *
     * @param duracaoMinutos tamanho de cada slot (ex.: 30)
     * @param ocupados       horários já agendados naquela data
     */
    public List<LocalTime> horariosLivres(List<DisponibilidadeMedico> disponibilidades,
                                          LocalDate data, int duracaoMinutos,
                                          List<LocalTime> ocupados) {
        if (duracaoMinutos <= 0) {
            throw new BusinessException("A duração do slot deve ser maior que zero.");
        }
        DiaDaSemana dia = diaDaSemanaDe(data);
        List<LocalTime> livres = new ArrayList<>();
        for (DisponibilidadeMedico d : disponibilidades) {
            if (d.getDiaSemana() != dia) {
                continue;
            }
            for (LocalTime slot = d.getHoraInicio();
                 slot.isBefore(d.getHoraFim());
                 slot = slot.plusMinutes(duracaoMinutos)) {
                if (!ocupados.contains(slot)) {
                    livres.add(slot);
                }
            }
        }
        return livres;
    }
}
