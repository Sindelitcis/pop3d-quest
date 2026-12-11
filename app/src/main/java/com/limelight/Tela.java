package com.limelight;

/**
 * Pop3D: onde o painel local e os enfeites sao desenhados.
 *
 * No oculos e um Canvas do Android (EstudioActivity); nos testes e nas previas
 * e uma imagem do Java (TelaImagem, em src/test). Assim o painel e o mesmo
 * codigo nos dois lugares e da para conferir cada data sem o oculos.
 * Cores em ARGB (0xAARRGGBB). Coordenadas do painel: 1280 x 640, y para baixo.
 */
interface Tela {
    void circulo(float x, float y, float raio, int cor);

    /** Poligono cheio; xy = {x0, y0, x1, y1, ...}. */
    void poligono(float[] xy, int cor);

    /** Linha aberta pelos pontos xy, com pontas e juntas arredondadas. */
    void linha(float[] xy, float largura, int cor);

    /** Retangulo arredondado: cheio se largura <= 0, so o contorno se nao. */
    void retangulo(float esq, float topo, float dir, float base, float raio, int cor, float largura);

    /** Texto centrado em x, com a linha de base em y. */
    void texto(String s, float x, float y, float tamanho, int cor, boolean negrito);

    float larguraTexto(String s, float tamanho, boolean negrito);
}
