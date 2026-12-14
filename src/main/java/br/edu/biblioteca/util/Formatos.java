/*
 * Projeto de Bloco 26E4_5 · TP2 · Sistema de Gestão de Biblioteca Universitária
 * Aluno: Caio Mozeika
 */
package br.edu.biblioteca.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

/** Formatação em português: datas DD/MM/AAAA (RNF-08) e valores em reais. */
public final class Formatos {

    private static final DateTimeFormatter DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final Locale PT_BR = Locale.of("pt", "BR");

    private Formatos() {
    }

    public static String data(LocalDate data) {
        return data == null ? "-" : data.format(DATA);
    }

    /** @throws DateTimeParseException se o texto não for uma data válida em DD/MM/AAAA */
    public static LocalDate lerData(String texto) {
        return LocalDate.parse(texto.trim(), DATA);
    }

    public static String moeda(BigDecimal valor) {
        return NumberFormat.getCurrencyInstance(PT_BR).format(valor).replace(' ', ' ');
    }
}
