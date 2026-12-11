package com.limelight;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.font.TextAttribute;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Collections;
import java.util.Locale;

import javax.imageio.ImageIO;

/**
 * Previas do painel "Procurando o seu PC" com o enfeite, desenhadas em Java2D
 * pelo mesmo codigo do app (Enfeite). Fica fora do Gradle porque o Android nao
 * tem Java2D; roda com o Java do computador, da raiz do repositorio:
 *
 *   javac -encoding UTF-8 -d build/previa app/src/main/java/com/limelight/Festas.java \
 *       app/src/main/java/com/limelight/Enfeite.java tools/previa-enfeite/PreviaEnfeite.java
 *   java -cp build/previa com.limelight.PreviaEnfeite build/previa/png quadros
 *
 * Gera uma imagem por exemplo (pais, idioma, dia) e, com "quadros", tambem os
 * quadros de 15 s da animacao do primeiro exemplo. As letras usam a fonte do
 * computador: Roboto (a do Android), se estiver instalada.
 */
public final class PreviaEnfeite {

    private static final class TelaJava2D implements Enfeite.Tela {
        private final Graphics2D g;

        TelaJava2D(Graphics2D g) {
            this.g = g;
        }

        private static Path2D caminho(float[] xy, boolean fechar) {
            Path2D.Float p = new Path2D.Float();
            p.moveTo(xy[0], xy[1]);
            for (int i = 2; i + 1 < xy.length; i += 2) {
                p.lineTo(xy[i], xy[i + 1]);
            }
            if (fechar) {
                p.closePath();
            }
            return p;
        }

        @Override
        public void linha(float[] xy, float espessura, int cor) {
            g.setColor(new Color(cor, true));
            g.setStroke(new BasicStroke(espessura, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(caminho(xy, false));
        }

        @Override
        public void forma(float[] xy, int cor) {
            g.setColor(new Color(cor, true));
            g.fill(caminho(xy, true));
        }

        @Override
        public void brilho(float x, float y, float raio, int cor) {
            g.setPaint(new RadialGradientPaint(x, y, raio, new float[] { 0f, 1f },
                    new Color[] { new Color(cor, true), new Color(cor & 0x00FFFFFF, true) }));
            g.fill(new java.awt.geom.Ellipse2D.Float(x - raio, y - raio, 2 * raio, 2 * raio));
        }

        @Override
        public void texto(String s, float x, float y, float tamanho, int cor) {
            Font f = fonte(s, "Roboto Medium", Font.PLAIN, tamanho)
                    .deriveFont(Collections.singletonMap(TextAttribute.TRACKING, 0.02f));
            centrado(g, s, f, x, y, cor);
        }
    }

    private static Font fonte(String s, String nome, int estilo, float tamanho) {
        Font f = new Font(nome, estilo, Math.round(tamanho)).deriveFont(tamanho);
        if (f.canDisplayUpTo(s) == -1) {
            return f;
        }
        for (String outra : new String[] { "Noto Sans CJK JP", "DejaVu Sans" }) {
            Font o = new Font(outra, estilo, Math.round(tamanho)).deriveFont(tamanho);
            if (o.canDisplayUpTo(s) == -1) {
                return o;
            }
        }
        return f;
    }

    private static void centrado(Graphics2D g, String s, Font f, float x, float y, int cor) {
        g.setFont(f);
        g.setColor(new Color(cor, true));
        FontMetrics m = g.getFontMetrics();
        g.drawString(s, x - m.stringWidth(s) / 2f, y);
    }

    /** O painel inteiro, como em EstudioActivity.desenharPainelLocal (aviso 0: aperte o gatilho). */
    static BufferedImage painel(Locale local, Enfeite e, double t, int aviso) {
        int w = (int) Enfeite.W, h = (int) Enfeite.H;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        // fundo da cena, so para a previa
        g.setColor(new Color(0xFF0B0F17));
        g.fillRect(0, 0, w, h);
        RoundRectangle2D r = new RoundRectangle2D.Float(8, 8, w - 16, h - 16, 96, 96);
        g.setColor(new Color(0xEE141C2B, true));
        g.fill(r);
        g.setStroke(new BasicStroke(6));
        g.setColor(new Color(0xFF4F8CFF));
        g.draw(r);
        if (e != null) {
            e.desenhar(new TelaJava2D(g), t);
        }
        String lingua = local.getLanguage();
        String[] txt = "pt".equals(lingua)
                ? new String[] {"Procurando o seu PC…", "Abra o Pop3D no computador (mesmo Wi-Fi)",
                                "Ainda não tem? Baixe grátis em:",
                                "Aperte o gatilho para abrir o Pop3D no PC",
                                "Abrindo o Pop3D no PC… aguarde",
                                "O PC não respondeu: ligue o PC e abra o Pop3D nele",
                                "Botão A: ver uma demonstração em 3D"}
                : "es".equals(lingua)
                ? new String[] {"Buscando tu PC…", "Abre Pop3D en la computadora (misma Wi-Fi)",
                                "¿Aún no lo tienes? Descárgalo gratis en:",
                                "Aprieta el gatillo para abrir Pop3D en la PC",
                                "Abriendo Pop3D en la PC… espera",
                                "La PC no respondió: enciéndela y abre Pop3D en ella",
                                "Botón A: ver una demostración en 3D"}
                : new String[] {"Looking for your PC…", "Open Pop3D on your computer (same Wi-Fi)",
                                "Don't have it yet? Get it free at:",
                                "Press the trigger to open Pop3D on your PC",
                                "Opening Pop3D on your PC… please wait",
                                "Your PC didn't answer: turn it on and open Pop3D there",
                                "Button A: watch a 3D demo"};
        float cx = w / 2f;
        centrado(g, txt[0], fonte(txt[0], "Roboto", Font.BOLD, 88), cx, 190, 0xFFFFFFFF);
        centrado(g, txt[1], fonte(txt[1], "Roboto", Font.PLAIN, 46), cx, 280, 0xFFC9D4EA);
        int corAviso = aviso == 2 ? 0xFFFFB86B : (aviso == 1 ? 0xFF7DE3A8 : 0xFFFFFFFF);
        centrado(g, txt[3 + aviso], fonte(txt[3 + aviso], "Roboto", Font.BOLD, 44), cx, 370, corAviso);
        centrado(g, txt[6], fonte(txt[6], "Roboto", Font.BOLD, 44), cx, 438, 0xFF7DE3A8);
        centrado(g, txt[2], fonte(txt[2], "Roboto", Font.PLAIN, 36), cx, 518, 0xFF8E9AB5);
        centrado(g, "pop3d.quest", fonte("pop3d.quest", "Roboto", Font.BOLD, 44), cx, 578, 0xFF7FB0FF);
        g.dispose();
        return img;
    }

    public static void main(String[] args) throws Exception {
        File pasta = new File(args.length > 0 ? args[0] : "previas");
        pasta.mkdirs();
        // {idioma, pais, mes, dia, aviso}
        Object[][] exemplos = {
                { "pt", "BR", 12, 25, 0 },
                { "pt", "BR", 12, 18, 2 },
                { "pt", "BR", 12, 31, 0 },
                { "es", "MX", 12, 24, 2 },
                { "en", "US", 12, 20, 2 },
                { "en", "GB", 1, 1, 0 },
                { "de", "DE", 12, 31, 0 },
                { "fr", "FR", 12, 24, 0 },
                { "it", "IT", 12, 31, 0 },
                { "ja", "JP", 12, 28, 0 },
                { "ja", "JP", 1, 2, 0 },
                { "ko", "KR", 12, 25, 0 },
                { "zh", "TW", 12, 25, 0 },
                { "ru", "RU", 12, 30, 0 },
                { "en", "AE", 12, 31, 0 },
                { "ar", "SA", 1, 1, 0 },
        };
        for (Object[] x : exemplos) {
            Locale local = Locale.forLanguageTag(x[0] + "-" + x[1]);
            Enfeite e = Enfeite.doDia(local, (Integer) x[2], (Integer) x[3]);
            String nome = String.format("painel-%s-%s-%02d-%02d.png", x[1], x[0], x[3], x[2]);
            ImageIO.write(painel(local, e, 1.3, (Integer) x[4]), "png", new File(pasta, nome));
        }
        if (args.length > 1 && "quadros".equals(args[1])) {
            Locale local = Locale.forLanguageTag("pt-BR");
            Enfeite e = Enfeite.doDia(local, 12, 25);
            // 15 s a 10 quadros/s: tres ciclos das luzes e 1/6 de volta dos flocos (que
            // tem seis bracos), entao a animacao emenda sem pulo quando repete
            int n = 150;
            for (int i = 0; i < n; i++) {
                ImageIO.write(painel(local, e, i / 10.0, 0), "png",
                        new File(pasta, String.format("quadro-%03d.png", i)));
            }
        }
    }
}
