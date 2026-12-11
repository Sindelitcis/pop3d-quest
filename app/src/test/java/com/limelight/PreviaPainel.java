package com.limelight;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

/**
 * Gera previas do painel local em cada ocasiao do Calendario, com o mesmo
 * codigo que desenha no oculos. Uso (depois de compilar main e test):
 *   java -cp ... com.limelight.PreviaPainel pasta-de-saida
 * Cria uma imagem por ocasiao e uma folha com todas (previas.png).
 */
final class PreviaPainel {
    /** {pais, idioma, escrita, ano, mes, dia, legenda} */
    static final String[][] CASOS = {
            {"BR", "pt", "", "2027", "2", "7", "Brasil, Carnaval (6 a 9/2/2027)"},
            {"BR", "pt", "", "2027", "3", "28", "Brasil, Páscoa (27 a 29/3/2027)"},
            {"BR", "pt", "", "2027", "6", "24", "Brasil, festa junina (12 a 29/6)"},
            {"BR", "pt", "", "2027", "12", "20", "Brasil, fim de ano (do PR de festas)"},
            {"PT", "pt", "", "2027", "6", "13", "Portugal, Santos Populares (12 a 29/6)"},
            {"MX", "es", "", "2027", "9", "16", "México, Independência (15 e 16/9)"},
            {"MX", "es", "", "2027", "11", "1", "México, Día de Muertos (31/10 a 2/11)"},
            {"US", "en", "", "2027", "7", "4", "EUA, 4 de Julho (2 a 4/7)"},
            {"US", "en", "", "2027", "10", "31", "EUA, Halloween (25 a 31/10)"},
            {"US", "en", "", "2027", "11", "25", "EUA, Ação de Graças (22 a 25/11/2027)"},
            {"CA", "fr", "", "2027", "7", "1", "Canadá em francês, Dia do Canadá (30/6 e 1/7)"},
            {"FR", "fr", "", "2027", "7", "14", "França, 14 de Julho (13 e 14/7)"},
            {"DE", "de", "", "2027", "3", "28", "Alemanha, Páscoa"},
            {"UA", "uk", "", "2027", "5", "2", "Ucrânia, Páscoa ortodoxa (1 a 3/5/2027)"},
            {"JP", "ja", "", "2027", "4", "1", "Japão, hanami (25/3 a 7/4)"},
            {"CN", "zh", "Hans", "2027", "2", "6", "China, Ano Novo Lunar (5 a 9/2/2027)"},
            {"KR", "ko", "", "2027", "9", "15", "Coreia, Chuseok (14 a 16/9/2027)"},
            {"TW", "zh", "Hant", "2027", "9", "15", "Taiwan, Festival do Meio do Outono"},
            {"SA", "ar", "", "2027", "3", "9", "Arábia Saudita, Eid al-Fitr (9 a 11/3/2027)"},
            {"TR", "tr", "", "2027", "5", "16", "Turquia, Eid al-Adha (16 a 18/5/2027)"},
            {"ID", "id", "", "2027", "3", "10", "Indonésia, Idul Fitri"},
            {"IN", "en", "", "2027", "10", "29", "Índia, Diwali (28 a 30/10/2027)"},
            {"IN", "en", "", "2027", "3", "23", "Índia, Holi (22 e 23/3/2027)"},
            {"IL", "he", "", "2027", "12", "27", "Israel, Chanucá (24/12/2027 a 1/1/2028)"},
    };

    public static void main(String[] args) throws IOException {
        File pasta = new File(args.length > 0 ? args[0] : "previas");
        pasta.mkdirs();
        float escala = 0.5f;
        int cw = Math.round(PainelLocal.W * escala), ch = Math.round(PainelLocal.H * escala), leg = 34, colunas = 3;
        int linhas = (CASOS.length + colunas - 1) / colunas;
        BufferedImage folha = new BufferedImage(colunas * (cw + 20) + 20, linhas * (ch + leg + 20) + 20,
                BufferedImage.TYPE_INT_RGB);
        Graphics2D g = folha.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(new Color(0x1E2530));
        g.fillRect(0, 0, folha.getWidth(), folha.getHeight());
        for (int i = 0; i < CASOS.length; i++) {
            String[] c = CASOS[i];
            BufferedImage img = desenhar(c, 1f);
            ImageIO.write(img, "png", new File(pasta, String.format("%02d-%s-%s.png", i + 1,
                    c[0].toLowerCase(), Calendario.qual(c[0], Integer.parseInt(c[3]), Integer.parseInt(c[4]),
                            Integer.parseInt(c[5])))));
            int x = 20 + (i % colunas) * (cw + 20), y = 20 + (i / colunas) * (ch + leg + 20);
            g.setColor(new Color(0xC9D4EA));
            g.setFont(TelaImagem.fonte(c[6], 19f, false));
            g.drawString(c[6], x + 6, y + 22);
            g.drawImage(desenhar(c, escala), x, y + leg, null);
        }
        ImageIO.write(folha, "png", new File(pasta, "previas.png"));
    }

    static BufferedImage desenhar(String[] c, float escala) {
        TelaImagem t = new TelaImagem(PainelLocal.W, PainelLocal.H, escala);
        t.fundo(0xFF1E2530);
        Calendario.Ocasiao o = Calendario.ocasiao(c[0], c[1], c[2], Integer.parseInt(c[3]),
                Integer.parseInt(c[4]), Integer.parseInt(c[5]));
        if (o == null) {
            throw new IllegalStateException("sem ocasiao: " + c[6]);
        }
        PainelLocal.desenhar(t, c[1], PainelLocal.AVISO_GATILHO, o);
        return t.imagem;
    }

    private PreviaPainel() {
    }
}
