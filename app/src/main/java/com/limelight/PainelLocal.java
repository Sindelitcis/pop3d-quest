package com.limelight;

/**
 * Pop3D: o painel "Procurando o seu PC", que o oculos mostra enquanto o PC
 * nao conecta. Desenhado numa Tela para o mesmo codigo servir ao oculos
 * (EstudioActivity) e as previas (PreviaPainel, em src/test).
 */
final class PainelLocal {
    static final int W = 1280, H = 640;
    static final int AVISO_GATILHO = 0, AVISO_ABRINDO = 1, AVISO_SEM_RESPOSTA = 2;

    private PainelLocal() {
    }

    /** Textos no idioma do oculos: portugues, espanhol ou (o resto) ingles. */
    static String[] textos(String lingua) {
        if ("pt".equals(lingua)) {
            return new String[] {"Procurando o seu PC…", "Abra o Pop3D no computador (mesmo Wi-Fi)",
                    "Ainda não tem? Baixe grátis em:",
                    "Aperte o gatilho para abrir o Pop3D no PC",
                    "Abrindo o Pop3D no PC… aguarde",
                    "O PC não respondeu: ligue o PC e abra o Pop3D nele",
                    "Botão A: ver uma demonstração em 3D"};
        }
        if ("es".equals(lingua)) {
            return new String[] {"Buscando tu PC…", "Abre Pop3D en la computadora (misma Wi-Fi)",
                    "¿Aún no lo tienes? Descárgalo gratis en:",
                    "Aprieta el gatillo para abrir Pop3D en la PC",
                    "Abriendo Pop3D en la PC… espera",
                    "La PC no respondió: enciéndela y abre Pop3D en ella",
                    "Botón A: ver una demostración en 3D"};
        }
        return new String[] {"Looking for your PC…", "Open Pop3D on your computer (same Wi-Fi)",
                "Don't have it yet? Get it free at:",
                "Press the trigger to open Pop3D on your PC",
                "Opening Pop3D on your PC… please wait",
                "Your PC didn't answer: turn it on and open Pop3D there",
                "Button A: watch a 3D demo"};
    }

    /** ocasiao: o enfeite do dia (Calendario.hoje()), ou null num dia comum. */
    static void desenhar(Tela c, String lingua, int aviso, Calendario.Ocasiao ocasiao) {
        c.retangulo(8, 8, W - 8, H - 8, 48, 0xEE141C2B, 0);
        c.retangulo(8, 8, W - 8, H - 8, 48, 0xFF4F8CFF, 6);
        // Enfeite e saudacao da data (regras em Calendario), por baixo do texto
        if (ocasiao != null && ocasiao.saudacao != null) {
            Enfeite.desenhar(c, ocasiao);
        }
        String[] t = textos(lingua);
        c.texto(t[0], W / 2f, 190, 88, 0xFFFFFFFF, true);
        c.texto(t[1], W / 2f, 280, 46, 0xFFC9D4EA, false);
        // o que fazer agora (aperte o gatilho / abrindo / sem resposta), em destaque
        int cor = aviso == AVISO_SEM_RESPOSTA ? 0xFFFFB86B : (aviso == AVISO_ABRINDO ? 0xFF7DE3A8 : 0xFFFFFFFF);
        c.texto(t[3 + aviso], W / 2f, 370, 44, cor, true);
        c.texto(t[6], W / 2f, 438, 44, 0xFF7DE3A8, true);
        c.texto(t[2], W / 2f, 518, 36, 0xFF8E9AB5, false);
        c.texto("pop3d.quest", W / 2f, 578, 44, 0xFF7FB0FF, true);
    }
}
