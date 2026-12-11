package com.limelight;

import org.junit.BeforeClass;
import org.junit.Test;

import java.awt.image.BufferedImage;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Desenha cada enfeite das previas (PreviaPainel.CASOS) e confere que ele
 * fica dentro do painel (fora dele o oculos mostraria pontos soltos no ar),
 * nao pisa na borda azul e, onde a Roboto esta instalada (as larguras do
 * oculos), deixa pelo menos 12px de folga em volta dos textos.
 */
public class EnfeiteTest {
    @BeforeClass
    public static void semTela() {
        System.setProperty("java.awt.headless", "true");
    }

    private static BufferedImage painel(String lingua, Calendario.Ocasiao o) {
        TelaImagem t = new TelaImagem(PainelLocal.W, PainelLocal.H, 1f);
        PainelLocal.desenhar(t, lingua, PainelLocal.AVISO_GATILHO, o);
        return t.imagem;
    }

    /** O pixel fica todo por dentro da borda azul (traco de 6px sobre o retangulo 8..W-8, raio 48)? */
    private static boolean dentro(int x, int y) {
        float esq = 11, topo = 11, dir = PainelLocal.W - 11, base = PainelLocal.H - 11, r = 45;
        if (x < esq || x + 1 > dir || y < topo || y + 1 > base) {
            return false;
        }
        float px = x + 0.5f, py = y + 0.5f;
        float cx = Math.max(esq + r, Math.min(dir - r, px)), cy = Math.max(topo + r, Math.min(base - r, py));
        return (px - cx) * (px - cx) + (py - cy) * (py - cy) <= r * r;
    }

    @Test
    public void cadaEnfeiteFicaDentroDoPainelEForaDosTextos() {
        TelaImagem medida = new TelaImagem(10, 10, 1f);
        boolean roboto = TelaImagem.temRoboto();
        float[][] linhas = { {190, 88, 1}, {280, 46, 0}, {370, 44, 1}, {438, 44, 1}, {518, 36, 0}, {578, 44, 1} };
        for (String[] c : PreviaPainel.CASOS) {
            Calendario.Ocasiao o = Calendario.ocasiao(c[0], c[1], c[2], Integer.parseInt(c[3]),
                    Integer.parseInt(c[4]), Integer.parseInt(c[5]));
            assertNotNull(c[6], o);
            assertNotNull(c[6], o.saudacao);
            BufferedImage sem = painel(c[1], null), com = painel(c[1], o);
            String[] t = PainelLocal.textos(c[1]);
            String[] textos = { t[0], t[1], t[3], t[6], t[2], "pop3d.quest" };
            int mudou = 0;
            for (int y = 0; y < PainelLocal.H; y++) {
                for (int x = 0; x < PainelLocal.W; x++) {
                    if (sem.getRGB(x, y) == com.getRGB(x, y)) {
                        continue;
                    }
                    mudou++;
                    assertTrue(c[6] + ": enfeite fora do painel em " + x + "," + y, dentro(x, y));
                    for (int i = 0; roboto && i < linhas.length; i++) {
                        float tam = linhas[i][1];
                        float meia = medida.larguraTexto(textos[i], tam, linhas[i][2] > 0) / 2 + 12;
                        boolean naLinha = y > linhas[i][0] - tam * 0.78f && y < linhas[i][0] + tam * 0.22f
                                && Math.abs(x - PainelLocal.W / 2f) < meia;
                        assertTrue(c[6] + ": enfeite sobre o texto \"" + textos[i] + "\" em " + x + "," + y,
                                !naLinha);
                    }
                }
            }
            assertTrue(c[6] + ": nada desenhado", mudou > 2000);
        }
    }

    @Test
    public void diaComumFicaIgualAoPainelDeSempre() {
        assertEquals(null, Calendario.ocasiao("BR", "pt", "", 2027, 8, 10));
        BufferedImage a = painel("pt", null), b = painel("pt", Calendario.ocasiao("BR", "pt", "", 2027, 8, 10));
        for (int y = 0; y < PainelLocal.H; y += 3) {
            for (int x = 0; x < PainelLocal.W; x += 3) {
                assertEquals(a.getRGB(x, y), b.getRGB(x, y));
            }
        }
    }
}
