package com.limelight;

import org.junit.Test;

import java.util.Locale;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class FestasTest {
    @Test
    public void foraDaEpocaNadaMuda() {
        assertEquals(Festas.NENHUMA, Festas.periodo("BR", 12, 14));
        assertEquals(Festas.NENHUMA, Festas.periodo("BR", 1, 7));
        assertEquals(Festas.NENHUMA, Festas.periodo("US", 6, 15));
        assertNull(Festas.saudacao(Festas.NENHUMA, "pt", "BR", ""));
    }

    @Test
    public void naMaioriaDosPaisesBoasFestasNatalEAnoNovo() {
        assertEquals(Festas.FESTAS, Festas.periodo("BR", 12, 15));
        assertEquals(Festas.FESTAS, Festas.periodo("BR", 12, 23));
        // a ceia e na noite do 24: "Feliz Natal" no 24 e no 25
        assertEquals(Festas.NATAL, Festas.periodo("BR", 12, 24));
        assertEquals(Festas.NATAL, Festas.periodo("US", 12, 25));
        assertEquals(Festas.FESTAS, Festas.periodo("PT", 12, 26));
        assertEquals(Festas.FESTAS, Festas.periodo("MX", 12, 30));
        // a virada: "Feliz Ano Novo" ja no 31
        assertEquals(Festas.VESPERA, Festas.periodo("BR", 12, 31));
        assertEquals("Feliz Ano Novo!", Festas.saudacao(Festas.VESPERA, "pt", "BR", ""));
        assertEquals(Festas.ANO_NOVO, Festas.periodo("BR", 1, 1));
        assertEquals(Festas.ANO_NOVO, Festas.periodo("FR", 1, 6));
        assertEquals(Festas.NENHUMA, Festas.periodo("FR", 1, 7));
        // sem pais informado vale a regra geral
        assertEquals(Festas.FESTAS, Festas.periodo("", 12, 20));
    }

    @Test
    public void nasFilipinasEFelizNatalODezembroInteiro() {
        assertEquals(Festas.NATAL, Festas.periodo("PH", 12, 1));
        assertEquals(Festas.NATAL, Festas.periodo("PH", 12, 30));
        assertEquals(Festas.VESPERA, Festas.periodo("PH", 12, 31));
        assertEquals(Festas.ANO_NOVO, Festas.periodo("PH", 1, 6));
        assertEquals("Merry Christmas!", Festas.saudacao(Festas.NATAL, "en", "PH", ""));
        // nos outros paises dezembro so comeca no dia 15
        assertEquals(Festas.NENHUMA, Festas.periodo("US", 12, 1));
    }

    @Test
    public void japaoECoreia() {
        // Japao: Natal popular em 24 e 25; "yoi otoshi o" ate a virada; "akemashite" so a partir de 1/1
        assertEquals("メリークリスマス！", Festas.saudacao(Festas.periodo("JP", 12, 24), "ja", "JP", ""));
        assertEquals("良いお年をお迎えください", Festas.saudacao(Festas.periodo("JP", 12, 28), "ja", "JP", ""));
        assertEquals("良いお年をお迎えください", Festas.saudacao(Festas.periodo("JP", 12, 31), "ja", "JP", ""));
        assertEquals("あけましておめでとうございます", Festas.saudacao(Festas.periodo("JP", 1, 1), "ja", "JP", ""));
        // Coreia: Natal e feriado
        assertEquals("메리 크리스마스!", Festas.saudacao(Festas.periodo("KR", 12, 25), "ko", "KR", ""));
        assertEquals("새해 복 많이 받으세요!", Festas.saudacao(Festas.periodo("KR", 1, 1), "ko", "KR", ""));
    }

    @Test
    public void ondeONatalNaoEDaMaioriaBoasFestasNoLugarDeFelizNatal() {
        assertEquals(Festas.FESTAS, Festas.periodo("IN", 12, 25));
        assertEquals(Festas.FESTAS, Festas.periodo("ID", 12, 24));
        assertEquals(Festas.VESPERA, Festas.periodo("TH", 12, 31));
    }

    @Test
    public void ondeOAnoNovoEAFestaPrincipalDezembroJaEDeAnoNovo() {
        assertEquals(Festas.VESPERA, Festas.periodo("RU", 12, 20));
        // o Natal ortodoxo e em 7 de janeiro, nao em 25 de dezembro
        assertEquals(Festas.VESPERA, Festas.periodo("RU", 12, 25));
        assertEquals(Festas.VESPERA, Festas.periodo("TR", 12, 31));
        assertEquals(Festas.ANO_NOVO, Festas.periodo("RU", 1, 1));
    }

    @Test
    public void natalOrtodoxoEm7DeJaneiroEstendeAteODia8() {
        assertEquals(Festas.NATAL, Festas.periodo("RU", 1, 7));
        assertEquals(Festas.NATAL, Festas.periodo("RS", 1, 7));
        assertEquals("С Рождеством!", Festas.saudacao(Festas.NATAL, "ru", "RU", ""));
        // no Cazaquistao o 7/1 e feriado, mas a maioria nao e ortodoxa
        assertEquals(Festas.ANO_NOVO, Festas.periodo("KZ", 1, 7));
        assertEquals(Festas.ANO_NOVO, Festas.periodo("RS", 1, 8));
        assertEquals(Festas.NENHUMA, Festas.periodo("RS", 1, 9));
        // a Ucrania passou o Natal para 25/12
        assertEquals(Festas.NENHUMA, Festas.periodo("UA", 1, 7));
    }

    @Test
    public void ondeONatalNaoECostumeSoAVirada() {
        assertEquals(Festas.NENHUMA, Festas.periodo("AE", 12, 25));
        assertEquals(Festas.NENHUMA, Festas.periodo("IL", 12, 24));
        assertEquals(Festas.VESPERA, Festas.periodo("AE", 12, 31));
        assertEquals(Festas.ANO_NOVO, Festas.periodo("CN", 1, 1));
        assertEquals(Festas.ANO_NOVO, Festas.periodo("IL", 1, 2));
        assertEquals(Festas.NENHUMA, Festas.periodo("IL", 1, 3));
    }

    @Test
    public void ondeNemAViradaECostumeNada() {
        assertEquals(Festas.NENHUMA, Festas.periodo("IR", 12, 31));
        assertEquals(Festas.NENHUMA, Festas.periodo("IR", 1, 1));
        assertEquals(Festas.NENHUMA, Festas.periodo("ET", 1, 1));
    }

    @Test
    public void neveEPeloCostumeNaoPeloClima() {
        // Papai Noel e neve no verao do Brasil e da Australia
        assertTrue(Festas.neve("BR"));
        assertTrue(Festas.neve("AU"));
        assertTrue(Festas.neve("RU"));
        // onde so a virada e lembrada, estrelinhas
        assertFalse(Festas.neve("AE"));
        assertFalse(Festas.neve("CN"));
    }

    @Test
    public void semPaisPortuguesEBrasil() {
        assertEquals("BR", Festas.pais(Locale.forLanguageTag("pt")));
        assertEquals("PT", Festas.pais(Locale.forLanguageTag("pt-PT")));
        assertEquals("", Festas.pais(Locale.forLanguageTag("en")));
    }

    @Test
    public void saudacaoNeutraSemPresumirNatal() {
        assertEquals("Boas festas!", Festas.saudacao(Festas.FESTAS, "pt", "BR", ""));
        assertEquals("¡Felices fiestas!", Festas.saudacao(Festas.FESTAS, "es", "MX", ""));
        assertEquals("Happy holidays!", Festas.saudacao(Festas.FESTAS, "en", "US", ""));
        assertEquals("Season’s greetings!", Festas.saudacao(Festas.FESTAS, "en", "GB", ""));
        assertEquals("Frohe Feiertage!", Festas.saudacao(Festas.FESTAS, "de", "DE", ""));
    }

    @Test
    public void natalNasPalavrasDeCadaLugar() {
        assertEquals("Feliz Natal!", Festas.saudacao(Festas.NATAL, "pt", "BR", ""));
        assertEquals("¡Feliz Navidad!", Festas.saudacao(Festas.NATAL, "es", "AR", ""));
        assertEquals("Merry Christmas!", Festas.saudacao(Festas.NATAL, "en", "GB", ""));
        assertEquals("Frohe Weihnachten!", Festas.saudacao(Festas.NATAL, "de", "DE", ""));
        assertEquals("Joyeux Noël\u202f!", Festas.saudacao(Festas.NATAL, "fr", "FR", ""));
        assertEquals("God jul!", Festas.saudacao(Festas.NATAL, "sv", "SE", ""));
        assertEquals("圣诞快乐！", Festas.saudacao(Festas.NATAL, "zh", "SG", ""));
        assertEquals("聖誕快樂！", Festas.saudacao(Festas.NATAL, "zh", "TW", ""));
    }

    @Test
    public void anoNovoNasPalavrasDeCadaLugar() {
        assertEquals("Feliz Ano Novo!", Festas.saudacao(Festas.ANO_NOVO, "pt", "BR", ""));
        assertEquals("Frohes neues Jahr!", Festas.saudacao(Festas.ANO_NOVO, "de", "AT", ""));
        assertEquals("Guten Rutsch ins neue Jahr!", Festas.saudacao(Festas.VESPERA, "de", "DE", ""));
        assertEquals("Buona fine e buon principio!", Festas.saudacao(Festas.VESPERA, "it", "IT", ""));
        assertEquals("Buon anno!", Festas.saudacao(Festas.ANO_NOVO, "it", "IT", ""));
        // ucraniano de hoje: "pryideshnim", nao o russismo "nastupaiuchym"
        assertEquals("З прийдешнім Новим роком!", Festas.saudacao(Festas.VESPERA, "uk", "UA", ""));
        assertEquals("С Новым годом!",
                Festas.saudacao(Festas.ANO_NOVO, "ru", "RU", ""));
        // japones: "akemashite omedetou" so depois da virada
        assertEquals("良いお年をお迎えください", Festas.saudacao(Festas.FESTAS, "ja", "JP", ""));
        assertEquals("良いお年をお迎えください", Festas.saudacao(Festas.VESPERA, "ja", "JP", ""));
        assertTrue(Festas.saudacao(Festas.ANO_NOVO, "ja", "JP", "").startsWith("あけまして"));
        // idioma fora da lista: ingles, como o resto do painel
        assertEquals("Happy New Year!", Festas.saudacao(Festas.ANO_NOVO, "he", "IL", ""));
        assertEquals("Happy New Year!", Festas.saudacao(Festas.ANO_NOVO, "th", "TH", ""));
    }

    @Test
    public void francesComEspacoFinoMenosNoQuebec() {
        assertEquals("Bonne année !", Festas.saudacao(Festas.ANO_NOVO, "fr", "FR", ""));
        assertEquals("Bonne année!", Festas.saudacao(Festas.ANO_NOVO, "fr", "CA", ""));
    }

    @Test
    public void chinesSimplificadoETradicional() {
        assertEquals("元旦快乐！", Festas.saudacao(Festas.ANO_NOVO, "zh", "CN", ""));
        assertEquals("新年快乐！", Festas.saudacao(Festas.ANO_NOVO, "zh", "SG", "Hans"));
        assertEquals("新年快樂！", Festas.saudacao(Festas.ANO_NOVO, "zh", "TW", ""));
        assertEquals("佳節愉快！", Festas.saudacao(Festas.FESTAS, "zh", "HK", ""));
    }

    @Test
    public void nordicosEOutrosIdiomasDaEuropa() {
        assertEquals("God jul och gott nytt år!", Festas.saudacao(Festas.FESTAS, "sv", "SE", ""));
        assertEquals("Glædelig jul!", Festas.saudacao(Festas.NATAL, "da", "DK", ""));
        // noruegues chega como "nb" (bokmal), "nn" (nynorsk) ou o antigo "no"
        assertEquals("Godt nyttår!", Festas.saudacao(Festas.ANO_NOVO, "nb", "NO", ""));
        assertEquals("Godt nyttår!", Festas.saudacao(Festas.ANO_NOVO, "no", "NO", ""));
        assertEquals("Hyvää joulua!", Festas.saudacao(Festas.NATAL, "fi", "FI", ""));
        assertEquals("Wesołych Świąt!", Festas.saudacao(Festas.NATAL, "pl", "PL", ""));
        assertEquals("Veselé Vánoce!", Festas.saudacao(Festas.NATAL, "cs", "CZ", ""));
        assertEquals("Καλή χρονιά!", Festas.saudacao(Festas.ANO_NOVO, "el", "GR", ""));
        assertEquals("Mutlu yıllar!", Festas.saudacao(Festas.VESPERA, "tr", "TR", ""));
    }

    @Test
    public void arabeSemExclamacaoQueIriaParaOLadoErrado() {
        for (int periodo = Festas.FESTAS; periodo <= Festas.NATAL; periodo++) {
            String s = Festas.saudacao(periodo, "ar", "AE", "");
            assertTrue(s, !s.contains("!"));
        }
        assertEquals("كل عام وأنتم بخير", Festas.saudacao(Festas.ANO_NOVO, "ar", "AE", ""));
    }

    @Test
    public void indonesioPeloCodigoNovoEPeloAntigo() {
        assertEquals("Selamat Tahun Baru!", Festas.saudacao(Festas.ANO_NOVO, "id", "ID", ""));
        assertEquals("Selamat Tahun Baru!", Festas.saudacao(Festas.ANO_NOVO, "in", "ID", ""));
    }

    @Test
    public void todaSaudacaoCabeNoPainel() {
        String[] linguas = {"pt", "es", "en", "fr", "de", "it", "nl", "sv", "da", "nb", "no", "nn", "fi", "pl",
                "cs", "hu", "el", "tr", "uk", "ru", "id", "in", "ms", "ar", "ja", "ko", "zh"};
        for (String l : linguas) {
            for (int periodo = Festas.FESTAS; periodo <= Festas.NATAL; periodo++) {
                String s = Festas.saudacao(periodo, l, "", "");
                assertTrue(l, s != null && !s.isEmpty() && s.length() <= 30);
            }
        }
    }
}
