package com.limelight;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Pop3D: datas e saudacoes do enfeite de fim de ano do painel local
 * ("Procurando o seu PC"). O desenho fica em Enfeite.
 *
 * O Pop3D e usado no mundo todo, entao as datas vem do pais do oculos e a
 * saudacao vem do idioma dele, seguindo o costume de cada lugar:
 * - na maioria dos paises: "boas festas" de 15 a 30 de dezembro, "feliz Natal"
 *   na vespera e no dia de Natal (24 e 25), "feliz ano novo" de 31 de dezembro
 *   a 6 de janeiro, com neve e luzes (a neve e enfeite de fim de ano ate onde e
 *   verao, como no Brasil). Onde o Natal existe mas nao e a festa da maioria
 *   (India, Indonesia, Tailandia...), "boas festas" segue no 24 e no 25;
 *   Nas Filipinas, onde a epoca de Natal e a maior do ano, "feliz Natal" vale
 *   de 1 a 30 de dezembro;
 * - onde o Ano Novo e a grande festa do inverno (Russia, Turquia, Asia
 *   Central...): "feliz ano novo que vem" em dezembro e "feliz ano novo" ate 8
 *   de janeiro; nos paises ortodoxos, "feliz Natal" em 7 de janeiro;
 * - onde o Natal nao faz parte do calendario: so a virada, de 31/12 a 2/1,
 *   com luzes e estrelinhas no lugar da neve;
 * - onde nem a virada e costume: nada.
 * A data e a do proprio oculos, entao o enfeite some sozinho.
 *
 * Java puro (sem Android) para dar para testar em FestasTest.
 */
final class Festas {
    /** Liga/desliga geral: false tira o enfeite sem mexer em mais nada. */
    static final boolean LIGADO = true;

    /** O que mostrar no dia. */
    static final int NENHUMA = 0, FESTAS = 1, VESPERA = 2, ANO_NOVO = 3, NATAL = 4;

    /** Como cada pais passa o fim de ano. */
    static final int PADRAO = 0, ANO_NOVO_PRINCIPAL = 1, SO_VIRADA = 2, SEM_ENFEITE = 3;

    private static Set<String> paises(String... p) {
        return new HashSet<>(Arrays.asList(p));
    }

    // Ano Novo e a festa principal do inverno (e o Natal, quando ha, e o ortodoxo de 7/1)
    private static final Set<String> ANO_NOVO_PRINCIPAL_PAISES = paises(
            "RU", "BY", "KZ", "KG", "UZ", "TJ", "TM", "AZ", "AM", "MN", "TR");
    // Natal em 25/12 nao e feriado nem costume; a virada do ano e lembrada
    private static final Set<String> SO_VIRADA_PAISES = paises(
            "SA", "AE", "BH", "KW", "OM", "QA", "YE", "EG", "LY", "DZ", "MA", "TN", "MR",
            "SD", "SO", "PK", "BD", "MV", "BN", "IL", "CN");
    // Nem o Natal de 25/12 nem a virada de 1/1 sao costume
    private static final Set<String> SEM_ENFEITE_PAISES = paises("IR", "AF", "ET");
    // Natal ortodoxo em 7/1: a saudacao fica ate o dia 8
    private static final Set<String> NATAL_EM_JANEIRO = paises(
            "RU", "BY", "KZ", "KG", "RS", "ME", "MK", "GE");
    // ... e onde a maioria e ortodoxa, "feliz Natal" no proprio dia 7
    private static final Set<String> NATAL_ORTODOXO = paises("RU", "BY", "RS", "ME", "MK", "GE");
    // O Natal de 25/12 existe (as vezes e feriado), mas nao e a festa da maioria:
    // "boas festas" cabe, "feliz Natal" para todo mundo nao
    private static final Set<String> NATAL_DE_POUCOS = paises(
            "IN", "ID", "MY", "LK", "NP", "BT", "TH", "KH", "LA", "MM");
    // Natal como a grande festa do ano, o mes inteiro (nas Filipinas a epoca de
    // Natal comeca em setembro): "feliz Natal" de 1 a 30 de dezembro
    private static final Set<String> NATAL_O_MES_TODO = paises("PH");

    private Festas() {
    }

    static int tipo(String pais) {
        if (ANO_NOVO_PRINCIPAL_PAISES.contains(pais)) {
            return ANO_NOVO_PRINCIPAL;
        }
        if (SO_VIRADA_PAISES.contains(pais)) {
            return SO_VIRADA;
        }
        if (SEM_ENFEITE_PAISES.contains(pais)) {
            return SEM_ENFEITE;
        }
        return PADRAO;
    }

    /** pais em duas letras maiusculas (vazio se o oculos nao informa); mes de 1 a 12. */
    static int periodo(String pais, int mes, int dia) {
        int tipo = tipo(pais);
        int fimJaneiro = NATAL_EM_JANEIRO.contains(pais) ? 8 : 6;
        switch (tipo) {
            case SEM_ENFEITE:
                return NENHUMA;
            case SO_VIRADA:
                if (mes == 12 && dia == 31) {
                    return VESPERA;
                }
                return mes == 1 && dia <= 2 ? ANO_NOVO : NENHUMA;
            case ANO_NOVO_PRINCIPAL:
                if (mes == 12 && dia >= 15) {
                    return VESPERA;
                }
                break;
            default:
                if (mes == 12 && dia <= 30 && NATAL_O_MES_TODO.contains(pais)) {
                    return NATAL;
                }
                if (mes == 12 && (dia == 24 || dia == 25) && !NATAL_DE_POUCOS.contains(pais)) {
                    return NATAL;
                }
                if (mes == 12 && dia == 31) {
                    return VESPERA;
                }
                if (mes == 12 && dia >= 15) {
                    return FESTAS;
                }
                break;
        }
        if (mes == 1 && dia == 7 && NATAL_ORTODOXO.contains(pais)) {
            return NATAL;
        }
        return mes == 1 && dia <= fimJaneiro ? ANO_NOVO : NENHUMA;
    }

    /** Pais do oculos; sem pais, quem usa portugues quase sempre esta no Brasil. */
    static String pais(Locale l) {
        String p = l.getCountry();
        if (p.isEmpty() && "pt".equals(l.getLanguage())) {
            return "BR";
        }
        return p;
    }

    /**
     * Neve onde ela faz parte do enfeite de fim de ano, inclusive onde e verao
     * (Papai Noel e neve no Brasil). Onde so a virada e lembrada, estrelinhas.
     */
    static boolean neve(String pais) {
        return tipo(pais) != SO_VIRADA;
    }

    /**
     * Saudacao no idioma do oculos. Idiomas fora da lista ficam em ingles, como
     * o resto do painel. escrita e o script do Locale ("Hans"/"Hant"), para o chines.
     */
    static String saudacao(int periodo, String lingua, String pais, String escrita) {
        if (periodo == NENHUMA) {
            return null;
        }
        // 0 boas festas, 1 vespera do ano novo, 2 ano novo, 3 Natal
        int i = periodo - FESTAS;
        switch (lingua) {
            case "pt":
                return new String[] {"Boas festas!", "Feliz Ano Novo!", "Feliz Ano Novo!", "Feliz Natal!"}[i];
            case "es":
                return new String[] {"¡Felices fiestas!", "¡Feliz Año Nuevo!", "¡Feliz Año Nuevo!",
                        "¡Feliz Navidad!"}[i];
            case "fr": {
                // Na Franca, espaco fino antes do "!"; no Quebec, sem espaco
                String e = "CA".equals(pais) ? "!" : "\u202f!";
                return new String[] {"Joyeuses fêtes" + e, "Bonne fin d’année" + e, "Bonne année" + e,
                        "Joyeux Noël" + e}[i];
            }
            case "de":
                // no dia 31, o "bom escorregao" para o ano novo
                return new String[] {"Frohe Feiertage!", "Guten Rutsch ins neue Jahr!", "Frohes neues Jahr!",
                        "Frohe Weihnachten!"}[i];
            case "it":
                // no dia 31, "bom fim e bom comeco"
                return new String[] {"Buone feste!", "Buona fine e buon principio!", "Buon anno!",
                        "Buon Natale!"}[i];
            case "nl":
                return new String[] {"Fijne feestdagen!", "Fijne jaarwisseling!", "Gelukkig nieuwjaar!",
                        "Fijne kerstdagen!"}[i];
            case "sv":
                return new String[] {"God jul och gott nytt år!", "Gott nytt år!", "Gott nytt år!",
                        "God jul!"}[i];
            case "da":
                return new String[] {"God jul og godt nytår!", "Godt nytår!", "Godt nytår!", "Glædelig jul!"}[i];
            case "nb":
            case "no":
            case "nn":
                return new String[] {"God jul og godt nyttår!", "Godt nyttår!", "Godt nyttår!", "God jul!"}[i];
            case "fi":
                return new String[] {"Hyvää joulunaikaa!", "Hyvää uutta vuotta!", "Hyvää uutta vuotta!",
                        "Hyvää joulua!"}[i];
            case "pl":
                return new String[] {"Wesołych Świąt!", "Szczęśliwego Nowego Roku!", "Szczęśliwego Nowego Roku!",
                        "Wesołych Świąt!"}[i];
            case "cs":
                return new String[] {"Krásné svátky!", "Šťastný nový rok!", "Šťastný nový rok!",
                        "Veselé Vánoce!"}[i];
            case "hu":
                return new String[] {"Kellemes ünnepeket!", "Boldog új évet!", "Boldog új évet!",
                        "Boldog karácsonyt!"}[i];
            case "el":
                return new String[] {"Καλές γιορτές!", "Καλή χρονιά!", "Καλή χρονιά!", "Καλά Χριστούγεννα!"}[i];
            case "tr":
                // na Turquia, a festa e o Ano Novo; "Mutlu yillar" serve antes e depois da virada
                return new String[] {"Mutlu yıllar!", "Mutlu yıllar!", "Mutlu yıllar!", "Mutlu Noeller!"}[i];
            case "uk":
                // "prydeshnim" e o ucraniano de hoje para "o que vem" (no lugar de "nastupaiuchym")
                return new String[] {"Щасливих свят!", "З прийдешнім Новим роком!", "З Новим роком!",
                        "З Різдвом Христовим!"}[i];
            case "ru":
                return new String[] {"С наступающими праздниками!", "С наступающим Новым годом!",
                        "С Новым годом!", "С Рождеством!"}[i];
            case "id":
            case "in": // codigo antigo do indonesio no Java
                return new String[] {"Selamat berlibur!", "Selamat Tahun Baru!", "Selamat Tahun Baru!",
                        "Selamat Natal!"}[i];
            case "ms":
                return new String[] {"Selamat bercuti!", "Selamat Tahun Baru!", "Selamat Tahun Baru!",
                        "Selamat Hari Natal!"}[i];
            case "ar":
                // Sem "!": no meio de texto da esquerda para a direita ele iria para o lado errado
                return new String[] {"أعياد سعيدة", "كل عام وأنتم بخير", "كل عام وأنتم بخير", "ميلاد مجيد"}[i];
            case "ja":
                // "Yoi otoshi o" ate 31/12; "akemashite omedetou" so depois da virada
                return new String[] {"良いお年をお迎えください", "良いお年をお迎えください", "あけましておめでとうございます",
                        "メリークリスマス！"}[i];
            case "ko":
                return new String[] {"즐거운 연말 보내세요!", "새해 복 많이 받으세요!", "새해 복 많이 받으세요!",
                        "메리 크리스마스!"}[i];
            case "zh":
                if (chinesTradicional(pais, escrita)) {
                    return new String[] {"佳節愉快！", "新年快樂！", "新年快樂！", "聖誕快樂！"}[i];
                }
                // Na China continental, 1/1 e o "Yuandan"; "xinnian" lembra o Ano Novo chines
                String novo = "CN".equals(pais) ? "元旦快乐！" : "新年快乐！";
                return new String[] {"节日快乐！", novo, novo, "圣诞快乐！"}[i];
            default:
                // Ingles: "Happy holidays" e dos EUA e do Canada; no resto, "Season's greetings"
                String festas = "US".equals(pais) || "CA".equals(pais)
                        ? "Happy holidays!" : "Season’s greetings!";
                return new String[] {festas, "Happy New Year!", "Happy New Year!", "Merry Christmas!"}[i];
        }
    }

    static boolean chinesTradicional(String pais, String escrita) {
        if ("Hant".equals(escrita)) {
            return true;
        }
        if ("Hans".equals(escrita)) {
            return false;
        }
        return "TW".equals(pais) || "HK".equals(pais) || "MO".equals(pais);
    }
}
