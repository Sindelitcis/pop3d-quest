package com.limelight;

import java.util.Calendar;
import java.util.Locale;

/**
 * Pop3D: o desenho do enfeite de fim de ano do painel "Procurando o seu PC".
 *
 * Um varal de luzes no alto, preso nas pontas e no meio, e flocos de neve (ou
 * estrelinhas douradas, onde o Natal nao e costume) nos cantos, com a saudacao
 * do dia acima do titulo. Tudo fica nas margens: EnfeiteTest confere que nada
 * encosta no texto do painel, em portugues, espanhol e ingles.
 *
 * A animacao e lenta de proposito: as lampadas "respiram" (cada uma no seu
 * tempo) e os flocos giram uma volta a cada minuto e meio. No oculos, detalhe
 * fino demais cintila, entao nenhum traco tem menos de 2 px.
 *
 * Java puro: desenha numa Tela, que no app e o Canvas do Android e nos testes
 * (e nas previas) e o Java2D.
 */
final class Enfeite {

    /** Onde o enfeite e desenhado. Cores em ARGB, posicoes em px do painel. */
    interface Tela {
        /** Linha pelos pontos {x0, y0, x1, y1, ...}, com pontas e juncoes redondas. */
        void linha(float[] xy, float espessura, int cor);

        /** Forma fechada e preenchida. */
        void forma(float[] xy, int cor);

        /** Luz difusa: a cor no centro, sumindo ate transparente na borda. */
        void brilho(float x, float y, float raio, int cor);

        /** Texto centrado em x, com a linha de base em y. */
        void texto(String s, float x, float y, float tamanho, int cor);
    }

    // Painel (igual ao do EstudioActivity)
    static final float W = 1280f, H = 640f;

    // Saudacao: dourada, acima do titulo (que tem a linha de base em 190)
    static final float SAUDACAO_Y = 104f, SAUDACAO_TAMANHO = 36f;
    static final int COR_SAUDACAO = 0xFFFFD166;

    // Varal: preso em tres ganchos (pontas e meio), dois arcos
    static final float GANCHO_Y = 28f, CAIDA = 18f;
    static final float[] GANCHOS_X = { 110f, 640f, 1170f };
    static final int LAMPADAS_POR_ARCO = 8;
    static final int COR_FIO = 0xFF34415A;
    // Paleta do proprio app: dourado, coral, verde-menta e azul
    static final int[] CORES_NATAL = { 0xFFFFD166, 0xFFFF7B72, 0xFF7DE3A8, 0xFF7FB0FF };
    // Onde so a virada e costume: luz quente, sem cara de Natal
    static final int[] CORES_VIRADA = { 0xFFFFD166, 0xFFFFF1C9 };
    // Lampada pendurada: bocal, depois o bulbo
    static final float BOCAL = 6f, BULBO_RX = 7f, BULBO_RY = 10f, BRILHO_RAIO = 24f;
    // Cada lampada vai de 70% a 100% do brilho num ciclo de 5 s
    static final double CICLO_LUZ_S = 5.0;

    // Flocos (ou estrelinhas) {x, y, raio}, nos cantos e longe do texto
    static final float[][] FLOCOS = {
            { 80, 166, 22 }, { 1200, 166, 22 },
            { 104, 546, 32 }, { 1176, 546, 32 },
            { 206, 598, 12 }, { 1074, 598, 12 },
    };
    static final int COR_FLOCO = 0x8CDCE6FF;
    static final int COR_ESTRELA = 0xFFFFD166;
    // Uma volta inteira a cada 90 s
    static final double VOLTA_FLOCO_S = 90.0;

    // Quadros por segundo da animacao: bastante para movimentos lentos
    static final int QUADROS_POR_S = 15;

    final String saudacao;
    final boolean neve;
    final int[] cores;

    Enfeite(String saudacao, boolean neve) {
        this.saudacao = saudacao;
        this.neve = neve;
        this.cores = neve ? CORES_NATAL : CORES_VIRADA;
    }

    /** O enfeite de hoje, pela data, pelo pais e pelo idioma do oculos; null fora de epoca. */
    static Enfeite hoje() {
        if (!Festas.LIGADO) {
            return null;
        }
        Calendar cal = Calendar.getInstance();
        return doDia(Locale.getDefault(), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH));
    }

    static Enfeite doDia(Locale local, int mes, int dia) {
        String pais = Festas.pais(local);
        int periodo = Festas.periodo(pais, mes, dia);
        if (periodo == Festas.NENHUMA) {
            return null;
        }
        return new Enfeite(Festas.saudacao(periodo, local.getLanguage(), pais, local.getScript()),
                Festas.neve(pais));
    }

    /** Desenha o enfeite no instante t (segundos desde que o painel apareceu). */
    void desenhar(Tela tela, double t) {
        for (int i = 0; i < FLOCOS.length; i++) {
            float[] f = FLOCOS[i];
            if (neve) {
                // vizinhos giram em sentidos opostos
                double giro = 2 * Math.PI * t / VOLTA_FLOCO_S * (i % 2 == 0 ? 1 : -1);
                floco(tela, f[0], f[1], f[2], giro + i);
            } else {
                estrela(tela, f[0], f[1], f[2], luz(i + 3, t));
            }
        }
        varal(tela, t);
        tela.texto(saudacao, W / 2, SAUDACAO_Y, SAUDACAO_TAMANHO, COR_SAUDACAO);
    }

    // ------------------------------------------------------------------
    // Varal

    /** Altura do fio em x: parabola entre cada par de ganchos. */
    static float fioY(float x) {
        for (int g = 0; g + 1 < GANCHOS_X.length; g++) {
            float a = GANCHOS_X[g], b = GANCHOS_X[g + 1];
            if (x >= a && x <= b) {
                float s = 2 * (x - a) / (b - a) - 1;
                return GANCHO_Y + CAIDA * (1 - s * s);
            }
        }
        return GANCHO_Y;
    }

    /** Posicao x da lampada i (iguais em cada arco, sem encostar nos ganchos). */
    static float lampadaX(int i) {
        int arco = i / LAMPADAS_POR_ARCO, k = i % LAMPADAS_POR_ARCO;
        float a = GANCHOS_X[arco], b = GANCHOS_X[arco + 1];
        return a + (b - a) * (k + 0.5f) / LAMPADAS_POR_ARCO;
    }

    static int lampadas() {
        return (GANCHOS_X.length - 1) * LAMPADAS_POR_ARCO;
    }

    /** Centro do bulbo da lampada i, pendurado abaixo do fio. */
    static float bulboY(int i) {
        return fioY(lampadaX(i)) + BOCAL + BULBO_RY - 1;
    }

    /** Brilho da lampada i em t: de 0,7 a 1, cada uma com sua fase. */
    static float luz(int i, double t) {
        double fase = (i * 0.618034) % 1.0;
        return (float) (0.85 + 0.15 * Math.sin(2 * Math.PI * (t / CICLO_LUZ_S + fase)));
    }

    private void varal(Tela tela, double t) {
        // o fio
        float x0 = GANCHOS_X[0], x1 = GANCHOS_X[GANCHOS_X.length - 1];
        int passos = 96;
        float[] fio = new float[2 * (passos + 1)];
        for (int i = 0; i <= passos; i++) {
            float x = x0 + (x1 - x0) * i / passos;
            fio[2 * i] = x;
            fio[2 * i + 1] = fioY(x);
        }
        tela.linha(fio, 2.5f, COR_FIO);
        for (float gx : GANCHOS_X) {
            tela.forma(circulo(gx, GANCHO_Y, 3.5f, 12), COR_FIO);
        }
        // as lampadas: primeiro todos os brilhos, depois os bulbos por cima
        int n = lampadas();
        for (int i = 0; i < n; i++) {
            int cor = cores[i % cores.length];
            int alfa = Math.round(0x70 * luz(i, t));
            tela.brilho(lampadaX(i), bulboY(i), BRILHO_RAIO, (alfa << 24) | (cor & 0xFFFFFF));
        }
        for (int i = 0; i < n; i++) {
            float x = lampadaX(i), y = fioY(x), cy = bulboY(i);
            int cor = cores[i % cores.length];
            // bocal: um pouco mais largo que o fio, pendurado
            tela.forma(new float[] { x - 3.5f, y - 1, x + 3.5f, y - 1, x + 3f, y + BOCAL, x - 3f, y + BOCAL },
                    COR_FIO);
            tela.forma(gota(x, cy, BULBO_RX, BULBO_RY), escurecer(cor, luz(i, t)));
            // reflexo pequeno no alto do bulbo
            tela.forma(circulo(x - 2f, cy - 3f, 1.8f, 8), 0xB3FFFFFF);
        }
    }

    /** Bulbo em forma de gota: estreito no bocal, redondo embaixo. */
    static float[] gota(float cx, float cy, float rx, float ry) {
        int n = 24;
        float[] p = new float[2 * n];
        for (int i = 0; i < n; i++) {
            double a = 2 * Math.PI * i / n;
            float s = (float) Math.sin(a), c = (float) Math.cos(a);
            // em cima (s < 0) a largura afina para 60%
            float largura = s < 0 ? rx * (1 + 0.4f * s) : rx;
            p[2 * i] = cx + c * largura;
            p[2 * i + 1] = cy + s * ry;
        }
        return p;
    }

    static float[] circulo(float cx, float cy, float r, int n) {
        float[] p = new float[2 * n];
        for (int i = 0; i < n; i++) {
            double a = 2 * Math.PI * i / n;
            p[2 * i] = cx + (float) Math.cos(a) * r;
            p[2 * i + 1] = cy + (float) Math.sin(a) * r;
        }
        return p;
    }

    /** A cor do bulbo acompanha o brilho, mas so um pouco (luz 0,7 -> 88%). */
    static int escurecer(int cor, float luz) {
        float k = 0.6f + 0.4f * luz;
        int r = Math.round(((cor >> 16) & 0xFF) * k);
        int g = Math.round(((cor >> 8) & 0xFF) * k);
        int b = Math.round((cor & 0xFF) * k);
        return (cor & 0xFF000000) | (r << 16) | (g << 8) | b;
    }

    // ------------------------------------------------------------------
    // Cantos

    /** Floco de seis bracos, cada um com dois pares de galhos, e um hexagono no meio. */
    static void floco(Tela tela, float x, float y, float raio, double giro) {
        float esp = Math.max(2.2f, raio * 0.085f);
        for (int i = 0; i < 6; i++) {
            double a = giro + Math.PI / 3 * i;
            float dx = (float) Math.cos(a), dy = (float) Math.sin(a);
            tela.linha(new float[] { x + dx * raio * 0.18f, y + dy * raio * 0.18f, x + dx * raio, y + dy * raio },
                    esp, COR_FLOCO);
            float[][] galhos = { { 0.42f, 0.30f }, { 0.68f, 0.20f } };
            for (float[] g : galhos) {
                float gx = x + dx * raio * g[0], gy = y + dy * raio * g[0], tam = raio * g[1];
                for (int lado = -1; lado <= 1; lado += 2) {
                    double b = a + lado * Math.toRadians(55);
                    tela.linha(new float[] { gx, gy, gx + (float) Math.cos(b) * tam, gy + (float) Math.sin(b) * tam },
                            esp, COR_FLOCO);
                }
            }
        }
        float[] hex = new float[14];
        for (int i = 0; i <= 6; i++) {
            double a = giro + Math.PI / 3 * i;
            hex[2 * i] = x + (float) Math.cos(a) * raio * 0.18f;
            hex[2 * i + 1] = y + (float) Math.sin(a) * raio * 0.18f;
        }
        tela.linha(hex, esp, COR_FLOCO);
    }

    /** Estrelinha de quatro pontas com um brilho em volta; luz de 0,7 a 1 muda o tamanho. */
    static void estrela(Tela tela, float x, float y, float raio, float luz) {
        float r = raio * (0.8f + 0.2f * luz);
        tela.brilho(x, y, r * 1.5f, (Math.round(0x50 * luz) << 24) | (COR_ESTRELA & 0xFFFFFF));
        float[] p = new float[16];
        for (int i = 0; i < 8; i++) {
            double a = -Math.PI / 2 + Math.PI / 4 * i;
            float d = i % 2 == 0 ? r : r * 0.22f;
            p[2 * i] = x + (float) Math.cos(a) * d;
            p[2 * i + 1] = y + (float) Math.sin(a) * d;
        }
        tela.forma(p, 0xD9000000 | (COR_ESTRELA & 0xFFFFFF));
    }
}
