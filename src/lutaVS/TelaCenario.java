package lutaVS;

import javax.swing.*;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.event.HierarchyEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;

public class TelaCenario extends JPanel {
    // Definindo os cenários baseados nos seus vídeos
	private Cenario[] listaCenarios = {
		    new Cenario("Floresta", Color.GREEN, "/img/cenarios/cen-floresta.gif", null, "/musics/cen-floresta.aiff"),
		    new Cenario("Templo", Color.GRAY, "/img/cenarios/cen-temple.gif", null, "/musics/cen-temple.aiff"),
		    new Cenario("Dragão", Color.RED, "/img/cenarios/cen-dragon.gif", null, "/musics/cen-dragon.aiff"),
		    new Cenario("Vila", Color.ORANGE, "/img/cenarios/cen-village.gif", null, "/musics/cen-village.aiff")
		};

    private JogoLuta main;
    private Personagem p1, p2;
    private BufferedImage[] imagensCenarios;
    private GerenciadorAudio musicaTela;

    public TelaCenario(JogoLuta main, Personagem p1, Personagem p2) {
        this.main = main;
        this.p1 = p1;
        this.p2 = p2;

        musicaTela = new GerenciadorAudio();
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0) {
                if (isShowing()) {
                    musicaTela.reproduzirEmLoop("/musics/tela_selecao_e_cenario.aiff");
                } else {
                    musicaTela.parar();
                }
            }
        });

        // Carrega as imagens dos cenários
        carregarImagens();

        setPreferredSize(new Dimension(1000, 700));
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(10, 10, 30)); // Padronizado com TelaSelecao

        JLabel titulo = new JLabel("⚔️ ONDE SERÁ A BATALHA? ⚔️", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 36));
        titulo.setForeground(Color.WHITE);
        titulo.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0)); // Aumentado de 15, 0, 10, 0
        add(titulo, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 2, 20, 20)); // Aumentado espaçamento de 15, 15
        grid.setBackground(new Color(10, 10, 30)); // Padronizado com TelaSelecao
        grid.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40)); // Aumentado de 20, 20, 20, 20

        for (int i = 0; i < listaCenarios.length; i++) {
            Cenario c = listaCenarios[i];
            CartaoCenario cartao = new CartaoCenario(i, imagensCenarios[i]);

            // Quando clica, inicia o combate com o cenário escolhido
            cartao.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    main.iniciarCombateFinal(p1, p2, c);
                }
            });
            grid.add(cartao);
        }
        add(grid, BorderLayout.CENTER);
    }

    private void carregarImagens() {
        imagensCenarios = new BufferedImage[listaCenarios.length];
        for (int i = 0; i < listaCenarios.length; i++) {
            try {
                String caminho = listaCenarios[i].caminhoImagem;
                imagensCenarios[i] = ImageIO.read(getClass().getResourceAsStream(caminho));
            } catch (IOException | NullPointerException e) {
                // Se não conseguir carregar a imagem, deixa null
                imagensCenarios[i] = null;
            }
        }
    }

    // Classe interna para cartão de cenário (similar ao CartaoPersonagem)
    private class CartaoCenario extends JPanel {
        private int index;
        private BufferedImage imagem;
        private boolean selecionado = false;

        public CartaoCenario(int index, BufferedImage imagem) {
            this.index = index;
            this.imagem = imagem;

            setBackground(new Color(40, 40, 60)); // Padronizado com CartaoPersonagem
            setBorder(BorderFactory.createLineBorder(new Color(100, 200, 255), 2));
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            // Feedback visual ao passar o mouse
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    setBorder(BorderFactory.createLineBorder(new Color(255, 215, 0), 4));
                    selecionado = true;
                    repaint();
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    setBorder(BorderFactory.createLineBorder(new Color(100, 200, 255), 2));
                    selecionado = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

            int x = 10;
            int y = 10;
            int width = getWidth() - 20;
            int height = getHeight() - 80;

            // Desenha a imagem do cenário
            if (imagem != null) {
                g2.drawImage(imagem, x, y, width, height, null);
            } else {
                // Fallback: desenha um retângulo com cor
                g2.setColor(listaCenarios[index].corFundo);
                g2.fillRect(x, y, width, height);
            }

            // Desenha o nome do cenário
            String nome = listaCenarios[index].nome;
            int fontSize = selecionado ? 22 : 20;
            g2.setFont(new Font("Arial", Font.BOLD, fontSize));
            g2.setColor(Color.WHITE);

            FontMetrics fm = g2.getFontMetrics();
            int textX = x + (width - fm.stringWidth(nome)) / 2;
            int textY = getHeight() - 40 + fm.getAscent();

            // Desenha sombra do texto
            g2.setColor(Color.BLACK);
            g2.drawString(nome, textX + 2, textY + 2);

            // Desenha o texto
            g2.setColor(Color.WHITE);
            g2.drawString(nome, textX, textY);
        }
    }
}