package lutaVS;

import java.awt.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Sistema de partículas para efeito visual de sangue quando personagem recebe dano.
 */
public class EfeitoSangue {
    private List<Particula> particulas;
    private Random random;

    public EfeitoSangue() {
        this.particulas = new ArrayList<>();
        this.random = new Random();
    }

    /**
     * Cria um efeito de sangue na posição especificada.
     * @param x Posição X central do efeito
     * @param y Posição Y central do efeito
     * @param intensidade Quantidade de partículas (5-20 recomendado)
     * @param olhandoDireita Direção que o personagem está olhando
     */
    public void criarEfeito(int x, int y, int intensidade, boolean olhandoDireita) {
        // Cria partículas que voam na direção oposta ao golpe
        int direcaoX = olhandoDireita ? -1 : 1; // Sangue voa para trás

        for (int i = 0; i < intensidade; i++) {
            // Velocidade aleatória
            float velX = direcaoX * (random.nextFloat() * 4 + 1); // 1 a 5 pixels/frame
            float velY = -(random.nextFloat() * 6 + 2); // -2 a -8 (para cima)

            // Posição inicial com pequena variação
            int offsetX = random.nextInt(20) - 10;
            int offsetY = random.nextInt(20) - 10;

            // Tamanho da partícula (2-6 pixels)
            int tamanho = random.nextInt(5) + 2;

            // Tempo de vida (30-60 frames = 0.5-1 segundo)
            int vida = random.nextInt(31) + 30;

            particulas.add(new Particula(x + offsetX, y + offsetY, velX, velY, tamanho, vida));
        }
    }

    /**
     * Atualiza todas as partículas (física e tempo de vida).
     */
    public void atualizar() {
        Iterator<Particula> iterator = particulas.iterator();
        while (iterator.hasNext()) {
            Particula p = iterator.next();
            p.atualizar();

            // Remove partículas que expiraram
            if (p.morreu()) {
                iterator.remove();
            }
        }
    }

    /**
     * Desenha todas as partículas na tela.
     */
    public void desenhar(Graphics2D g2) {
        for (Particula p : particulas) {
            p.desenhar(g2);
        }
    }

    /**
     * Verifica se ainda há partículas ativas.
     */
    public boolean temParticulas() {
        return !particulas.isEmpty();
    }

    /**
     * Limpa todas as partículas.
     */
    public void limpar() {
        particulas.clear();
    }

    /**
     * Classe interna que representa uma partícula de sangue.
     */
    private class Particula {
        private float x, y;
        private float velX, velY;
        private int tamanho;
        private int vidaRestante;
        private int vidaInicial;
        private static final float GRAVIDADE = 0.3f;
        private static final float ARRASTO = 0.98f; // Resistência do ar

        public Particula(int x, int y, float velX, float velY, int tamanho, int vida) {
            this.x = x;
            this.y = y;
            this.velX = velX;
            this.velY = velY;
            this.tamanho = tamanho;
            this.vidaRestante = vida;
            this.vidaInicial = vida;
        }

        public void atualizar() {
            // Física
            velY += GRAVIDADE; // Gravidade puxa para baixo
            velX *= ARRASTO;   // Resistência do ar desacelera
            velY *= ARRASTO;

            x += velX;
            y += velY;

            // Decrementa vida
            vidaRestante--;
        }

        public void desenhar(Graphics2D g2) {
            // Calcula opacidade baseada no tempo de vida restante
            float opacidade = (float) vidaRestante / vidaInicial;

            // Cores de sangue: vermelho escuro com fade-out
            int alpha = (int) (opacidade * 255);
            Color corSangue = new Color(139, 0, 0, alpha); // Vermelho escuro

            // Desenha a partícula
            g2.setColor(corSangue);

            // Partículas maiores são círculos, menores são quadrados
            if (tamanho > 3) {
                g2.fillOval((int) x, (int) y, tamanho, tamanho);
            } else {
                g2.fillRect((int) x, (int) y, tamanho, tamanho);
            }

            // Adiciona um brilho no centro (cor mais clara)
            if (tamanho > 4 && opacidade > 0.5f) {
                int alphaBrilho = (int) (opacidade * 150);
                g2.setColor(new Color(220, 20, 20, alphaBrilho));
                int centroSize = tamanho / 2;
                g2.fillOval((int) x + centroSize / 2, (int) y + centroSize / 2, centroSize, centroSize);
            }
        }

        public boolean morreu() {
            return vidaRestante <= 0;
        }
    }
}
