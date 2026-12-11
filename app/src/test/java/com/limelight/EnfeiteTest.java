package com.limelight;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.awt.Font;
import java.awt.font.FontRenderContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.junit.Test;

public class EnfeiteTest {

    /** Guarda a caixa de cada coisa desenhada. */
    private static final class Caixas implements Enfeite.Tela {
        final List<float[]> tracos = new ArrayList<>();
        final List<float[]> brilhos = new ArrayList<>();
        final List<String> textos = new ArrayList<>();

        private void caixa(float[] xy, float folga) {
            float x0 = Float.MAX_VALUE, y0 = Float.MAX_VALUE, x1 = -Float.MAX_VALUE, y1 = -Float.MAX_VALUE;
            for (int i = 0; i + 1 < xy.length; i += 2) {
                x0 = Math.min(x0, xy[i]);
                x1 = Math.max(x1, xy[i]);
                y0 = Math.min(y0, xy[i + 1]);
                y1 = Math.max(y1, xy[i + 1]);
            }
            tracos.add(new float[] { x0 - folga, y0 - folga, x1 + folga, y1 + folga });
        }

        @Override
        public void linha(float[] xy, float espessura, int cor) {
            assertTrue("traco fino demais para o oculos: " + espessura, espessura >= 2f);
            caixa(xy, espessura / 2);
        }

        @Override
        public void forma(float[] xy, int cor) {
            caixa(xy, 0);
        }

        @Override
        public void brilho(float x, float y, float raio, int cor) {
            brilhos.add(new float[] { x - raio, y - raio, x + raio, y + raio, raio });
        }

        @Override
        public void texto(String s, float x, float y, float tamanho, int cor) {
            textos.add(s);
        }
    }

    // O texto do painel (EstudioActivity), medido em Roboto, a fonte do Android,
    // na lingua mais larga de cada linha, com 12 px de folga: {x0, y0, x1, y1}
    private static final float[][] TEXTO = {
            { 178, 118, 1102, 210 },  // "Procurando o seu PC..." (88, negrito)
            { 160, 236, 1120, 296 },  // "Abra o Pop3D no computador (mesmo Wi-Fi)" (46)
            { 85, 326, 1195, 386 },   // "Your PC didn't answer: ..." (44, negrito)
            { 241, 394, 1039, 454 },  // "Botao A: ..." (44, negrito)
            { 309, 482, 971, 536 },   // "Ainda nao tem? Baixe gratis em:" (36)
            { 504, 534, 776, 594 },   // "pop3d.quest" (44, negrito)
    };

    private static boolean cruza(float[] a, float[] b) {
        return a[0] < b[2] && b[0] < a[2] && a[1] < b[3] && b[1] < a[3];
    }

    private static List<Caixas> quadros(Enfeite e) {
        List<Caixas> todos = new ArrayList<>();
        // um minuto e meio: uma volta inteira dos flocos e varios ciclos das luzes
        for (double t = 0; t <= Enfeite.VOLTA_FLOCO_S; t += 0.25) {
            Caixas c = new Caixas();
            e.desenhar(c, t);
            todos.add(c);
        }
        return todos;
    }

    private static final Enfeite NATAL = new Enfeite("Feliz Natal!", true);
    private static final Enfeite VIRADA = new Enfeite("Happy New Year!", false);

    @Test
    public void nadaEncostaNoTextoDoPainel() {
        for (Enfeite e : new Enfeite[] { NATAL, VIRADA }) {
            for (Caixas c : quadros(e)) {
                for (float[] t : c.tracos) {
                    for (float[] txt : TEXTO) {
                        assertFalse("enfeite em cima do texto", cruza(t, txt));
                    }
                }
                // o brilho some na borda: conta so o miolo, onde ainda e visivel
                for (float[] b : c.brilhos) {
                    float cx = (b[0] + b[2]) / 2, cy = (b[1] + b[3]) / 2, r = b[4] * 0.5f;
                    for (float[] txt : TEXTO) {
                        assertFalse("brilho em cima do texto", cruza(new float[] { cx - r, cy - r, cx + r, cy + r }, txt));
                    }
                }
            }
        }
    }

    @Test
    public void tudoDentroDaBordaDoPainel() {
        for (Enfeite e : new Enfeite[] { NATAL, VIRADA }) {
            for (Caixas c : quadros(e)) {
                for (float[] t : c.tracos) {
                    // a borda azul tem 6 px a partir de 8 px da beirada
                    assertTrue(t[0] >= 16 && t[1] >= 16 && t[2] <= Enfeite.W - 16 && t[3] <= Enfeite.H - 16);
                }
                for (float[] b : c.brilhos) {
                    assertTrue(b[0] >= 8 && b[1] >= 8 && b[2] <= Enfeite.W - 8 && b[3] <= Enfeite.H - 8);
                }
            }
        }
    }

    @Test
    public void lampadasNaoEncostamNaSaudacao() {
        // topo das maiusculas da saudacao: ~72% do tamanho acima da linha de base
        float topo = Enfeite.SAUDACAO_Y - 0.72f * Enfeite.SAUDACAO_TAMANHO;
        for (int i = 0; i < Enfeite.lampadas(); i++) {
            float fundo = Enfeite.bulboY(i) + Enfeite.BULBO_RY;
            assertTrue("lampada " + i + " desce ate " + fundo, fundo <= topo - 6);
        }
    }

    @Test
    public void saudacaoCabeEntreOVaralEOTitulo() {
        // o titulo comeca em 190 - 72% de 88; o "g" e o "p" da saudacao descem ~22%
        float tituloTopo = 190 - 0.72f * 88;
        assertTrue(Enfeite.SAUDACAO_Y + 0.22f * Enfeite.SAUDACAO_TAMANHO <= tituloTopo);
    }

    @Test
    public void saudacaoCabeNaLarguraDoPainel() {
        // Fonte do Java (mais larga que a Roboto do Android); so as linguas que ela desenha
        Font f = new Font(Font.SANS_SERIF, Font.PLAIN, Math.round(Enfeite.SAUDACAO_TAMANHO));
        FontRenderContext frc = new FontRenderContext(null, true, true);
        String[] linguas = { "pt", "es", "en", "fr", "de", "it", "nl", "sv", "da", "nb", "fi", "pl", "cs", "hu",
                "el", "tr", "uk", "ru", "id", "ms" };
        for (String l : linguas) {
            for (int periodo = Festas.FESTAS; periodo <= Festas.NATAL; periodo++) {
                String s = Festas.saudacao(periodo, l, "", "");
                if (f.canDisplayUpTo(s) == -1) {
                    double largura = f.getStringBounds(s, frc).getWidth();
                    assertTrue(s + ": " + largura, largura <= 900);
                }
            }
        }
    }

    @Test
    public void tracosNuncaFinosDemaisNoOculos() {
        // a checagem fica em Caixas.linha; aqui so garante que flocos grandes e pequenos passam por ela
        Caixas c = new Caixas();
        Enfeite.floco(c, 100, 100, 12, 0);
        Enfeite.floco(c, 100, 100, 40, 0);
        assertFalse(c.tracos.isEmpty());
    }

    @Test
    public void luzRespiraDevagarEntre70e100PorCento() {
        for (int i = 0; i < Enfeite.lampadas(); i++) {
            for (double t = 0; t < 8; t += 0.05) {
                float l = Enfeite.luz(i, t);
                assertTrue(l >= 0.699f && l <= 1.001f);
                // de um quadro para o outro muda pouco: nada pisca
                assertTrue(Math.abs(Enfeite.luz(i, t + 1.0 / Enfeite.QUADROS_POR_S) - l) < 0.03f);
            }
        }
        // e as lampadas vizinhas nao respiram juntas
        assertTrue(Math.abs(Enfeite.luz(0, 0) - Enfeite.luz(1, 0)) > 0.05f);
    }

    @Test
    public void lampadasIguaisNosDoisArcos() {
        int n = Enfeite.lampadas();
        assertEquals(16, n);
        for (int i = 0; i < n / 2; i++) {
            // o varal e simetrico em torno do meio do painel
            assertEquals(Enfeite.W - Enfeite.lampadaX(i), Enfeite.lampadaX(n - 1 - i), 0.01f);
            assertEquals(Enfeite.bulboY(i), Enfeite.bulboY(n - 1 - i), 0.01f);
        }
    }

    @Test
    public void ondeSoAViradaLuzesQuentesSemCaraDeNatal() {
        assertSame(Enfeite.CORES_VIRADA, Enfeite.doDia(Locale.forLanguageTag("ar-AE"), 12, 31).cores);
        assertSame(Enfeite.CORES_NATAL, Enfeite.doDia(Locale.forLanguageTag("pt-BR"), 12, 31).cores);
    }

    @Test
    public void enfeiteDoDiaPeloPaisEIdioma() {
        Enfeite e = Enfeite.doDia(Locale.forLanguageTag("pt-BR"), 12, 25);
        assertNotNull(e);
        assertEquals("Feliz Natal!", e.saudacao);
        assertTrue(e.neve);
        assertEquals("メリークリスマス！", Enfeite.doDia(Locale.forLanguageTag("ja-JP"), 12, 24).saudacao);
        assertNull(Enfeite.doDia(Locale.forLanguageTag("pt-BR"), 7, 4));
        assertNull(Enfeite.doDia(Locale.forLanguageTag("fa-IR"), 12, 31));
    }

    @Test
    public void saudacaoEDesenhadaUmaVez() {
        Caixas c = new Caixas();
        NATAL.desenhar(c, 0);
        assertEquals(1, c.textos.size());
        assertEquals("Feliz Natal!", c.textos.get(0));
    }
}
