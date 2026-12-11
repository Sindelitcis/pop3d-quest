package com.limelight;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

/**
 * Tela sobre uma imagem do Java, para testar o painel e gerar as previas sem o
 * oculos. A letra e a Roboto (a do Android) quando o computador tem; idiomas
 * que ela nao cobre caem numa fonte Noto, como o Android faz.
 */
final class TelaImagem implements Tela {
    final BufferedImage imagem;
    private final Graphics2D g;
    private static final String[] RESERVAS = {"Noto Sans CJK JP", "Noto Sans CJK SC", "Noto Sans CJK TC",
            "Noto Sans CJK KR", "Noto Sans Arabic", "Noto Sans Hebrew", "Noto Sans", "DejaVu Sans"};

    TelaImagem(int w, int h, float escala) {
        imagem = new BufferedImage(Math.round(w * escala), Math.round(h * escala), BufferedImage.TYPE_INT_ARGB);
        g = imagem.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.scale(escala, escala);
    }

    /** Pinta o fundo (para a previa nao ficar transparente fora do painel). */
    void fundo(int cor) {
        g.setColor(new Color(cor, true));
        g.fillRect(-10, -10, 4000, 4000);
    }

    private static Path2D.Float caminho(float[] xy, boolean fechar) {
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
    public void circulo(float x, float y, float raio, int cor) {
        g.setColor(new Color(cor, true));
        g.fill(new Ellipse2D.Float(x - raio, y - raio, 2 * raio, 2 * raio));
    }

    @Override
    public void poligono(float[] xy, int cor) {
        g.setColor(new Color(cor, true));
        g.fill(caminho(xy, true));
    }

    @Override
    public void linha(float[] xy, float largura, int cor) {
        g.setColor(new Color(cor, true));
        g.setStroke(new BasicStroke(largura, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(caminho(xy, false));
    }

    @Override
    public void retangulo(float esq, float topo, float dir, float base, float raio, int cor, float largura) {
        g.setColor(new Color(cor, true));
        RoundRectangle2D.Float r = new RoundRectangle2D.Float(esq, topo, dir - esq, base - topo, 2 * raio, 2 * raio);
        if (largura > 0) {
            g.setStroke(new BasicStroke(largura));
            g.draw(r);
        } else {
            g.fill(r);
        }
    }

    /** O computador tem a Roboto? Sem ela as larguras dos textos nao sao as do oculos. */
    static boolean temRoboto() {
        return "Roboto".equals(new Font("Roboto", Font.PLAIN, 10).getFamily());
    }

    static Font fonte(String s, float tamanho, boolean negrito) {
        int estilo = negrito ? Font.BOLD : Font.PLAIN;
        Font f = new Font("Roboto", estilo, 10);
        if (!"Roboto".equals(f.getFamily()) || f.canDisplayUpTo(s) != -1) {
            for (String nome : RESERVAS) {
                Font r = new Font(nome, estilo, 10);
                if (nome.equals(r.getFamily()) && r.canDisplayUpTo(s) == -1) {
                    f = r;
                    break;
                }
            }
        }
        return f.deriveFont(tamanho);
    }

    @Override
    public void texto(String s, float x, float y, float tamanho, int cor, boolean negrito) {
        Font f = fonte(s, tamanho, negrito);
        g.setFont(f);
        g.setColor(new Color(cor, true));
        float w = (float) f.getStringBounds(s, g.getFontRenderContext()).getWidth();
        g.drawString(s, x - w / 2f, y);
    }

    @Override
    public float larguraTexto(String s, float tamanho, boolean negrito) {
        return (float) fonte(s, tamanho, negrito)
                .getStringBounds(s, new FontRenderContext(null, true, true)).getWidth();
    }
}
