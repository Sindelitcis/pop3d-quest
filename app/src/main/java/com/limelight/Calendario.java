package com.limelight;

import java.util.Arrays;
import java.util.Calendar;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Pop3D: as datas queridas de cada pais ao longo do ano, no painel local
 * ("Procurando o seu PC").
 *
 * Poucas datas por pais, escolhidas pelo costume de cada lugar: as festas que
 * as pessoas de la esperam o ano todo e que se cumprimentam. O fim de ano segue
 * as regras de Festas; aqui ficam as outras. Datas religiosas aparecem so com a
 * saudacao e as cores da festa, sem simbolos sagrados.
 *
 * O pais vem do oculos e a saudacao vem do idioma dele: a lingua local, o
 * portugues e o espanhol (os idiomas do painel) e, no resto, ingles.
 *
 * Datas que seguem a lua (Ano Novo Lunar, Eid, Diwali...) estao em tabelas
 * conferidas de 2026 a 2031; depois disso essas datas so nao aparecem, e o
 * CalendarioTest avisa quando a tabela do ano corrente faltar. Pascoa,
 * Carnaval e Acao de Gracas sao calculados.
 *
 * Java puro (sem Android) para dar para testar em CalendarioTest.
 */
final class Calendario {
    // Ocasioes (o id tambem escolhe o enfeite, em Enfeite)
    static final String FIM_DE_ANO = "fim_de_ano", ANO_NOVO_LUNAR = "ano_novo_lunar", CARNAVAL = "carnaval",
            HOLI = "holi", HANAMI = "hanami", PASCOA = "pascoa", EID_FITR = "eid_fitr", EID_ADHA = "eid_adha",
            FESTA_JUNINA = "festa_junina", DIA_DO_CANADA = "dia_do_canada", QUATRO_DE_JULHO = "quatro_de_julho",
            QUATORZE_DE_JULHO = "quatorze_de_julho", MEIO_DO_OUTONO = "meio_do_outono",
            INDEPENDENCIA_MEXICO = "independencia_mexico", HALLOWEEN = "halloween",
            ACAO_DE_GRACAS = "acao_de_gracas", DIA_DE_MUERTOS = "dia_de_muertos", DIWALI = "diwali",
            CHANUCA = "chanuca";

    /** O que o painel mostra hoje: a ocasiao, a saudacao e o pais (as cores podem mudar com ele). */
    static final class Ocasiao {
        final String id;
        final String saudacao;
        final String pais;
        /** So no fim de ano: neve (ou, onde ela nao e costume, estrelinhas). */
        final boolean neve;

        Ocasiao(String id, String saudacao, String pais, boolean neve) {
            this.id = id;
            this.saudacao = saudacao;
            this.pais = pais;
            this.neve = neve;
        }
    }

    private static Set<String> paises(String... p) {
        return new HashSet<>(Arrays.asList(p));
    }

    // --- Datas que seguem a lua: {ano, mes, dia}, conferidas (veja o PR) ---

    // Ano Novo Lunar (1o dia do 1o mes do calendario chines)
    private static final int[][] DATAS_ANO_NOVO_LUNAR = {
            { 2026, 2, 17 }, { 2027, 2, 6 }, { 2028, 1, 26 }, { 2029, 2, 13 }, { 2030, 2, 3 }, { 2031, 1, 23 } };
    // Festival do Meio do Outono e Chuseok (15o dia do 8o mes)
    private static final int[][] DATAS_MEIO_DO_OUTONO = {
            { 2026, 9, 25 }, { 2027, 9, 15 }, { 2028, 10, 3 }, { 2029, 9, 22 }, { 2030, 9, 12 }, { 2031, 10, 1 } };
    // Eid al-Fitr e Eid al-Adha pelo calendario Umm al-Qura; onde a lua e vista
    // localmente a festa pode cair um dia depois (por isso a janela de 3 dias)
    private static final int[][] DATAS_EID_FITR = {
            { 2026, 3, 20 }, { 2027, 3, 9 }, { 2028, 2, 26 }, { 2029, 2, 14 }, { 2030, 2, 4 }, { 2031, 1, 24 } };
    private static final int[][] DATAS_EID_ADHA = {
            { 2026, 5, 27 }, { 2027, 5, 16 }, { 2028, 5, 5 }, { 2029, 4, 24 }, { 2030, 4, 13 }, { 2031, 4, 2 } };
    // Diwali (dia do Lakshmi Puja, a noite principal)
    private static final int[][] DATAS_DIWALI = {
            { 2026, 11, 8 }, { 2027, 10, 29 }, { 2028, 10, 17 }, { 2029, 11, 5 }, { 2030, 10, 26 }, { 2031, 11, 14 } };
    // Holi (o dia das cores; a fogueira, Holika Dahan, e na vespera)
    private static final int[][] DATAS_HOLI = {
            { 2026, 3, 4 }, { 2027, 3, 23 }, { 2028, 3, 11 }, { 2029, 3, 1 }, { 2030, 3, 20 }, { 2031, 3, 10 } };
    // Chanuca: primeiro dia (a primeira vela e acesa na noite anterior)
    private static final int[][] DATAS_CHANUCA = {
            { 2026, 12, 5 }, { 2027, 12, 25 }, { 2028, 12, 13 }, { 2029, 12, 2 }, { 2030, 12, 21 }, { 2031, 12, 10 } };

    // --- Onde cada festa e costume ---

    private static final Set<String> ANO_NOVO_LUNAR_PAISES = paises(
            "CN", "TW", "HK", "MO", "SG", "MY", "KR", "VN", "ID");
    private static final Set<String> MEIO_DO_OUTONO_PAISES = paises(
            "CN", "TW", "HK", "MO", "SG", "MY", "KR", "VN");
    // Maioria muculmana (e onde o Eid e feriado nacional)
    private static final Set<String> EID_PAISES = paises(
            "SA", "AE", "BH", "KW", "OM", "QA", "YE", "IQ", "JO", "SY", "PS", "EG", "LY", "SD", "DZ", "MA",
            "TN", "MR", "SO", "DJ", "KM", "TR", "AZ", "KZ", "KG", "UZ", "TJ", "TM", "IR", "AF", "PK", "BD",
            "MV", "ID", "MY", "BN", "SN", "ML", "NE", "GN", "GM");
    private static final Set<String> DIWALI_PAISES = paises(
            "IN", "NP", "LK", "SG", "MY", "MU", "FJ", "TT", "GY", "SR");
    private static final Set<String> HOLI_PAISES = paises("IN", "NP");
    // Pascoa no calendario ocidental, onde e feriado e costume da maioria
    private static final Set<String> PASCOA_PAISES = paises(
            "BR", "AR", "CL", "CO", "PE", "VE", "EC", "BO", "PY", "UY", "MX", "GT", "HN", "SV", "NI", "CR",
            "PA", "CU", "DO", "PR", "US", "CA", "PT", "ES", "FR", "IT", "DE", "AT", "CH", "BE", "NL", "LU",
            "IE", "GB", "PL", "CZ", "SK", "HU", "HR", "SI", "LT", "LV", "MT", "DK", "NO", "SE", "FI", "IS",
            "AU", "NZ", "PH", "ZA");
    // ... e no calendario ortodoxo
    private static final Set<String> PASCOA_ORTODOXA_PAISES = paises(
            "RU", "UA", "BY", "RS", "ME", "MK", "GR", "CY", "RO", "BG", "GE", "MD");

    private Calendario() {
    }

    /** Dias desde 1/1/1970 (calendario gregoriano), para comparar datas. */
    static int dias(int ano, int mes, int dia) {
        int a = mes <= 2 ? ano - 1 : ano;
        int era = Math.floorDiv(a, 400);
        int anoDaEra = a - era * 400;
        int diaDoAno = (153 * (mes + (mes > 2 ? -3 : 9)) + 2) / 5 + dia - 1;
        int diaDaEra = anoDaEra * 365 + anoDaEra / 4 - anoDaEra / 100 + diaDoAno;
        return era * 146097 + diaDaEra - 719468;
    }

    /** Domingo de Pascoa (algoritmo de Meeus/Jones/Butcher), em dias(). */
    static int pascoa(int ano) {
        int a = ano % 19, b = ano / 100, c = ano % 100, d = b / 4, e = b % 4;
        int f = (b + 8) / 25, g = (b - f + 1) / 3, h = (19 * a + b - d - g + 15) % 30;
        int i = c / 4, k = c % 4, l = (32 + 2 * e + 2 * i - h - k) % 7;
        int m = (a + 11 * h + 22 * l) / 451;
        int mes = (h + l - 7 * m + 114) / 31, dia = (h + l - 7 * m + 114) % 31 + 1;
        return dias(ano, mes, dia);
    }

    /** Domingo de Pascoa ortodoxa (Meeus, calendario juliano + 13 dias, vale de 1900 a 2099). */
    static int pascoaOrtodoxa(int ano) {
        int a = ano % 4, b = ano % 7, c = ano % 19;
        int d = (19 * c + 15) % 30, e = (2 * a + 4 * b - d + 34) % 7;
        int mes = (d + e + 114) / 31, dia = (d + e + 114) % 31 + 1;
        return dias(ano, mes, dia) + 13;
    }

    /** n-esimo dia da semana (0 domingo ... 6 sabado) do mes, em dias(). */
    static int enesimo(int ano, int mes, int diaDaSemana, int n) {
        int primeiro = dias(ano, mes, 1);
        int semana = Math.floorMod(primeiro + 4, 7); // 1/1/1970 foi quinta
        return primeiro + Math.floorMod(diaDaSemana - semana, 7) + 7 * (n - 1);
    }

    /** hoje esta de (data + antes) a (data + depois), para a data da tabela no ano de hoje? */
    private static boolean naJanela(int hoje, int ano, int[][] tabela, int antes, int depois) {
        for (int[] t : tabela) {
            if (Math.abs(t[0] - ano) <= 1) {
                int d = dias(t[0], t[1], t[2]);
                if (hoje >= d + antes && hoje <= d + depois) {
                    return true;
                }
            }
        }
        return false;
    }

    /** A tabela tem a data deste ano? (para o teste que avisa quando ela acabar) */
    static boolean tabelasCobrem(int ano) {
        for (int[][] t : new int[][][] { DATAS_ANO_NOVO_LUNAR, DATAS_MEIO_DO_OUTONO, DATAS_EID_FITR,
                DATAS_EID_ADHA, DATAS_DIWALI, DATAS_HOLI, DATAS_CHANUCA }) {
            boolean tem = false;
            for (int[] d : t) {
                tem |= d[0] == ano;
            }
            if (!tem) {
                return false;
            }
        }
        return true;
    }

    private static boolean entre(int mes, int dia, int mes0, int dia0, int mes1, int dia1) {
        int x = mes * 100 + dia;
        return x >= mes0 * 100 + dia0 && x <= mes1 * 100 + dia1;
    }

    /**
     * Qual ocasiao cai hoje no pais (duas letras; vazio se o oculos nao informa),
     * ou null. Quando duas caem juntas, vale a festa da maioria do lugar.
     */
    static String qual(String pais, int ano, int mes, int dia) {
        int hoje = dias(ano, mes, dia);
        // Em Israel o Chanuca vem antes da virada do ano (as vezes coincidem)
        if ("IL".equals(pais) && naJanela(hoje, ano, DATAS_CHANUCA, -1, 7)) {
            return CHANUCA;
        }
        if (Festas.periodo(pais, mes, dia) != Festas.NENHUMA) {
            return FIM_DE_ANO;
        }
        // Na Malasia e na Indonesia o Eid vem antes do Ano Novo Lunar (em 2031 coincidem)
        if (EID_PAISES.contains(pais)) {
            if (naJanela(hoje, ano, DATAS_EID_FITR, 0, 2)) {
                return EID_FITR;
            }
            if (naJanela(hoje, ano, DATAS_EID_ADHA, 0, 2)) {
                return EID_ADHA;
            }
        }
        // Ano Novo Lunar: da vespera ao 3o dia
        if (ANO_NOVO_LUNAR_PAISES.contains(pais) && naJanela(hoje, ano, DATAS_ANO_NOVO_LUNAR, -1, 3)) {
            return ANO_NOVO_LUNAR;
        }
        if (MEIO_DO_OUTONO_PAISES.contains(pais) && naJanela(hoje, ano, DATAS_MEIO_DO_OUTONO, -1, 1)) {
            return MEIO_DO_OUTONO;
        }
        if (HOLI_PAISES.contains(pais) && naJanela(hoje, ano, DATAS_HOLI, -1, 0)) {
            return HOLI;
        }
        if (DIWALI_PAISES.contains(pais) && naJanela(hoje, ano, DATAS_DIWALI, -1, 1)) {
            return DIWALI;
        }
        // Carnaval: de sabado a terca (a Quarta de Cinzas ja e o fim)
        int p = pascoa(ano);
        if ("BR".equals(pais) && hoje >= p - 50 && hoje <= p - 47) {
            return CARNAVAL;
        }
        // Pascoa: sabado, domingo e segunda (a sexta e dia de recolhimento)
        if (PASCOA_PAISES.contains(pais) && hoje >= p - 1 && hoje <= p + 1) {
            return PASCOA;
        }
        int po = pascoaOrtodoxa(ano);
        if (PASCOA_ORTODOXA_PAISES.contains(pais) && hoje >= po - 1 && hoje <= po + 1) {
            return PASCOA;
        }
        switch (pais) {
            case "JP":
                // Hanami: a florada das cerejeiras em Toquio, Osaka e Kyoto
                return entre(mes, dia, 3, 25, 4, 7) ? HANAMI : null;
            case "BR":
            case "PT":
                // Santo Antonio (13), Sao Joao (24) e Sao Pedro (29)
                return entre(mes, dia, 6, 12, 6, 29) ? FESTA_JUNINA : null;
            case "CA":
                if (entre(mes, dia, 6, 30, 7, 1)) {
                    return DIA_DO_CANADA;
                }
                // Acao de Gracas no Canada: segunda-feira do 2o fim de semana de outubro
                int segunda = enesimo(ano, 10, 1, 2);
                if (hoje >= segunda - 2 && hoje <= segunda) {
                    return ACAO_DE_GRACAS;
                }
                return entre(mes, dia, 10, 25, 10, 31) ? HALLOWEEN : null;
            case "US":
                if (entre(mes, dia, 7, 2, 7, 4)) {
                    return QUATRO_DE_JULHO;
                }
                if (entre(mes, dia, 10, 25, 10, 31)) {
                    return HALLOWEEN;
                }
                // Acao de Gracas: a semana ate a 4a quinta-feira de novembro
                int quinta = enesimo(ano, 11, 4, 4);
                return hoje >= quinta - 3 && hoje <= quinta ? ACAO_DE_GRACAS : null;
            case "IE":
                return entre(mes, dia, 10, 25, 10, 31) ? HALLOWEEN : null;
            case "FR":
                return entre(mes, dia, 7, 13, 7, 14) ? QUATORZE_DE_JULHO : null;
            case "MX":
                // O Grito na noite do 15 e o feriado no 16
                if (entre(mes, dia, 9, 15, 9, 16)) {
                    return INDEPENDENCIA_MEXICO;
                }
                return entre(mes, dia, 10, 31, 11, 2) ? DIA_DE_MUERTOS : null;
            default:
                return null;
        }
    }

    /** O que mostrar hoje no oculos, ou null (dia comum ou enfeites desligados). */
    static Ocasiao hoje() {
        if (!Festas.LIGADO) {
            return null;
        }
        Calendar c = Calendar.getInstance();
        Locale l = Locale.getDefault();
        return ocasiao(Festas.pais(l), l.getLanguage(), l.getScript(), c.get(Calendar.YEAR),
                c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));
    }

    static Ocasiao ocasiao(String pais, String lingua, String escrita, int ano, int mes, int dia) {
        String id = qual(pais, ano, mes, dia);
        if (id == null) {
            return null;
        }
        if (FIM_DE_ANO.equals(id)) {
            return new Ocasiao(id, Festas.saudacao(Festas.periodo(pais, mes, dia), lingua, pais, escrita), pais,
                    Festas.neve(pais));
        }
        return new Ocasiao(id, saudacao(id, lingua, pais, escrita), pais, false);
    }

    /** Codigos antigos que o Java ainda devolve em alguns aparelhos. */
    static String lingua(String l) {
        switch (l) {
            case "iw":
                return "he";
            case "in":
                return "id";
            default:
                return l;
        }
    }

    /**
     * Saudacao de cada ocasiao no idioma do oculos. Idiomas sem a frase ficam em
     * ingles, como o resto do painel.
     */
    static String saudacao(String id, String lingua, String pais, String escrita) {
        String l = lingua(lingua);
        // Frances: espaco fino antes do "!", menos no Quebec
        String fr = "CA".equals(pais) ? "!" : " !";
        boolean tradicional = Festas.chinesTradicional(pais, escrita);
        switch (id) {
            case ANO_NOVO_LUNAR:
                switch (l) {
                    case "zh":
                        // Na China continental, "Chunjie"; em Taiwan e Hong Kong, "xinnian kuaile"
                        return tradicional ? "新年快樂！" : "CN".equals(pais) ? "新春快乐！" : "新年快乐！";
                    case "ko":
                        return "새해 복 많이 받으세요!";
                    case "vi":
                        return "Chúc mừng năm mới!";
                    case "ms":
                        return "Selamat Tahun Baru Cina!";
                    case "id":
                        return "Selamat Tahun Baru Imlek!";
                    case "pt":
                        return "Feliz Ano Novo Lunar!";
                    case "es":
                        return "¡Feliz Año Nuevo Lunar!";
                    default:
                        // Em Singapura e na Malasia o nome de todo dia e "Chinese New Year"
                        return "SG".equals(pais) || "MY".equals(pais)
                                ? "Happy Chinese New Year!" : "Happy Lunar New Year!";
                }
            case CARNAVAL:
                return por(l, "Bom Carnaval!", "¡Feliz Carnaval!", "Happy Carnival!");
            case HOLI:
                return por(l, "Feliz Holi!", "¡Feliz Holi!", "Happy Holi!");
            case HANAMI:
                // Nao ha um cumprimento de hanami: uma frase calma sobre a estacao
                if ("ja".equals(l)) {
                    return "桜の季節ですね";
                }
                return por(l, "Época das cerejeiras", "Temporada de cerezos", "Cherry blossom season");
            case PASCOA:
                switch (l) {
                    case "fr":
                        return "Joyeuses Pâques" + fr;
                    case "de":
                        return "Frohe Ostern!";
                    case "it":
                        return "Buona Pasqua!";
                    case "nl":
                        return "Vrolijk Pasen!";
                    case "sv":
                        return "Glad påsk!";
                    case "hu":
                        return "Kellemes húsvéti ünnepeket!";
                    case "uk":
                        return "З Великоднем!";
                    case "ru":
                        return "С Пасхой!";
                    default:
                        return por(l, "Feliz Páscoa!", "¡Felices Pascuas!", "Happy Easter!");
                }
            case EID_FITR:
            case EID_ADHA: {
                boolean fitr = EID_FITR.equals(id);
                switch (l) {
                    case "ar":
                        return "عيد مبارك!";
                    case "tr":
                        return "İyi bayramlar!";
                    case "id":
                        return fitr ? "Selamat Hari Raya Idul Fitri!" : "Selamat Hari Raya Idul Adha!";
                    case "ms":
                        return fitr ? "Selamat Hari Raya Aidilfitri!" : "Selamat Hari Raya Aidiladha!";
                    case "ru":
                        // Asia Central e Azerbaijao
                        return fitr ? "С праздником Ураза-байрам!" : "С праздником Курбан-байрам!";
                    case "fr":
                        // Magrebe e Africa Ocidental
                        return "Aïd Moubarak" + fr;
                    case "es":
                        return "¡Eid Mubarak!";
                    default:
                        return "Eid Mubarak!";
                }
            }
            case FESTA_JUNINA:
                if ("PT".equals(pais)) {
                    return por(l, "Bons Santos Populares!", "¡Felices Santos Populares!", "Happy Santos Populares!");
                }
                return por(l, "Boa festa junina!", "¡Feliz Festa Junina!", "Happy Festa Junina!");
            case DIA_DO_CANADA:
                return "fr".equals(l) ? "Bonne fête du Canada" + fr
                        : por(l, "Feliz Dia do Canadá!", "¡Feliz Día de Canadá!", "Happy Canada Day!");
            case QUATRO_DE_JULHO:
                return por(l, "Feliz 4 de Julho!", "¡Feliz 4 de julio!", "Happy Fourth of July!");
            case QUATORZE_DE_JULHO:
                return "fr".equals(l) ? "Bonne fête nationale" + fr
                        : por(l, "Feliz 14 de Julho!", "¡Feliz 14 de julio!", "Happy Bastille Day!");
            case MEIO_DO_OUTONO:
                switch (l) {
                    case "zh":
                        return tradicional ? "中秋節快樂！" : "中秋节快乐！";
                    case "ko":
                        return "풍성한 한가위 보내세요!";
                    case "vi":
                        return "Tết Trung thu vui vẻ!";
                    default:
                        if ("KR".equals(pais)) {
                            return por(l, "Feliz Chuseok!", "¡Feliz Chuseok!", "Happy Chuseok!");
                        }
                        return por(l, "Feliz Festival da Lua!", "¡Feliz Festival de la Luna!",
                                "Happy Mid-Autumn Festival!");
                }
            case INDEPENDENCIA_MEXICO:
                return "¡Viva México!";
            case HALLOWEEN:
                return "fr".equals(l) ? "Joyeuse Halloween" + fr
                        : por(l, "Feliz Halloween!", "¡Feliz Halloween!", "Happy Halloween!");
            case ACAO_DE_GRACAS:
                return "fr".equals(l) ? "Joyeuse Action de grâce" + fr
                        : por(l, "Feliz Dia de Ação de Graças!", "¡Feliz Día de Acción de Gracias!",
                                "Happy Thanksgiving!");
            case DIA_DE_MUERTOS:
                // O nome fica em espanhol em qualquer idioma, como no resto do mundo
                return por(l, "Feliz Día de Muertos!", "¡Feliz Día de Muertos!", "Happy Día de Muertos!");
            case DIWALI:
                if ("ms".equals(l)) {
                    return "Selamat Hari Deepavali!";
                }
                if ("SG".equals(pais) || "MY".equals(pais)) {
                    // Em Singapura e na Malasia a festa se chama Deepavali
                    return por(l, "Feliz Deepavali!", "¡Feliz Deepavali!", "Happy Deepavali!");
                }
                if ("NP".equals(pais)) {
                    // No Nepal, Tihar
                    return por(l, "Feliz Tihar!", "¡Feliz Tihar!", "Happy Tihar!");
                }
                return por(l, "Feliz Diwali!", "¡Feliz Diwali!", "Happy Diwali!");
            case CHANUCA:
                switch (l) {
                    case "he":
                        return "חג חנוכה שמח!";
                    case "ru":
                        return "С Ханукой!";
                    default:
                        return por(l, "Feliz Chanucá!", "¡Feliz Janucá!", "Happy Hanukkah!");
                }
            default:
                return null;
        }
    }

    private static String por(String lingua, String pt, String es, String en) {
        return "pt".equals(lingua) ? pt : "es".equals(lingua) ? es : en;
    }
}
