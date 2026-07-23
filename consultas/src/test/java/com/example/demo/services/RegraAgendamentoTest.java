package com.example.demo.services;

import com.example.demo.common.exception.BusinessException;
import com.example.demo.entities.DiaDaSemana;
import com.example.demo.entities.DisponibilidadeMedico;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Testes de unidade das regras de agendamento — puros, sem Spring nem banco.
 */
class RegraAgendamentoTest {

    private final RegraAgendamento regra = new RegraAgendamento();

    // Datas de referência com dia da semana conhecido:
    private static final LocalDate SEGUNDA = LocalDate.of(2024, 1, 1);  // segunda-feira
    private static final LocalDate TERCA = LocalDate.of(2024, 1, 2);    // terça-feira
    private static final LocalDate SABADO = LocalDate.of(2024, 1, 6);   // sábado
    private static final LocalDate DOMINGO = LocalDate.of(2024, 1, 7);  // domingo

    private DisponibilidadeMedico janela(DiaDaSemana dia, String inicio, String fim) {
        DisponibilidadeMedico d = new DisponibilidadeMedico();
        d.setDiaSemana(dia);
        d.setHoraInicio(LocalTime.parse(inicio));
        d.setHoraFim(LocalTime.parse(fim));
        return d;
    }

    @Test
    @DisplayName("mapeia LocalDate para o enum DiaDaSemana")
    void mapeiaDiaDaSemana() {
        assertEquals(DiaDaSemana.SEGUNDA, regra.diaDaSemanaDe(SEGUNDA));
        assertEquals(DiaDaSemana.TERCA, regra.diaDaSemanaDe(TERCA));
        assertEquals(DiaDaSemana.SABADO, regra.diaDaSemanaDe(SABADO));
        assertEquals(DiaDaSemana.DOMINGO, regra.diaDaSemanaDe(DOMINGO));
    }

    @Test
    @DisplayName("rejeita agendamento no passado e aceita no futuro")
    void validaDataPassada() {
        LocalDate ontem = LocalDate.now().minusDays(1);
        LocalDate amanha = LocalDate.now().plusDays(1);

        assertThrows(BusinessException.class,
                () -> regra.validarNaoPassado(ontem, LocalTime.of(10, 0)));

        // não deve lançar
        regra.validarNaoPassado(amanha, LocalTime.of(10, 0));
    }

    @Test
    @DisplayName("valida se o horário cai dentro do expediente do médico")
    void validaDentroDaDisponibilidade() {
        List<DisponibilidadeMedico> disp = List.of(janela(DiaDaSemana.SEGUNDA, "08:00", "12:00"));

        assertTrue(regra.dentroDaDisponibilidade(disp, SEGUNDA, LocalTime.of(9, 0)));
        assertTrue(regra.dentroDaDisponibilidade(disp, SEGUNDA, LocalTime.of(8, 0)));   // início inclusivo
        assertFalse(regra.dentroDaDisponibilidade(disp, SEGUNDA, LocalTime.of(12, 0))); // fim exclusivo
        assertFalse(regra.dentroDaDisponibilidade(disp, SEGUNDA, LocalTime.of(7, 59)));
        assertFalse(regra.dentroDaDisponibilidade(disp, TERCA, LocalTime.of(9, 0)));    // outro dia
    }

    @Test
    @DisplayName("gera os horários livres descartando os ocupados")
    void geraHorariosLivres() {
        List<DisponibilidadeMedico> disp = List.of(janela(DiaDaSemana.SEGUNDA, "08:00", "10:00"));
        List<LocalTime> ocupados = List.of(LocalTime.of(9, 0));

        List<LocalTime> livres = regra.horariosLivres(disp, SEGUNDA, 30, ocupados);

        assertEquals(
                List.of(LocalTime.of(8, 0), LocalTime.of(8, 30), LocalTime.of(9, 30)),
                livres);
    }

    @Test
    @DisplayName("duração de slot inválida lança BusinessException")
    void duracaoInvalida() {
        List<DisponibilidadeMedico> disp = List.of(janela(DiaDaSemana.SEGUNDA, "08:00", "10:00"));
        assertThrows(BusinessException.class,
                () -> regra.horariosLivres(disp, SEGUNDA, 0, List.of()));
    }

    @Test
    @DisplayName("agenda só fica lotada ao atingir o limite diário de pacientes")
    void agendaLotadaNoLimite() {
        assertFalse(regra.agendaLotada(0));
        assertFalse(regra.agendaLotada(RegraAgendamento.LIMITE_PACIENTES_DIA - 1)); // 3 marcados
        assertTrue(regra.agendaLotada(RegraAgendamento.LIMITE_PACIENTES_DIA));       // 4 marcados
        assertTrue(regra.agendaLotada(RegraAgendamento.LIMITE_PACIENTES_DIA + 1));   // acima do limite
    }

    @Test
    @DisplayName("atendeNoDiaHorario valida dia certo e janela [início, fim)")
    void atendeNoDiaHorario() {
        // janela: SEGUNDA das 08:00 às 12:00
        assertTrue(regra.atendeNoDiaHorario(DiaDaSemana.SEGUNDA,
                LocalTime.parse("08:00"), LocalTime.parse("12:00"), SEGUNDA, LocalTime.of(8, 0)));   // início inclusivo
        assertTrue(regra.atendeNoDiaHorario(DiaDaSemana.SEGUNDA,
                LocalTime.parse("08:00"), LocalTime.parse("12:00"), SEGUNDA, LocalTime.of(11, 59)));
        assertFalse(regra.atendeNoDiaHorario(DiaDaSemana.SEGUNDA,
                LocalTime.parse("08:00"), LocalTime.parse("12:00"), SEGUNDA, LocalTime.of(12, 0)));  // fim exclusivo
        assertFalse(regra.atendeNoDiaHorario(DiaDaSemana.SEGUNDA,
                LocalTime.parse("08:00"), LocalTime.parse("12:00"), TERCA, LocalTime.of(9, 0)));     // outro dia
    }
}
