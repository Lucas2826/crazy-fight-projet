package lutaVS;

import java.awt.Image;
import java.awt.image.BufferedImage;

/**
 * Classe responsável por gerenciar animações de sprite sheets.
 * Divide uma imagem em frames e alterna entre eles para criar animação.
 */
public class AnimacaoSprite {
    private BufferedImage spriteSheet;
    private int numFrames;
    private int frameWidth;
    private int frameHeight;
    private int frameAtual = 0;
    private int contador = 0;
    private int velocidadeAnimacao; // Quantos ciclos antes de mudar de frame
    private boolean animando = true;

    // Layout da sprite sheet
    private int colunasSheet; // Quantas colunas de frames na imagem
    private int linhasSheet;  // Quantas linhas de frames na imagem

    // Offset para animações que não começam na posição (0,0)
    private int linhaInicial = 0;   // Linha onde a animação começa
    private int colunaInicial = 0;  // Coluna onde a animação começa

    /**
     * Construtor para sprite sheet com múltiplos frames dispostos em grid
     * @param spriteSheet A imagem completa com todos os frames
     * @param colunasSheet Número de colunas de frames
     * @param linhasSheet Número de linhas de frames
     * @param numFrames Número total de frames a usar (podem ser menos que colunas*linhas)
     * @param velocidadeAnimacao Quantos ciclos cada frame fica visível (maior = mais lento)
     */
    public AnimacaoSprite(Image spriteSheet, int colunasSheet, int linhasSheet,
                         int numFrames, int velocidadeAnimacao) {
        this(spriteSheet, colunasSheet, linhasSheet, numFrames, velocidadeAnimacao, 0, 0);
    }

    /**
     * Construtor para sprite sheet com offset (linha e coluna inicial)
     * @param spriteSheet A imagem completa com todos os frames
     * @param colunasSheet Número total de colunas no sheet
     * @param linhasSheet Número total de linhas no sheet
     * @param numFrames Número de frames a usar nesta animação
     * @param velocidadeAnimacao Quantos ciclos cada frame fica visível
     * @param linhaInicial Linha onde a animação começa (0-based)
     * @param colunaInicial Coluna onde a animação começa (0-based)
     */
    public AnimacaoSprite(Image spriteSheet, int colunasSheet, int linhasSheet,
                         int numFrames, int velocidadeAnimacao, int linhaInicial, int colunaInicial) {
        // Converter para BufferedImage se necessário
        if (spriteSheet instanceof BufferedImage) {
            this.spriteSheet = (BufferedImage) spriteSheet;
        } else {
            this.spriteSheet = new BufferedImage(spriteSheet.getWidth(null),
                                                  spriteSheet.getHeight(null),
                                                  BufferedImage.TYPE_INT_ARGB);
            java.awt.Graphics2D g2 = this.spriteSheet.createGraphics();
            g2.drawImage(spriteSheet, 0, 0, null);
            g2.dispose();
        }

        this.colunasSheet = colunasSheet;
        this.linhasSheet = linhasSheet;
        this.numFrames = numFrames;
        this.velocidadeAnimacao = velocidadeAnimacao;
        this.linhaInicial = linhaInicial;
        this.colunaInicial = colunaInicial;

        // Calcular tamanho de cada frame
        this.frameWidth = this.spriteSheet.getWidth() / colunasSheet;
        this.frameHeight = this.spriteSheet.getHeight() / linhasSheet;
    }

    /**
     * Atualiza o frame atual baseado no contador de animação
     */
    public void atualizar() {
        if (!animando) return;

        contador++;
        if (contador >= velocidadeAnimacao) {
            contador = 0;
            frameAtual++;
            if (frameAtual >= numFrames) {
                frameAtual = 0; // Loop volta ao primeiro frame
            }
        }
    }

    /**
     * Retorna a imagem do frame atual
     */
    public Image getFrameAtual() {
        // Calcular posição relativa do frame atual na animação
        int col = frameAtual % colunasSheet;
        int lin = frameAtual / colunasSheet;

        // Aplicar offset inicial
        col += colunaInicial;
        lin += linhaInicial;

        int x = col * frameWidth;
        int y = lin * frameHeight;

        // Extrair o subretângulo da sprite sheet
        return spriteSheet.getSubimage(x, y, frameWidth, frameHeight);
    }

    /**
     * Retorna o índice do frame atual
     */
    public int getFrameAtualIndex() {
        return frameAtual;
    }

    /**
     * Define o frame manualmente
     */
    public void setFrameAtual(int index) {
        if (index >= 0 && index < numFrames) {
            this.frameAtual = index;
            this.contador = 0;
        }
    }

    /**
     * Define se a animação está em execução
     */
    public void setAnimando(boolean animando) {
        this.animando = animando;
    }

    /**
     * Retorna se a animação está em execução
     */
    public boolean isAnimando() {
        return animando;
    }

    /**
     * Define a velocidade da animação
     * @param velocidade Quantos ciclos cada frame fica visível
     */
    public void setVelocidade(int velocidade) {
        this.velocidadeAnimacao = velocidade;
    }

    /**
     * Reseta a animação para o primeiro frame
     */
    public void resetar() {
        frameAtual = 0;
        contador = 0;
    }

    /**
     * Retorna a largura de um frame
     */
    public int getFrameWidth() {
        return frameWidth;
    }

    /**
     * Retorna a altura de um frame
     */
    public int getFrameHeight() {
        return frameHeight;
    }
}
