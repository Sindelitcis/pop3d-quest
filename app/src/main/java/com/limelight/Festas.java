package com.limelight;

import java.util.Calendar;

/**
 * Pop3D: enfeite de fim de ano do painel local ("Procurando o seu PC").
 * De 15 de dezembro a 6 de janeiro o painel ganha um varal de luzes, flocos de
 * neve e uma saudacao; no resto do ano ele fica como sempre foi. A data e a do
 * proprio oculos, entao o enfeite some sozinho sem precisar de outra versao.
 *
 * Java puro (sem Android) para dar para testar em FestasTest.
 */
final class Festas {
    /** Liga/desliga geral: false tira o enfeite sem mexer em mais nada. */
    static final boolean LIGADO = true;

    static final int NENHUMA = 0, NATAL = 1, ANO_NOVO = 2;

    private Festas() {
    }

    /** mes de 1 a 12, dia de 1 a 31. */
    static int periodo(int mes, int dia) {
        if (mes == 12 && dia >= 15 && dia <= 25) {
            return NATAL;
        }
        if ((mes == 12 && dia >= 26) || (mes == 1 && dia <= 6)) {
            return ANO_NOVO;
        }
        return NENHUMA;
    }

    static int periodoHoje() {
        if (!LIGADO) {
            return NENHUMA;
        }
        Calendar hoje = Calendar.getInstance();
        return periodo(hoje.get(Calendar.MONTH) + 1, hoje.get(Calendar.DAY_OF_MONTH));
    }

    /** Idioma do oculos: portugues, espanhol ou (o resto) ingles, como o resto do painel. */
    static String saudacao(int periodo, String lingua) {
        boolean pt = "pt".equals(lingua), es = "es".equals(lingua);
        if (periodo == NATAL) {
            return pt ? "Boas festas!" : es ? "¡Felices fiestas!" : "Happy holidays!";
        }
        if (periodo == ANO_NOVO) {
            return pt ? "Feliz Ano Novo!" : es ? "¡Feliz Año Nuevo!" : "Happy New Year!";
        }
        return null;
    }

    // Varal de luzes no alto do painel: dois arcos presos nas pontas e no meio
    // (a saudacao fica bem abaixo do ponto do meio, onde o fio esta mais alto)
    static final float VARAL_X0 = 70f, VARAL_X1 = 1210f, VARAL_Y = 24f, VARAL_CAIDA = 30f;
    static final int LAMPADAS = 18;
    static final int[] CORES_LAMPADAS = { 0xFFFF5A5F, 0xFFFFD166, 0xFF7DE3A8, 0xFF7FB0FF };

    /** Altura do fio no ponto t (0 a 1 de uma ponta a outra). */
    static float varalY(float t) {
        return VARAL_Y + VARAL_CAIDA * (float) Math.abs(Math.sin(2 * Math.PI * t));
    }

    // Flocos de neve {x, y, raio} nas margens, longe das linhas de texto
    static final float[][] FLOCOS = {
            { 72, 160, 26 }, { 1208, 160, 26 },
            { 112, 300, 16 }, { 1168, 300, 16 },
            { 92, 548, 30 }, { 1188, 548, 30 },
            { 232, 602, 13 }, { 1048, 602, 13 },
    };
}
