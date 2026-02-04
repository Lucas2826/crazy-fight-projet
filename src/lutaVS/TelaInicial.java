package lutaVS;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

public class TelaInicial extends JPanel {
    private JogoLuta main;
    private Botao botaoJogar, botaoTutorial, botaoCreditoos;
    private int largura = 1000;
    private int altura = 700;
    private Image backgroundImage;
    private GerenciadorAudio musicaTela;

    public TelaInicial(JogoLuta main) {
        this.main = main;
        setPreferredSize(new Dimension(largura, altura));
        setBackground(new Color(10, 10, 30));
        setLayout(null);

        // Carrega a imagem de fundo
        try {
            backgroundImage = new ImageIcon(getClass().getResource("/img/tutorial/tela_inicio.jpeg")).getImage();
        } catch (Exception e) {
            System.err.println("❌ Erro ao carregar imagem de fundo da tela inicial: " + e.getMessage());
        }

        musicaTela = new GerenciadorAudio();
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0) {
                if (isShowing()) {
                    musicaTela.reproduzirEmLoop("/musics/tela_inicial.aiff");
                } else {
                    musicaTela.parar();
                }
            }
        });

        // Criar botões
        botaoJogar = new Botao("JOGAR", 300, 350, 400, 80, new Color(0, 150, 0), new Color(0, 200, 0));
        botaoTutorial = new Botao("TUTORIAL", 300, 470, 400, 80, new Color(0, 100, 200), new Color(0, 150, 255));
        botaoCreditoos = new Botao("CRÉDITOS", 300, 590, 400, 80, new Color(150, 100, 0), new Color(200, 150, 0));

        // Mouse Listener para os botões
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (botaoJogar.contemPonto(e.getPoint())) {
                    irParaSelecao();
                } else if (botaoTutorial.contemPonto(e.getPoint())) {
                    irParaTutorial();
                } else if (botaoCreditoos.contemPonto(e.getPoint())) {
                    exibirCreditos();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                botaoJogar.setHover(false);
                botaoTutorial.setHover(false);
                botaoCreditoos.setHover(false);
                repaint();
            }
        });

        // Mouse Motion Listener para efeitos de hover
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                atualizarHover(e.getPoint());
                repaint();
            }
        });
    }

    private void atualizarHover(Point p) {
        botaoJogar.setHover(botaoJogar.contemPonto(p));
        botaoTutorial.setHover(botaoTutorial.contemPonto(p));
        botaoCreditoos.setHover(botaoCreditoos.contemPonto(p));
    }

    private void irParaSelecao() {
        main.irParaSelecao();
    }

    private void irParaTutorial() {
        main.irParaTutorial();
    }

    private void exibirCreditos() {
        String mensagemCreditos = "CRÉDITOS\n\n" +
                                 "Desenvolvido por:\n" +
                                 "Thayllon\n" +
                                 "Lucas\n\n" +
                                 "Crazy Fight - Multiverses Edition";

        JOptionPane.showMessageDialog(this, mensagemCreditos, "Créditos", JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (backgroundImage != null) {
            // Desenha a imagem com 50% de opacidade
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
            g2.drawImage(backgroundImage, 0, 0, largura, altura, null);
            // Restaura a opacidade total para o resto dos elementos
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        } else {
            // Gradiente de fundo
            GradientPaint gradiente = new GradientPaint(0, 0, new Color(10, 10, 30), 0, altura, new Color(40, 20, 60));
            g2.setPaint(gradiente);
            g2.fillRect(0, 0, largura, altura);
        }

        // Título principal
        g2.setFont(new Font("Arial", Font.BOLD, 80));
        g2.setColor(new Color(255, 50, 50));
        String titulo = "CRAZY FIGHT";
        FontMetrics fm = g2.getFontMetrics();
        int x = (largura - fm.stringWidth(titulo)) / 2;
        
        // Sombra do texto
        g2.setColor(new Color(0, 0, 0, 150));
        g2.drawString(titulo, x + 3, 120 + 3);
        
        // Texto principal
        g2.setColor(new Color(255, 50, 50));
        g2.drawString(titulo, x, 120);

        // Subtítulo
        g2.setFont(new Font("Arial", Font.ITALIC, 24));
        g2.setColor(new Color(200, 200, 200));
        String subtitulo = "Multiverses Edition";
        fm = g2.getFontMetrics();
        x = (largura - fm.stringWidth(subtitulo)) / 2;
        g2.drawString(subtitulo, x, 170);

        // Desenhar botões
        botaoJogar.desenhar(g2);
        botaoTutorial.desenhar(g2);
        botaoCreditoos.desenhar(g2);

        // Linha decorativa
        g2.setStroke(new BasicStroke(2));
        g2.setColor(new Color(255, 50, 50, 100));
        g2.drawLine(100, 240, largura - 100, 240);
    }

    // Classe interna para os botões
    private static class Botao {
        String texto;
        int x, y, largura, altura;
        Color corBase, corHover;
        boolean hover = false;

        Botao(String texto, int x, int y, int largura, int altura, Color corBase, Color corHover) {
            this.texto = texto;
            this.x = x;
            this.y = y;
            this.largura = largura;
            this.altura = altura;
            this.corBase = corBase;
            this.corHover = corHover;
        }

        boolean contemPonto(Point p) {
            return p.x >= x && p.x <= x + largura && p.y >= y && p.y <= y + altura;
        }

        void setHover(boolean hover) {
            this.hover = hover;
        }

        void desenhar(Graphics2D g2) {
            // Cor do botão
            Color cor = hover ? corHover : corBase;
            g2.setColor(cor);
            
            // Botão com cantos arredondados
            g2.fillRoundRect(x, y, largura, altura, 20, 20);

            // Borda
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2));
            g2.drawRoundRect(x, y, largura, altura, 20, 20);

            // Efeito de sombra se hover
            if (hover) {
                g2.setColor(new Color(255, 255, 255, 50));
                g2.setStroke(new BasicStroke(3));
                g2.drawRoundRect(x - 2, y - 2, largura + 4, altura + 4, 20, 20);
            }

            // Texto
            g2.setFont(new Font("Arial", Font.BOLD, 32));
            FontMetrics fm = g2.getFontMetrics();
            int textX = x + (largura - fm.stringWidth(texto)) / 2;
            int textY = y + ((altura - fm.getHeight()) / 2) + fm.getAscent();

            // Sombra do texto
            g2.setColor(new Color(0, 0, 0, 150));
            g2.drawString(texto, textX + 2, textY + 2);

            // Texto principal
            g2.setColor(Color.WHITE);
            g2.drawString(texto, textX, textY);
        }
    }
}
