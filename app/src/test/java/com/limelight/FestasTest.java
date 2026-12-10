package com.limelight;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class FestasTest {
    @Test
    public void foraDaEpocaNadaMuda() {
        assertEquals(Festas.NENHUMA, Festas.periodo(12, 14));
        assertEquals(Festas.NENHUMA, Festas.periodo(1, 7));
        assertEquals(Festas.NENHUMA, Festas.periodo(6, 15));
        assertEquals(Festas.NENHUMA, Festas.periodo(11, 30));
        assertNull(Festas.saudacao(Festas.NENHUMA, "pt"));
    }

    @Test
    public void natalVaiDe15A25DeDezembro() {
        assertEquals(Festas.NATAL, Festas.periodo(12, 15));
        assertEquals(Festas.NATAL, Festas.periodo(12, 24));
        assertEquals(Festas.NATAL, Festas.periodo(12, 25));
    }

    @Test
    public void anoNovoVaiDe26DeDezembroA6DeJaneiro() {
        assertEquals(Festas.ANO_NOVO, Festas.periodo(12, 26));
        assertEquals(Festas.ANO_NOVO, Festas.periodo(12, 31));
        assertEquals(Festas.ANO_NOVO, Festas.periodo(1, 1));
        assertEquals(Festas.ANO_NOVO, Festas.periodo(1, 6));
    }

    @Test
    public void saudacaoNoIdiomaDoOculos() {
        assertEquals("Boas festas!", Festas.saudacao(Festas.NATAL, "pt"));
        assertEquals("¡Felices fiestas!", Festas.saudacao(Festas.NATAL, "es"));
        assertEquals("Happy holidays!", Festas.saudacao(Festas.NATAL, "en"));
        assertEquals("Feliz Ano Novo!", Festas.saudacao(Festas.ANO_NOVO, "pt"));
        assertEquals("¡Feliz Año Nuevo!", Festas.saudacao(Festas.ANO_NOVO, "es"));
        // qualquer outro idioma fica em ingles, como o resto do painel
        assertEquals("Happy New Year!", Festas.saudacao(Festas.ANO_NOVO, "ja"));
    }

    @Test
    public void varalFicaNoAltoDoPainel() {
        for (int i = 0; i <= 100; i++) {
            float y = Festas.varalY(i / 100f);
            // abaixo da borda (8 px) e acima da saudacao (topo das letras perto de 70 px),
            // contando a lampada que pende 9 px do fio e tem 8 px de raio
            assertTrue(y >= Festas.VARAL_Y - 0.01f);
            assertTrue(y + 9 + 8 < 72);
        }
    }
}
