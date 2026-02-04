package lutaVS;
import java.awt.*;

public class Projetil {
    public int x, y, largura = 40, altura = 30;
    public boolean ativo = false; // Define se ele aparece na tela
    private boolean paraDireita;
    private Color cor;
    private float scale = 1.0f; // nova propriedade de escala

    // ===== TEMPO MÍNIMO DE PERMANÊNCIA =====
    private int contadorVidaProjetil = 0;
    private static final int TEMPO_MINIMO_PROJETIL = 120; // 60 frames = 1 segundo (60 FPS)

    // Animação do sprite
    private AnimacaoSprite animacaoProjetil;
    private boolean usarSprite = false;

    public Projetil(Color cor) {
        this.cor = cor;
        aplicarEscala();
    }

    // Novo construtor que aceita cor e escala
    public Projetil(Color cor, float scale) {
        this.cor = cor;
        this.scale = Math.max(0.1f, scale);
        aplicarEscala();
    }

    // Construtor com animação de sprite
    public Projetil(Color cor, float scale, AnimacaoSprite animacao) {
        this.cor = cor;
        this.scale = Math.max(0.1f, scale);
        this.animacaoProjetil = animacao;
        this.usarSprite = (animacao != null);
        aplicarEscala();
    }

    private void aplicarEscala() {
        // Ajusta largura/altura do projetil conforme a escala
        this.largura = Math.max(4, (int)(40 * scale));
        this.altura = Math.max(4, (int)(30 * scale));
    }

    public void setScale(float scale) {
        if (scale <= 0) return;
        this.scale = scale;
        aplicarEscala();
    }

    // Define a animação do sprite para o projétil
    public void setAnimacaoSprite(AnimacaoSprite animacao) {
        this.animacaoProjetil = animacao;
        this.usarSprite = (animacao != null);
    }

    // Chamado quando o lutador aperta o botão de especial
    public void disparar(int startX, int startY, boolean direita) {
        this.ativo = true;
        this.contadorVidaProjetil = 0; // ← Reseta o contador
        this.paraDireita = direita;
        // Ajuste de posicionamento baseado na escala e dimensões do projétil
        if (direita) this.x = startX + (int)(60 * scale);
        else this.x = startX - (int)(40 * scale);
        this.y = startY + (int)(20 * scale); // Altura do peito/ombro (antes: 45 - cintura/mão)

        // Reset da animação
        if (animacaoProjetil != null) {
            animacaoProjetil.resetar();
        }
    }

    public void atualizar() {
        if (!ativo) return;
        
        // Contar tempo de vida do projétil
        contadorVidaProjetil++;

        // Atualizar animação do sprite
        if (usarSprite && animacaoProjetil != null) {
            animacaoProjetil.atualizar();
        }

        // O "motor" do projétil: ele soma velocidade ao X todo frame
        int velocidade = (int)(5 * scale); // Velocidade reduzida: 15 → 10 (mais lento)
        if (velocidade == 0) velocidade = 1;
        x += paraDireita ? velocidade : -velocidade;

        // Só desaparece se sair da arena E passou do tempo mínimo (1 segundo)
        if (contadorVidaProjetil >= TEMPO_MINIMO_PROJETIL) {
            if (x < -50 || x > 850) {
                ativo = false;
            }
        }
    }

    public void desenhar(Graphics2D g2) {
        if (!ativo) return;
        
        // Se houver sprite, desenhar com ele
        if (usarSprite && animacaoProjetil != null) {
            Image imgProjetil = animacaoProjetil.getFrameAtual();
            if (imgProjetil != null) {
                // Ajustar posição para centralizar o sprite
                int frameWidth = animacaoProjetil.getFrameWidth();
                int frameHeight = animacaoProjetil.getFrameHeight();
                int drawX = x - frameWidth / 2;
                int drawY = y - frameHeight / 2;

                // Espelhar imagem se estiver olhando para esquerda
                if (!paraDireita) {
                    // Desenha a imagem espelhada
                    g2.scale(-1, 1);
                    g2.drawImage(imgProjetil, -(drawX + frameWidth), drawY, frameWidth, frameHeight, null);
                    g2.scale(-1, 1); // Volta ao estado normal
                } else {
                    g2.drawImage(imgProjetil, drawX, drawY, frameWidth, frameHeight, null);
                }
                return;
            }
        }

        // Fallback: desenhar geometria se sprite não disponível
        // Sombra do projétil
        g2.setColor(new Color(0, 0, 0, 50));
        g2.fillRoundRect(x + 2, y + 2, largura, altura, 10, 10);
        
        // Corpo do projétil (Metálico ou cor do personagem)
        g2.setColor(cor);
        g2.fillRoundRect(x, y, largura, altura, 10, 10);
        
        // Brilho de metal
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(x, y, largura, altura, 10, 10);
    }

    public Rectangle getBounds() { return new Rectangle(x, y, largura, altura); }

    // Retorna hitbox expandido (20% maior) para melhorar detecção de colisão
    public Rectangle getHitboxExpandido() {
        int expandido = (int)(largura * 0.2f); // 20% de expansão
        return new Rectangle(
            x - expandido/2,
            y - expandido/2,
            largura + expandido,
            altura + expandido
        );
    }
}
