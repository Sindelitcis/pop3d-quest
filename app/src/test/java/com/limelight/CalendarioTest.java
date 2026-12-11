package com.limelight;

import org.junit.Test;

import java.util.Calendar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class CalendarioTest {
    private static String q(String pais, int ano, int mes, int dia) {
        return Calendario.qual(pais, ano, mes, dia);
    }

    private static String s(String pais, String lingua, int ano, int mes, int dia) {
        return Calendario.ocasiao(pais, lingua, "", ano, mes, dia).saudacao;
    }

    @Test
    public void asTabelasCobremOAnoCorrente() {
        // Quando falhar: acrescente o ano nas tabelas de Calendario (datas da lua)
        int ano = Calendar.getInstance().get(Calendar.YEAR);
        assertTrue("faltam as datas de " + ano + " em Calendario", Calendario.tabelasCobrem(ano));
        assertTrue(Calendario.tabelasCobrem(2031));
    }

    @Test
    public void pascoaECarnavalCalculados() {
        assertEquals(Calendario.dias(2027, 3, 28), Calendario.pascoa(2027));
        assertEquals(Calendario.dias(2028, 4, 16), Calendario.pascoa(2028));
        assertEquals(Calendario.dias(2029, 4, 1), Calendario.pascoa(2029));
        assertEquals(Calendario.dias(2030, 4, 21), Calendario.pascoa(2030));
        assertEquals(Calendario.dias(2031, 4, 13), Calendario.pascoa(2031));
        assertEquals(Calendario.dias(2027, 5, 2), Calendario.pascoaOrtodoxa(2027));
        assertEquals(Calendario.dias(2028, 4, 16), Calendario.pascoaOrtodoxa(2028));
        assertEquals(Calendario.dias(2029, 4, 8), Calendario.pascoaOrtodoxa(2029));
        assertEquals(Calendario.dias(2030, 4, 28), Calendario.pascoaOrtodoxa(2030));
        // Carnaval 2027: sabado 6 a terca 9 de fevereiro; quarta de cinzas ja nao
        assertNull(q("BR", 2027, 2, 5));
        assertEquals(Calendario.CARNAVAL, q("BR", 2027, 2, 6));
        assertEquals(Calendario.CARNAVAL, q("BR", 2027, 2, 9));
        assertNull(q("BR", 2027, 2, 10));
        // Carnaval so no Brasil
        assertNull(q("US", 2027, 2, 8));
        assertEquals("Bom Carnaval!", s("BR", "pt", 2027, 2, 8));
    }

    @Test
    public void pascoaDeSabadoASegunda() {
        assertNull(q("BR", 2027, 3, 26));
        assertEquals(Calendario.PASCOA, q("BR", 2027, 3, 27));
        assertEquals(Calendario.PASCOA, q("DE", 2027, 3, 29));
        assertNull(q("DE", 2027, 3, 30));
        assertEquals("Feliz Páscoa!", s("BR", "pt", 2027, 3, 28));
        assertEquals("Frohe Ostern!", s("DE", "de", 2027, 3, 28));
        assertEquals("Joyeuses Pâques !", s("FR", "fr", 2027, 3, 28));
        // Ortodoxa: na Ucrania e 2/5/2027, nao 28/3
        assertNull(q("UA", 2027, 3, 28));
        assertEquals(Calendario.PASCOA, q("UA", 2027, 5, 2));
        assertEquals("З Великоднем!", s("UA", "uk", 2027, 5, 2));
        // Onde a Pascoa nao e costume, nada
        assertNull(q("JP", 2028, 4, 16));
        assertNull(q("CN", 2027, 3, 28));
    }

    @Test
    public void anoNovoLunarEMeioDoOutono() {
        // 6/2/2027: da vespera ao 3o dia
        assertNull(q("CN", 2027, 2, 4));
        assertEquals(Calendario.ANO_NOVO_LUNAR, q("CN", 2027, 2, 5));
        assertEquals(Calendario.ANO_NOVO_LUNAR, q("KR", 2027, 2, 9));
        assertNull(q("CN", 2027, 2, 10));
        assertNull(q("JP", 2027, 2, 6));
        assertEquals(Calendario.ANO_NOVO_LUNAR, q("CN", 2028, 1, 26));
        assertEquals("新春快乐！", s("CN", "zh", 2027, 2, 6));
        assertEquals("新年快樂！", Calendario.ocasiao("TW", "zh", "Hant", 2027, 2, 6).saudacao);
        assertEquals("새해 복 많이 받으세요!", s("KR", "ko", 2027, 2, 6));
        // Meio do Outono / Chuseok 15/9/2027
        assertEquals(Calendario.MEIO_DO_OUTONO, q("KR", 2027, 9, 15));
        assertEquals(Calendario.MEIO_DO_OUTONO, q("TW", 2027, 9, 16));
        assertNull(q("TW", 2027, 9, 17));
        assertEquals("풍성한 한가위 보내세요!", s("KR", "ko", 2027, 9, 15));
    }

    @Test
    public void eidHoliDiwaliChanuca() {
        assertEquals(Calendario.EID_FITR, q("SA", 2027, 3, 9));
        assertEquals(Calendario.EID_FITR, q("SA", 2027, 3, 11));
        assertNull(q("SA", 2027, 3, 12));
        assertEquals(Calendario.EID_ADHA, q("TR", 2027, 5, 16));
        assertEquals("عيد مبارك!", s("SA", "ar", 2027, 3, 9));
        assertEquals("İyi bayramlar!", s("TR", "tr", 2027, 5, 16));
        assertEquals("Selamat Hari Raya Idul Fitri!", s("ID", "id", 2027, 3, 9));
        // Holi 23/3/2027 (e a vespera)
        assertEquals(Calendario.HOLI, q("IN", 2027, 3, 22));
        assertEquals(Calendario.HOLI, q("IN", 2027, 3, 23));
        assertNull(q("IN", 2027, 3, 24));
        // Diwali 29/10/2027
        assertEquals(Calendario.DIWALI, q("IN", 2027, 10, 28));
        assertEquals(Calendario.DIWALI, q("SG", 2027, 10, 30));
        assertEquals("Happy Deepavali!", s("SG", "en", 2027, 10, 29));
        assertEquals("Happy Tihar!", s("NP", "en", 2027, 10, 29));
        // Chanuca 2027: 24/12 a 1/1, e em Israel vem antes do fim de ano
        assertEquals(Calendario.CHANUCA, q("IL", 2027, 12, 27));
        assertEquals(Calendario.CHANUCA, q("IL", 2028, 1, 1));
        assertEquals("חג חנוכה שמח!", s("IL", "he", 2027, 12, 27));
        // aparelhos antigos informam hebraico como "iw"
        assertEquals("חג חנוכה שמח!", s("IL", "iw", 2027, 12, 27));
    }

    @Test
    public void quandoDuasCaemJuntasValeAFestaDaMaioria() {
        // 2031: Eid al-Fitr 24/1 e Ano Novo Lunar 23/1
        assertEquals(Calendario.EID_FITR, q("MY", 2031, 1, 24));
        assertEquals(Calendario.EID_FITR, q("ID", 2031, 1, 25));
        assertEquals(Calendario.ANO_NOVO_LUNAR, q("MY", 2031, 1, 23));
        assertEquals(Calendario.ANO_NOVO_LUNAR, q("SG", 2031, 1, 24));
        // Natal ganha das outras no resto do mundo
        assertEquals(Calendario.FIM_DE_ANO, q("US", 2027, 12, 27));
        assertEquals("Feliz Natal!", s("BR", "pt", 2027, 12, 25));
        // aparelhos antigos informam indonesio como "in"
        assertEquals("Selamat Hari Raya Idul Fitri!", s("ID", "in", 2031, 1, 24));
    }

    @Test
    public void datasDeCadaPais() {
        assertEquals(Calendario.FESTA_JUNINA, q("BR", 2027, 6, 24));
        assertNull(q("BR", 2027, 6, 30));
        assertEquals("Boa festa junina!", s("BR", "pt", 2027, 6, 24));
        assertEquals("Bons Santos Populares!", s("PT", "pt", 2027, 6, 13));
        assertEquals(Calendario.HANAMI, q("JP", 2027, 4, 1));
        assertNull(q("JP", 2027, 4, 8));
        assertEquals(Calendario.QUATRO_DE_JULHO, q("US", 2027, 7, 4));
        assertEquals(Calendario.QUATORZE_DE_JULHO, q("FR", 2027, 7, 14));
        assertEquals("Bonne fête nationale !", s("FR", "fr", 2027, 7, 14));
        // No Canada frances, sem o espaco fino
        assertEquals(Calendario.DIA_DO_CANADA, q("CA", 2027, 7, 1));
        assertEquals("Bonne fête du Canada!", s("CA", "fr", 2027, 7, 1));
        assertEquals(Calendario.INDEPENDENCIA_MEXICO, q("MX", 2027, 9, 16));
        assertEquals("¡Viva México!", s("MX", "es", 2027, 9, 16));
        assertEquals(Calendario.DIA_DE_MUERTOS, q("MX", 2027, 11, 1));
        assertEquals(Calendario.HALLOWEEN, q("US", 2027, 10, 31));
        assertEquals(Calendario.HALLOWEEN, q("IE", 2027, 10, 31));
        assertNull(q("BR", 2027, 10, 31));
        // Dia comum
        assertNull(q("BR", 2027, 8, 10));
        assertNull(q("", 2027, 8, 10));
    }

    @Test
    public void acaoDeGracas() {
        // EUA: 4a quinta de novembro (25/11/2027, 23/11/2028) e os 3 dias antes
        assertEquals(Calendario.dias(2027, 11, 25), Calendario.enesimo(2027, 11, 4, 4));
        assertEquals(Calendario.dias(2028, 11, 23), Calendario.enesimo(2028, 11, 4, 4));
        assertEquals(Calendario.ACAO_DE_GRACAS, q("US", 2027, 11, 22));
        assertEquals(Calendario.ACAO_DE_GRACAS, q("US", 2027, 11, 25));
        assertNull(q("US", 2027, 11, 26));
        assertEquals("Happy Thanksgiving!", s("US", "en", 2027, 11, 25));
        // Canada: 2a segunda de outubro (11/10/2027), do sabado a segunda
        assertEquals(Calendario.dias(2027, 10, 11), Calendario.enesimo(2027, 10, 1, 2));
        assertNull(q("CA", 2027, 10, 8));
        assertEquals(Calendario.ACAO_DE_GRACAS, q("CA", 2027, 10, 9));
        assertEquals(Calendario.ACAO_DE_GRACAS, q("CA", 2027, 10, 11));
    }
}
