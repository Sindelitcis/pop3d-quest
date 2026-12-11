package com.limelight;

/**
 * Pop3D: o enfeite de cada ocasiao do Calendario no painel local.
 *
 * Todas seguem o mesmo desenho do enfeite de fim de ano, para o painel
 * continuar sendo o do Pop3D: um detalhe no alto (varal, lanternas, lua...),
 * poucos toques nas margens, longe do texto, e a saudacao na cor da festa logo
 * acima do titulo. Cores suaves sobre o fundo escuro, nada piscando.
 *
 * Java puro (desenha numa Tela) para dar para testar e gerar as previas sem o
 * oculos (EnfeiteTest e PreviaPainel, em src/test).
 */
final class Enfeite {
    static final float CENTRO = 640f;
    static final float SAUDACAO_Y = 102f, SAUDACAO_TAMANHO = 40f;
    /** O que pende do alto e passa desta altura nao pode ficar por cima da saudacao. */
    private static final float ALTURA_LIVRE = 66f;
    private static final int FIO = 0xFF3B4A63;
    /** Fundo do painel, para os recortes do papel picado. */
    private static final int FUNDO = 0xFF141C2B;

    private Enfeite() {
    }

    /** Cor da saudacao de cada ocasiao. */
    static int corSaudacao(Calendario.Ocasiao o) {
        switch (o.id) {
            case Calendario.CHANUCA:
                return 0xFF9CC8FF;
            case Calendario.ANO_NOVO_LUNAR:
                return 0xFFFFC857;
            case Calendario.MEIO_DO_OUTONO:
                return 0xFFFFE3A3;
            case Calendario.EID_FITR:
            case Calendario.EID_ADHA:
                return 0xFFF2C14E;
            case Calendario.DIWALI:
                return 0xFFFFB84D;
            case Calendario.HOLI:
                return 0xFFFF7EB9;
            case Calendario.CARNAVAL:
                return 0xFFFFD23F;
            case Calendario.PASCOA:
                return 0xFFFFC8DD;
            case Calendario.HANAMI:
                return 0xFFFFB7C9;
            case Calendario.FESTA_JUNINA:
                return 0xFFFFC93C;
            case Calendario.QUATRO_DE_JULHO:
            case Calendario.DIA_DO_CANADA:
                return 0xFFFF7B7F;
            case Calendario.QUATORZE_DE_JULHO:
                return 0xFF9DB8FF;
            case Calendario.INDEPENDENCIA_MEXICO:
                return 0xFF6FD39A;
            case Calendario.DIA_DE_MUERTOS:
                return 0xFFFFA62B;
            case Calendario.HALLOWEEN:
                return 0xFFFF9A3C;
            case Calendario.ACAO_DE_GRACAS:
                return 0xFFF4A259;
            default:
                return 0xFFFFD166;
        }
    }

    /** Desenha o enfeite e a saudacao, por baixo do texto do painel. */
    static void desenhar(Tela t, Calendario.Ocasiao o) {
        float meia = t.larguraTexto(o.saudacao, SAUDACAO_TAMANHO, true) / 2f + 22f;
        Livre livre = new Livre(CENTRO - meia, CENTRO + meia);
        switch (o.id) {
            case Calendario.FIM_DE_ANO:
                luzes(t, new int[] { 0xFFFF5A5F, 0xFFFFD166, 0xFF7DE3A8, 0xFF7FB0FF });
                for (float[] f : Festas.FLOCOS) {
                    if (o.neve) {
                        floco(t, f[0], f[1], f[2], 0x66FFFFFF);
                    } else {
                        estrelinha(t, f[0], f[1], f[2], 0x80FFD166);
                    }
                }
                break;
            case Calendario.CHANUCA:
                // Luzes azuis e prateadas, sem a menora (simbolo religioso)
                luzes(t, new int[] { 0xFF7FB0FF, 0xFFE8EEF8, 0xFF4F8CFF, 0xFFB9C7DE });
                for (float[] f : Festas.FLOCOS) {
                    estrelinha(t, f[0], f[1], f[2] * 0.8f, 0x70C9D4EA);
                }
                break;
            case Calendario.ANO_NOVO_LUNAR:
                lanternas(t);
                break;
            case Calendario.MEIO_DO_OUTONO:
                lua(t, livre);
                break;
            case Calendario.EID_FITR:
            case Calendario.EID_ADHA:
                estrelasPenduradas(t, livre);
                break;
            case Calendario.DIWALI:
                diwali(t);
                break;
            case Calendario.HOLI:
                holi(t);
                break;
            case Calendario.CARNAVAL:
                confete(t, livre);
                break;
            case Calendario.PASCOA:
                pascoa(t, livre);
                break;
            case Calendario.HANAMI:
                hanami(t);
                break;
            case Calendario.FESTA_JUNINA:
                bandeirinhas(t, livre);
                break;
            case Calendario.QUATRO_DE_JULHO:
                fogos(t, new int[] { 0xFFFF5A5F, 0xFFF4F6FB, 0xFF7FB0FF });
                break;
            case Calendario.DIA_DO_CANADA:
                fogos(t, new int[] { 0xFFFF5A5F, 0xFFF4F6FB, 0xFFFF8A8E });
                break;
            case Calendario.QUATORZE_DE_JULHO:
                fogos(t, new int[] { 0xFF6F95FF, 0xFFF4F6FB, 0xFFFF5A5F });
                break;
            case Calendario.INDEPENDENCIA_MEXICO:
                papelPicado(t, livre, new int[] { 0xFF1FA463, 0xFFE3E7EE, 0xFFE5484D });
                break;
            case Calendario.DIA_DE_MUERTOS:
                papelPicado(t, livre, new int[] { 0xFFE5398F, 0xFFFF9F1C, 0xFF8E5CF7, 0xFF2EC4B6, 0xFFFFD23F });
                cempasuchil(t);
                break;
            case Calendario.HALLOWEEN:
                halloween(t);
                break;
            case Calendario.ACAO_DE_GRACAS:
                folhas(t);
                break;
            default:
                break;
        }
        t.texto(o.saudacao, CENTRO, SAUDACAO_Y, SAUDACAO_TAMANHO, corSaudacao(o), true);
    }

    /** Faixa da saudacao: o que pende do alto abaixo de ALTURA_LIVRE fica fora dela. */
    static final class Livre {
        final float esq, dir;

        Livre(float esq, float dir) {
            this.esq = esq;
            this.dir = dir;
        }

        boolean cabe(float x0, float x1, float base) {
            return base <= ALTURA_LIVRE || x1 < esq || x0 > dir;
        }
    }

    // ------------------------------------------------------------------
    // Varal (o mesmo fio do fim de ano: dois arcos presos nas pontas e no meio)

    private static float xVaral(float t) {
        return Festas.VARAL_X0 + (Festas.VARAL_X1 - Festas.VARAL_X0) * t;
    }

    /** Varal mais esticado (bandeirinhas, ovinhos): cai menos, para tudo caber acima da saudacao. */
    private static final float CAIDA_CURTA = 14f;

    private static float yVaral(float t, float caida) {
        return Festas.VARAL_Y + caida * (float) Math.abs(Math.sin(2 * Math.PI * t));
    }

    private static void fio(Tela t, int cor) {
        fio(t, cor, Festas.VARAL_CAIDA);
    }

    private static void fio(Tela t, int cor, float caida) {
        float[] xy = new float[2 * 121];
        for (int i = 0; i <= 120; i++) {
            float u = i / 120f;
            xy[2 * i] = xVaral(u);
            xy[2 * i + 1] = yVaral(u, caida);
        }
        t.linha(xy, 3f, cor);
    }

    /** Varal de luzes (fim de ano, Chanuca, Halloween). */
    private static void luzes(Tela t, int[] cores) {
        fio(t, FIO);
        for (int i = 0; i < Festas.LAMPADAS; i++) {
            float u = (i + 0.5f) / Festas.LAMPADAS;
            float x = xVaral(u), y = Festas.varalY(u) + 9f;
            int cor = cores[i % cores.length];
            t.circulo(x, y, 17f, (cor & 0x00FFFFFF) | 0x40000000);
            t.circulo(x, y, 8f, cor);
        }
    }

    /** Bandeirinhas de festa junina: a ponta de cima segue o fio, o rabo de andorinha embaixo. */
    private static void bandeirinhas(Tela t, Livre livre) {
        int[] cores = { 0xFFE63946, 0xFFFFC93C, 0xFF2BB673, 0xFF3A86FF, 0xFFFF8C42, 0xFFFF5D8F };
        fio(t, 0xFF55617A, CAIDA_CURTA);
        int n = 28;
        float meia = 13f, altura = 25f;
        for (int i = 0; i < n; i++) {
            float u = (i + 0.5f) / n, du = meia / (Festas.VARAL_X1 - Festas.VARAL_X0);
            float x = xVaral(u);
            float ye = yVaral(u - du, CAIDA_CURTA), yd = yVaral(u + du, CAIDA_CURTA);
            float base = Math.max(ye, yd) + altura;
            if (!livre.cabe(x - meia, x + meia, base)) {
                continue;
            }
            t.poligono(new float[] { x - meia, ye, x + meia, yd, x + meia, yd + altura,
                    x, (ye + yd) / 2f + altura * 0.66f, x - meia, ye + altura }, cores[i % cores.length]);
        }
        // margens: florzinhas de chita
        int[][] flores = { { 0xFFE63946, 0xFFFFC93C }, { 0xFFFFC93C, 0xFFE63946 }, { 0xFF3A86FF, 0xFFFFC93C },
                { 0xFFFF5D8F, 0xFFFFC93C } };
        for (int i = 0; i < Festas.FLOCOS.length; i++) {
            float[] f = Festas.FLOCOS[i];
            int[] c = flores[(i / 2) % flores.length];
            flor(t, f[0], f[1], f[2] * 0.85f, 5, 0.5f, transparente(c[0], 0x99), transparente(c[1], 0xCC));
        }
    }

    /** Papel picado: bandeiras de papel recortado penduradas no fio. */
    private static void papelPicado(Tela t, Livre livre, int[] cores) {
        fio(t, 0xFF55617A);
        int n = 15;
        float meia = 25f, altura = 38f;
        for (int i = 0; i < n; i++) {
            float u = (i + 0.5f) / n, du = meia / (Festas.VARAL_X1 - Festas.VARAL_X0);
            float x = xVaral(u);
            float ye = Festas.varalY(u - du) + 2f, yd = Festas.varalY(u + du) + 2f;
            float topo = Math.max(ye, yd), base = topo + altura;
            if (!livre.cabe(x - meia - 22f, x + meia + 22f, base + 6f)) {
                continue;
            }
            // borda de baixo em ondinhas (6 dentes)
            int dentes = 6;
            float[] xy = new float[2 * (2 + 2 * dentes + 1)];
            int k = 0;
            xy[k++] = x - meia;
            xy[k++] = ye;
            xy[k++] = x + meia;
            xy[k++] = yd;
            for (int d = 0; d <= 2 * dentes; d++) {
                xy[k++] = x + meia - (2 * meia) * d / (2f * dentes);
                xy[k++] = base + (d % 2 == 1 ? 6f : 0f);
            }
            int cor = cores[i % cores.length];
            t.poligono(xy, cor);
            // recortes: uma flor de losangos no meio e uma fileira de furinhos
            float cy = topo + altura * 0.55f;
            for (int p = 0; p < 4; p++) {
                double a = Math.PI / 2 * p;
                float px = x + (float) Math.cos(a) * 8.5f, py = cy + (float) Math.sin(a) * 8.5f;
                t.poligono(losango(px, py, 5.5f, 3.2f, a), FUNDO);
            }
            t.circulo(x, cy, 2.6f, FUNDO);
            for (int p = -2; p <= 2; p++) {
                t.circulo(x + p * 9f, topo + 8f, 1.8f, FUNDO);
            }
            for (int p = -1; p <= 1; p += 2) {
                t.poligono(losango(x + p * 20f, cy, 3.4f, 3.4f, 0), FUNDO);
            }
        }
    }

    // ------------------------------------------------------------------
    // Ano Novo Lunar: lanternas vermelhas penduradas na borda do painel

    private static void lanternas(Tela t) {
        // {x, onde o cordao sai da borda, comprimento do cordao, escala}
        float[][] l = { { 78, 14, 92, 0.86f }, { 262, 12, 11, 0.74f }, { 1018, 12, 11, 0.74f },
                { 1202, 14, 92, 0.86f } };
        for (float[] a : l) {
            lanterna(t, a[0], a[1], a[2], a[3]);
        }
        // margens de baixo: brilhos dourados
        for (int i = 4; i < Festas.FLOCOS.length; i++) {
            float[] f = Festas.FLOCOS[i];
            estrelinha(t, f[0], f[1], f[2] * 0.7f, 0x80FFC857);
        }
    }

    private static void lanterna(Tela t, float x, float y0, float cordao, float s) {
        int ouro = 0xFFF2B33D;
        float rx = 28f * s, ry = 31f * s;
        float tampaTopo = y0 + cordao;
        float cy = tampaTopo + 6f * s + ry - 2f * s;
        t.linha(new float[] { x, y0, x, tampaTopo }, 2f, 0xAAF2B33D);
        brilho(t, x, cy, rx * 2f, 0xFFFF5A4A, 0x50);
        t.poligono(elipse(x, cy, rx, ry, 0, 32), 0xFFDB3A34);
        // gomos
        t.linha(contornoElipse(x, cy, rx * 0.5f, ry * 0.98f, 24), 1.6f * s, 0x66000000);
        t.linha(new float[] { x, cy - ry * 0.98f, x, cy + ry * 0.98f }, 1.6f * s, 0x66000000);
        // brilho de um lado
        t.poligono(elipse(x - rx * 0.52f, cy - ry * 0.15f, rx * 0.16f, ry * 0.5f, 0, 16), 0x33FFFFFF);
        // tampas e franja
        t.retangulo(x - rx * 0.55f, tampaTopo, x + rx * 0.55f, tampaTopo + 7f * s, 2.5f * s, ouro, 0);
        float tampaBaixo = cy + ry - 3f * s;
        t.retangulo(x - rx * 0.55f, tampaBaixo, x + rx * 0.55f, tampaBaixo + 7f * s, 2.5f * s, ouro, 0);
        float y1 = tampaBaixo + 7f * s;
        t.circulo(x, y1 + 3f * s, 3f * s, ouro);
        for (int i = -1; i <= 1; i++) {
            t.linha(new float[] { x, y1 + 5f * s, x + i * 3f * s, y1 + 22f * s }, 1.8f * s, 0xDDF2B33D);
        }
    }

    // ------------------------------------------------------------------
    // Meio do Outono e Chuseok: a lua cheia e algumas estrelas

    private static void lua(Tela t, Livre livre) {
        float x = 1136f, y = 76f, r = 36f;
        brilho(t, x, y, r * 2.1f, 0xFFFFE3A3, 0x60);
        t.circulo(x, y, r, 0xF2FFE6AE);
        // marcas suaves na lua
        t.circulo(x - 11f, y - 8f, 8f, 0x14A0743A);
        t.circulo(x + 10f, y + 12f, 11f, 0x12A0743A);
        t.circulo(x + 14f, y - 14f, 5f, 0x10A0743A);
        float[][] estrelas = { { 150, 48, 9 }, { 260, 34, 6 }, { 372, 58, 5 }, { 905, 38, 5 }, { 1010, 70, 6 },
                { 84, 160, 11 }, { 104, 300, 7 }, { 1186, 210, 8 }, { 1176, 330, 6 }, { 96, 556, 12 },
                { 1186, 556, 10 }, { 232, 604, 6 }, { 1048, 604, 6 } };
        for (float[] e : estrelas) {
            if (livre.cabe(e[0] - e[2], e[0] + e[2], e[1] + e[2])) {
                estrelinha(t, e[0], e[1], e[2], 0x99FFE3A3);
            }
        }
    }

    // ------------------------------------------------------------------
    // Eid: estrelas de oito pontas penduradas em fios dourados

    private static void estrelasPenduradas(Tela t, Livre livre) {
        // {x, onde o fio sai da borda, comprimento, raio}
        float[][] e = { { 78, 14, 96, 19 }, { 196, 12, 49, 15 }, { 318, 12, 17, 12 }, { 962, 12, 17, 12 },
                { 1084, 12, 49, 15 }, { 1202, 14, 96, 19 } };
        for (float[] a : e) {
            float x = a[0], y = a[1] + a[2] + a[3], r = a[3];
            if (!livre.cabe(x - r, x + r, y + r)) {
                continue;
            }
            t.linha(new float[] { x, a[1], x, y - r * 0.9f }, 1.5f, 0x88F2C14E);
            brilho(t, x, y, r * 2f, 0xFFF2C14E, 0x48);
            t.poligono(estrela(x, y, r, r * 0.66f, 8, Math.PI / 8), 0xEEF2C14E);
            t.poligono(estrela(x, y, r * 0.48f, r * 0.32f, 8, Math.PI / 8), 0xFF2FB9A6);
        }
        for (int i = 2; i < Festas.FLOCOS.length; i++) {
            float[] f = Festas.FLOCOS[i];
            estrelinha(t, f[0], f[1], f[2] * 0.6f, 0x80F2C14E);
        }
    }

    // ------------------------------------------------------------------
    // Diwali: um varal de luzinhas quentes e rangolis nos cantos de baixo

    private static void diwali(Tela t) {
        fio(t, FIO);
        int[] cores = { 0xFFFFC24B, 0xFFFF9F1C, 0xFFFFD98A };
        for (int i = 0; i < Festas.LAMPADAS; i++) {
            float u = (i + 0.5f) / Festas.LAMPADAS;
            float x = xVaral(u), y = Festas.varalY(u) + 12f;
            int cor = cores[i % cores.length];
            brilho(t, x, y - 4f, 20f, cor, 0x70);
            t.poligono(chama(x, y, 7f, 17f), cor);
            t.poligono(chama(x, y + 2f, 3.5f, 9f), 0xFFFFF4D2);
        }
        rangoli(t, 100, 566, 36);
        rangoli(t, 1180, 566, 36);
        for (int i = 0; i < 4; i++) {
            float[] f = Festas.FLOCOS[i];
            estrelinha(t, f[0], f[1], f[2] * 0.6f, 0x80FFC24B);
        }
    }

    private static void rangoli(Tela t, float x, float y, float r) {
        for (int i = 0; i < 8; i++) {
            double a = Math.PI / 4 * i;
            float px = x + (float) Math.cos(a) * r * 0.62f, py = y + (float) Math.sin(a) * r * 0.62f;
            t.poligono(elipse(px, py, r * 0.36f, r * 0.17f, a, 20), 0xB0E84A9A);
            double b = a + Math.PI / 8;
            t.circulo(x + (float) Math.cos(b) * r * 0.98f, y + (float) Math.sin(b) * r * 0.98f, r * 0.07f,
                    0xC0FFC24B);
            float qx = x + (float) Math.cos(b) * r * 0.36f, qy = y + (float) Math.sin(b) * r * 0.36f;
            t.poligono(elipse(qx, qy, r * 0.2f, r * 0.1f, b, 16), 0xC0FF9F1C);
        }
        t.circulo(x, y, r * 0.15f, 0xE0FFD166);
    }

    // ------------------------------------------------------------------
    // Holi: nuvens de po colorido nos quatro cantos

    private static void holi(Tela t) {
        nuvemDePo(t, 98, 98, 0xFFFF4FA3, 0xFFA66CFF, 1);
        nuvemDePo(t, 1182, 98, 0xFFFFD23F, 0xFFFF8C42, 2);
        nuvemDePo(t, 104, 552, 0xFF3DDC97, 0xFF4DA3FF, 3);
        nuvemDePo(t, 1176, 552, 0xFFA66CFF, 0xFFFF4FA3, 4);
    }

    private static void nuvemDePo(Tela t, float x, float y, int c1, int c2, int semente) {
        Sorteio s = new Sorteio(semente);
        brilho(t, x - 10f, y - 6f, 74f, c1, 0x78);
        brilho(t, x + 14f, y + 10f, 58f, c2, 0x70);
        // graozinhos de po espalhados em volta
        for (int i = 0; i < 26; i++) {
            double a = s.entre(0, (float) (2 * Math.PI));
            float d = s.entre(24, 78);
            float px = x + (float) Math.cos(a) * d, py = y + (float) Math.sin(a) * d;
            if (dentroDoPainel(px, py, 16f)) {
                t.circulo(px, py, s.entre(1.4f, 3.2f), transparente(i % 2 == 0 ? c1 : c2, 0xB0));
            }
        }
    }

    // ------------------------------------------------------------------
    // Carnaval: confete e serpentina no alto e nas margens

    private static void confete(Tela t, Livre livre) {
        int[] cores = { 0xFFFF4D8D, 0xFFFFD23F, 0xFF3DDC97, 0xFF4DA3FF, 0xFFA66CFF, 0xFFFF8C42 };
        serpentina(t, 52, 124, 102, 300, 0xC8FF4D8D);
        serpentina(t, 1228, 124, 1178, 300, 0xC84DA3FF);
        serpentina(t, 1214, 440, 1170, 600, 0xC8FFD23F);
        serpentina(t, 66, 440, 112, 600, 0xC83DDC97);
        Sorteio s = new Sorteio(11);
        int postos = 0;
        while (postos < 64) {
            float x, y;
            int zona = postos % 4;
            if (zona < 2) {
                // faixa do alto
                x = s.entre(44, 1236);
                y = s.entre(24, 62);
            } else if (zona == 2) {
                // margens dos lados
                x = s.nextBoolean() ? s.entre(30, 118) : s.entre(1162, 1250);
                y = s.entre(118, 610);
            } else {
                // cantos de baixo
                x = s.nextBoolean() ? s.entre(140, 320) : s.entre(960, 1140);
                y = s.entre(566, 616);
            }
            if (!dentroDoPainel(x, y, 22f) || !livre.cabe(x - 8, x + 8, y + 8) && y < 90) {
                continue;
            }
            int cor = transparente(cores[postos % cores.length], 0xE0);
            if (s.nextBoolean()) {
                t.poligono(retangulo(x, y, 5.5f, 2.6f, s.entre(0, (float) Math.PI)), cor);
            } else {
                t.circulo(x, y, 3.4f, cor);
            }
            postos++;
        }
    }

    /** Fita enrolada de (x0, y0) a (x1, y1). */
    private static void serpentina(Tela t, float x0, float y0, float x1, float y1, int cor) {
        int n = 200;
        float[] xy = new float[2 * n];
        for (int i = 0; i < n; i++) {
            float u = i / (n - 1f);
            // poucas voltas, largas no comeco e fechando no fim, num caminho que balanca
            double a = u * 3.4 * 2 * Math.PI;
            float r = 15f * (1f - 0.55f * u);
            float bal = 10f * (float) Math.sin(u * Math.PI * 1.3);
            xy[2 * i] = x0 + (x1 - x0) * u + bal + r * (float) Math.cos(a);
            xy[2 * i + 1] = y0 + (y1 - y0) * u + r * 0.7f * (float) Math.sin(a);
        }
        t.linha(xy, 2.4f, cor);
    }

    // ------------------------------------------------------------------
    // Pascoa: ovinhos em tons pastel nos cantos de baixo e flores pequenas

    private static void pascoa(Tela t, Livre livre) {
        int[] cores = { 0xFFFFC8DD, 0xFFBDE0FE, 0xFFCDEAC0, 0xFFFFF1A8, 0xFFE2CFFF, 0xFFFFD6B8 };
        // ovinhos pendurados num varal, como nas arvores de Pascoa
        fio(t, 0xFF55617A, CAIDA_CURTA);
        int n = 18;
        for (int i = 0; i < n; i++) {
            float u = (i + 0.5f) / n;
            float x = xVaral(u), y = yVaral(u, CAIDA_CURTA);
            float rx = 8.5f, ry = 11f, cy = y + 7f + ry;
            if (!livre.cabe(x - rx, x + rx, cy + ry)) {
                continue;
            }
            t.linha(new float[] { x, y, x, cy - ry + 1f }, 1.2f, 0x99C9D4EA);
            ovo(t, x, cy, rx, ry, 0, cores[i % cores.length], i % 2 == 0);
        }
        float[][] ovos = { { 82, 572, 1.0f, -0.16f }, { 128, 588, 0.8f, 0.2f }, { 170, 598, 0.62f, -0.08f },
                { 1198, 572, 1.0f, 0.16f }, { 1152, 588, 0.8f, -0.2f }, { 1110, 598, 0.62f, 0.08f } };
        for (int i = 0; i < ovos.length; i++) {
            float[] o = ovos[i];
            ovo(t, o[0], o[1], 19f * o[2], 25f * o[2], o[3], cores[(i + 2) % cores.length], i % 2 == 1);
        }
    }

    private static void ovo(Tela t, float x, float y, float rx, float ry, double ang, int cor, boolean zigue) {
        // um pouco mais largo embaixo
        int n = 36;
        float[] xy = new float[2 * n];
        for (int i = 0; i < n; i++) {
            double a = 2 * Math.PI * i / n;
            float px = rx * (float) Math.cos(a) * (1f + 0.08f * (float) Math.sin(a));
            float py = ry * (float) Math.sin(a);
            xy[2 * i] = x + (float) (px * Math.cos(ang) - py * Math.sin(ang));
            xy[2 * i + 1] = y + (float) (px * Math.sin(ang) + py * Math.cos(ang));
        }
        t.poligono(xy, cor);
        // uma faixa no meio: ziguezague ou bolinhas
        if (zigue) {
            int m = 9;
            float[] z = new float[2 * m];
            for (int i = 0; i < m; i++) {
                float px = -rx * 0.86f + 2 * rx * 0.86f * i / (m - 1f), py = (i % 2 == 0 ? -1 : 1) * ry * 0.1f;
                z[2 * i] = x + (float) (px * Math.cos(ang) - py * Math.sin(ang));
                z[2 * i + 1] = y + (float) (px * Math.sin(ang) + py * Math.cos(ang));
            }
            t.linha(z, Math.max(1.5f, rx * 0.12f), 0xB0FFFFFF);
        } else {
            for (int i = -1; i <= 1; i++) {
                float px = i * rx * 0.5f, py = ry * 0.05f;
                t.circulo(x + (float) (px * Math.cos(ang) - py * Math.sin(ang)),
                        y + (float) (px * Math.sin(ang) + py * Math.cos(ang)), rx * 0.13f, 0xB0FFFFFF);
            }
        }
    }

    // ------------------------------------------------------------------
    // Hanami: flores de cerejeira nos cantos de cima e petalas caindo

    private static void hanami(Tela t) {
        int rosa = 0xF2FFC4D3;
        florDeCerejeira(t, 92, 78, 32, 0.2, rosa);
        florDeCerejeira(t, 168, 46, 22, 0.9, 0xE6FFD9E4);
        florDeCerejeira(t, 236, 30, 12, 0.4, 0xD0FFC4D3);
        florDeCerejeira(t, 1188, 78, 32, -0.3, rosa);
        florDeCerejeira(t, 1112, 46, 22, 0.5, 0xE6FFD9E4);
        florDeCerejeira(t, 1044, 30, 12, 1.1, 0xD0FFC4D3);
        int[] cores = { 0xD0FFB7C9, 0xD0F4A6BD, 0xD0FFD9E4 };
        float[][] petalas = { { 82, 176, 0.6f }, { 106, 252, 2.1f }, { 74, 338, 1.2f }, { 100, 430, 2.8f },
                { 70, 500, 0.3f }, { 1198, 182, 2.5f }, { 1176, 262, 0.9f }, { 1206, 352, 1.9f },
                { 1180, 444, 0.4f }, { 1210, 508, 2.2f }, { 150, 582, 1.5f }, { 232, 606, 0.2f },
                { 300, 588, 2.6f }, { 1128, 584, 0.8f }, { 1046, 606, 2.0f }, { 980, 590, 1.1f },
                { 310, 52, 1.7f }, { 972, 56, 0.6f } };
        for (int i = 0; i < petalas.length; i++) {
            float[] p = petalas[i];
            float tam = 13f + (i % 3) * 2.5f;
            t.poligono(petala(p[0], p[1], tam, tam * 0.62f, p[2]), cores[i % cores.length]);
        }
    }

    private static void florDeCerejeira(Tela t, float x, float y, float r, double giro, int cor) {
        for (int i = 0; i < 5; i++) {
            double a = giro + 2 * Math.PI / 5 * i;
            float px = x + (float) Math.cos(a) * r * 0.5f, py = y + (float) Math.sin(a) * r * 0.5f;
            t.poligono(petala(px, py, r * 0.56f, r * 0.42f, a), cor);
        }
        t.circulo(x, y, r * 0.2f, 0xFFF08AA6);
        for (int i = 0; i < 5; i++) {
            double a = giro + Math.PI / 5 + 2 * Math.PI / 5 * i;
            t.circulo(x + (float) Math.cos(a) * r * 0.3f, y + (float) Math.sin(a) * r * 0.3f, r * 0.05f,
                    0xFFFFE08A);
        }
    }

    // ------------------------------------------------------------------
    // Datas nacionais: fogos nas cores do pais

    private static void fogos(Tela t, int[] cores) {
        float[][] f = { { 94, 90, 42 }, { 1186, 90, 42 }, { 236, 46, 20 }, { 1044, 46, 20 }, { 92, 560, 30 },
                { 1188, 560, 30 }, { 210, 604, 12 }, { 1070, 604, 12 } };
        for (int i = 0; i < f.length; i++) {
            fogo(t, f[i][0], f[i][1], f[i][2], cores[i % cores.length], cores[(i + 1) % cores.length]);
        }
    }

    private static void fogo(Tela t, float x, float y, float r, int cor, int ponta) {
        int raios = r > 25 ? 16 : 10;
        for (int i = 0; i < raios; i++) {
            double a = 2 * Math.PI * i / raios + (r > 25 ? 0 : 0.2);
            float c = (float) Math.cos(a), s = (float) Math.sin(a);
            t.linha(new float[] { x + c * r * 0.28f, y + s * r * 0.28f, x + c * r * 0.82f, y + s * r * 0.82f },
                    Math.max(1.5f, r / 18f), transparente(cor, 0xB8));
            t.circulo(x + c * r, y + s * r, Math.max(1.6f, r / 16f), transparente(ponta, 0xE0));
        }
        t.circulo(x, y, Math.max(1.8f, r / 14f), transparente(ponta, 0xC0));
    }

    // ------------------------------------------------------------------
    // Dia de Muertos: flores de cempasuchil nas margens

    private static void cempasuchil(Tela t) {
        float[][] f = { { 80, 170, 22 }, { 1200, 170, 22 }, { 96, 556, 26 }, { 1184, 556, 26 }, { 104, 320, 13 },
                { 1176, 320, 13 } };
        for (float[] a : f) {
            float x = a[0], y = a[1], r = a[2];
            // pompom de petalas em tres camadas, cada uma girada
            int[] cores = { 0xF0F28C12, 0xF5FFA62B, 0xFFFFC04D };
            int[] quantas = { 15, 12, 8 };
            float[] dist = { 0.66f, 0.44f, 0.22f }, comp = { 0.42f, 0.36f, 0.28f };
            for (int c = 0; c < 3; c++) {
                for (int i = 0; i < quantas[c]; i++) {
                    double ang = 2 * Math.PI * (i + 0.5 * c) / quantas[c];
                    float px = x + (float) Math.cos(ang) * r * dist[c], py = y + (float) Math.sin(ang) * r * dist[c];
                    t.poligono(elipse(px, py, r * comp[c], r * comp[c] * 0.62f, ang, 14), cores[c]);
                }
            }
            t.circulo(x, y, r * 0.12f, 0xFFC2570C);
        }
    }

    // ------------------------------------------------------------------
    // Halloween: luzinhas laranja e roxas e aboboras nos cantos

    private static void halloween(Tela t) {
        luzes(t, new int[] { 0xFFFF9A3C, 0xFFA678FF });
        abobora(t, 88, 578, 1.25f);
        abobora(t, 148, 594, 0.85f);
        abobora(t, 1192, 578, 1.25f);
        abobora(t, 1132, 594, 0.85f);
        for (int i = 0; i < 4; i++) {
            float[] f = Festas.FLOCOS[i];
            estrelinha(t, f[0], f[1], f[2] * 0.65f, 0x99A678FF);
        }
    }

    private static void abobora(Tela t, float x, float y, float s) {
        t.poligono(new float[] { x - 2f * s, y - 14f * s, x + 2.5f * s, y - 14f * s, x + 4f * s, y - 24f * s,
                x + 0.5f * s, y - 24f * s }, 0xFF5B8C3A);
        t.poligono(elipse(x - 10f * s, y, 13f * s, 15f * s, 0, 28), 0xFFD9631A);
        t.poligono(elipse(x + 10f * s, y, 13f * s, 15f * s, 0, 28), 0xFFD9631A);
        t.poligono(elipse(x, y, 13f * s, 16f * s, 0, 28), 0xFFF2802A);
        t.poligono(elipse(x - 5f * s, y - 5f * s, 3f * s, 6f * s, 0, 12), 0x33FFFFFF);
    }

    // ------------------------------------------------------------------
    // Acao de Gracas: folhas de outono caindo pelas margens

    private static void folhas(Tela t) {
        int[] cores = { 0xE0F4A259, 0xE0D9693F, 0xE0F2C14E, 0xE0B5543C };
        // {x, y, tamanho, giro, 1 = folha de bordo}
        float[][] f = { { 86, 80, 58, 0.35f, 1 }, { 172, 44, 34, 2.3f, 0 }, { 1194, 80, 58, -0.4f, 1 },
                { 1108, 44, 34, 0.8f, 0 }, { 80, 196, 34, 1.9f, 0 }, { 98, 306, 40, -0.3f, 1 },
                { 76, 420, 32, 2.8f, 0 }, { 1200, 200, 34, 1.1f, 0 }, { 1182, 310, 40, 0.4f, 1 },
                { 1204, 424, 32, 0.2f, 0 }, { 94, 556, 58, -0.2f, 1 }, { 178, 600, 32, 0.9f, 0 },
                { 1186, 556, 58, 0.25f, 1 }, { 1102, 600, 32, 2.3f, 0 } };
        for (int i = 0; i < f.length; i++) {
            if (f[i][4] > 0) {
                bordo(t, f[i][0], f[i][1], f[i][2], f[i][3], cores[i % cores.length]);
            } else {
                folha(t, f[i][0], f[i][1], f[i][2], f[i][3], cores[i % cores.length]);
            }
        }
    }

    // Folha de bordo, metade direita de cima para baixo (a esquerda e o espelho), ponta para cima
    private static final float[] BORDO = { 0f, -1f, 0.12f, -0.66f, 0.32f, -0.78f, 0.27f, -0.42f, 0.66f, -0.58f,
            0.58f, -0.38f, 0.94f, -0.3f, 0.72f, -0.12f, 0.8f, 0f, 0.42f, 0.06f, 0.5f, 0.26f, 0.16f, 0.2f,
            0.05f, 0.42f };

    private static void bordo(Tela t, float x, float y, float tam, double ang, int cor) {
        int m = BORDO.length / 2;
        float[] xy = new float[2 * (2 * m - 1)];
        float c = (float) Math.cos(ang), s = (float) Math.sin(ang), k = tam / 2f;
        int j = 0;
        for (int i = 0; i < m; i++) {
            float px = BORDO[2 * i] * k, py = BORDO[2 * i + 1] * k;
            xy[j++] = x + px * c - py * s;
            xy[j++] = y + px * s + py * c;
        }
        for (int i = m - 1; i >= 1; i--) {
            float px = -BORDO[2 * i] * k, py = BORDO[2 * i + 1] * k;
            xy[j++] = x + px * c - py * s;
            xy[j++] = y + px * s + py * c;
        }
        t.poligono(xy, cor);
        // nervuras e cabinho
        float[][] nervuras = { { 0, -0.8f }, { 0.7f, -0.45f }, { -0.7f, -0.45f }, { 0.55f, 0.1f }, { -0.55f, 0.1f } };
        for (float[] n : nervuras) {
            float px = n[0] * k, py = n[1] * k;
            t.linha(new float[] { x - 0.15f * k * s, y + 0.15f * k * c, x + px * c - py * s, y + px * s + py * c },
                    Math.max(1f, tam / 30f), 0x55000000);
        }
        float py = 0.74f * k;
        t.linha(new float[] { x - 0.4f * k * s, y + 0.4f * k * c, x - py * s, y + py * c }, Math.max(1.2f, tam / 22f),
                transparente(cor, 0xFF));
    }

    private static void folha(Tela t, float x, float y, float tam, double ang, int cor) {
        int n = 14;
        float[] xy = new float[2 * (2 * n)];
        float c = (float) Math.cos(ang), s = (float) Math.sin(ang);
        for (int i = 0; i < n; i++) {
            float u = i / (n - 1f);
            float px = (u - 0.5f) * tam, py = tam * 0.3f * (float) Math.sin(Math.PI * u);
            xy[2 * i] = x + px * c - py * s;
            xy[2 * i + 1] = y + px * s + py * c;
            float qx = (0.5f - u) * tam, qy = -tam * 0.3f * (float) Math.sin(Math.PI * u);
            xy[2 * (n + i)] = x + qx * c - qy * s;
            xy[2 * (n + i) + 1] = y + qx * s + qy * c;
        }
        t.poligono(xy, cor);
        // nervura e cabinho
        float h = tam * 0.5f, cabo = tam * 0.66f;
        t.linha(new float[] { x + h * c * 0.8f, y + h * s * 0.8f, x - h * c * 0.8f, y - h * s * 0.8f },
                Math.max(1f, tam / 18f), 0x55000000);
        t.linha(new float[] { x - h * c * 0.9f, y - h * s * 0.9f, x - cabo * c, y - cabo * s },
                Math.max(1.2f, tam / 16f), transparente(cor, 0xFF));
    }

    // ------------------------------------------------------------------
    // Pecas pequenas

    /** Brilho suave em volta de (x, y): aneis de cor quase transparente, mais forte no meio. */
    static void brilho(Tela t, float x, float y, float raio, int cor, int alfa) {
        // o brilho termina antes da borda: fora do painel o oculos mostraria um halo solto no ar
        raio = Math.min(raio, distanciaAteABorda(x, y) - 1f);
        if (raio <= 0) {
            return;
        }
        int aneis = 16, a = Math.max(1, alfa / aneis);
        for (int k = 0; k < aneis; k++) {
            t.circulo(x, y, raio * (1f - k / (float) aneis), transparente(cor, a));
        }
    }

    /** Floco de neve: seis bracos com dois galhinhos cada. */
    static void floco(Tela t, float x, float y, float raio, int cor) {
        float largura = Math.max(2f, raio / 8f);
        for (int i = 0; i < 6; i++) {
            double a = Math.PI / 3 * i;
            float dx = (float) Math.cos(a), dy = (float) Math.sin(a);
            t.linha(new float[] { x, y, x + dx * raio, y + dy * raio }, largura, cor);
            float gx = x + dx * raio * 0.6f, gy = y + dy * raio * 0.6f, g = raio * 0.3f;
            for (int lado = -1; lado <= 1; lado += 2) {
                double b = a + lado * Math.PI / 4;
                t.linha(new float[] { gx, gy, gx + (float) Math.cos(b) * g, gy + (float) Math.sin(b) * g },
                        largura, cor);
            }
        }
    }

    /** Brilho de quatro pontas. */
    static void estrelinha(Tela t, float x, float y, float raio, int cor) {
        t.poligono(estrela(x, y, raio, raio * 0.28f, 4, 0), cor);
    }

    /** Flor de petalas redondas (chita, cempasuchil, flores de pascoa). */
    private static void flor(Tela t, float x, float y, float r, int petalas, float largura, int cor, int miolo) {
        for (int i = 0; i < petalas; i++) {
            double a = 2 * Math.PI / petalas * i - Math.PI / 2;
            float px = x + (float) Math.cos(a) * r * 0.55f, py = y + (float) Math.sin(a) * r * 0.55f;
            t.poligono(elipse(px, py, r * 0.45f, r * largura, a, 18), cor);
        }
        if ((miolo >>> 24) != 0) {
            t.circulo(x, y, r * 0.26f, miolo);
        }
    }

    static float[] elipse(float x, float y, float rx, float ry, double ang, int n) {
        float[] xy = new float[2 * n];
        float c = (float) Math.cos(ang), s = (float) Math.sin(ang);
        for (int i = 0; i < n; i++) {
            double a = 2 * Math.PI * i / n;
            float px = rx * (float) Math.cos(a), py = ry * (float) Math.sin(a);
            xy[2 * i] = x + px * c - py * s;
            xy[2 * i + 1] = y + px * s + py * c;
        }
        return xy;
    }

    private static float[] contornoElipse(float x, float y, float rx, float ry, int n) {
        float[] xy = elipse(x, y, rx, ry, 0, n);
        float[] fechado = new float[xy.length + 2];
        System.arraycopy(xy, 0, fechado, 0, xy.length);
        fechado[xy.length] = xy[0];
        fechado[xy.length + 1] = xy[1];
        return fechado;
    }

    static float[] estrela(float x, float y, float fora, float dentro, int pontas, double giro) {
        float[] xy = new float[4 * pontas];
        for (int i = 0; i < 2 * pontas; i++) {
            double a = giro + Math.PI / pontas * i - Math.PI / 2;
            float r = i % 2 == 0 ? fora : dentro;
            xy[2 * i] = x + (float) Math.cos(a) * r;
            xy[2 * i + 1] = y + (float) Math.sin(a) * r;
        }
        return xy;
    }

    private static float[] losango(float x, float y, float rx, float ry, double ang) {
        float c = (float) Math.cos(ang), s = (float) Math.sin(ang);
        return new float[] { x + rx * c, y + rx * s, x - ry * s, y + ry * c, x - rx * c, y - rx * s,
                x + ry * s, y - ry * c };
    }

    private static float[] retangulo(float x, float y, float rx, float ry, double ang) {
        float c = (float) Math.cos(ang), s = (float) Math.sin(ang);
        return new float[] { x + rx * c - ry * s, y + rx * s + ry * c, x - rx * c - ry * s, y - rx * s + ry * c,
                x - rx * c + ry * s, y - rx * s - ry * c, x + rx * c + ry * s, y + rx * s - ry * c };
    }

    /** Petala de cerejeira: uma elipse com o chanfro na ponta, apontando para ang. */
    private static float[] petala(float x, float y, float comprimento, float largura, double ang) {
        int n = 22;
        float a = comprimento / 2f, b = largura / 2f;
        float c = (float) Math.cos(ang), s = (float) Math.sin(ang);
        float[] xy = new float[2 * (n + 1)];
        int k = 0;
        for (int i = 0; i <= n; i++) {
            // de 0,3 rad ate 2*pi - 0,3, deixando a ponta aberta para o chanfro
            double th = 0.3 + (2 * Math.PI - 0.6) * i / n;
            float px = a * (float) Math.cos(th), py = b * (float) Math.sin(th);
            if (i == n) {
                px = a * 0.74f;
                py = 0;
            }
            xy[k++] = x + px * c - py * s;
            xy[k++] = y + px * s + py * c;
        }
        return xy;
    }

    /** Chama de ponta para cima, com a base redonda em (x, y). */
    private static float[] chama(float x, float y, float raio, float altura) {
        int n = 20;
        float[] xy = new float[2 * (n + 1)];
        for (int i = 0; i < n; i++) {
            double a = Math.PI * i / (n - 1);
            xy[2 * i] = x + raio * (float) Math.cos(a);
            xy[2 * i + 1] = y + raio * (float) Math.sin(a);
        }
        xy[2 * n] = x;
        xy[2 * n + 1] = y - altura;
        return xy;
    }

    private static int transparente(int cor, int alfa) {
        return (cor & 0x00FFFFFF) | (alfa << 24);
    }

    /** Ponto dentro do painel (borda arredondada de raio 48 a 8 px da beira), com folga. */
    static boolean dentroDoPainel(float x, float y, float folga) {
        float l = 8 + folga, r = 1272 - folga, topo = 8 + folga, base = 632 - folga, raio = Math.max(0, 48 - folga);
        if (x < l || x > r || y < topo || y > base) {
            return false;
        }
        float cx = Math.min(Math.max(x, l + raio), r - raio), cy = Math.min(Math.max(y, topo + raio), base - raio);
        float dx = x - cx, dy = y - cy;
        return dx * dx + dy * dy <= raio * raio;
    }

    /** Distancia de (x, y) ate a parte de dentro da borda azul (12 a W-12, cantos de raio 44). */
    static float distanciaAteABorda(float x, float y) {
        float l = 12, r = 1268, topo = 12, base = 628, raio = 44;
        float cx = Math.min(Math.max(x, l + raio), r - raio), cy = Math.min(Math.max(y, topo + raio), base - raio);
        if (cx != x && cy != y) {
            return raio - (float) Math.hypot(x - cx, y - cy);
        }
        return Math.min(Math.min(x - l, r - x), Math.min(y - topo, base - y));
    }

    /** Sorteio fixo (as mesmas posicoes todo dia), sem java.util.Random para dar o mesmo em todo lugar. */
    static final class Sorteio {
        private long estado;

        Sorteio(long semente) {
            estado = semente * 6364136223846793005L + 1442695040888963407L;
        }

        float proximo() {
            estado = estado * 6364136223846793005L + 1442695040888963407L;
            return (estado >>> 40) / (float) (1L << 24);
        }

        float entre(float a, float b) {
            return a + (b - a) * proximo();
        }

        boolean nextBoolean() {
            return proximo() < 0.5f;
        }
    }
}
