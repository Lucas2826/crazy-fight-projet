package lutaVS;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;

public class TelaSelecao extends JPanel {
    // Personagens disponíveis com suas imagens extraídas dos sprite sheets
    private Personagem[] catalogo = {
        new Personagem("Garnet", new Color(200, 50, 200), 120, 14, 9, 
            "/img/garnet_idle.png", "/img/garnet_walk.png", "/img/garnet_attack.png"),
            
        new Personagem("Steven", new Color(255, 100, 100), 120, 12, 10,
            "/img/steven_idle.png", "/img/steven_walk.png", "/img/steven_attack.png"),
            
        new Personagem("Chunli", new Color(255, 200, 0), 120, 13, 11,
            "/img/chunli_idle.png", "/img/chunli_walk.png", "/img/chunli_attack.png"),

        new Personagem("Capitão América", new Color(0, 50, 150), 120, 15, 8,
            "/img/capitao_america_idle.png", "/img/capitao_america_walk.png", "/img/capitao_america_attack.png")
    };

    private int p1Index = -1;
    private JogoLuta main;
    private JLabel statusLabel;
    private BufferedImage[] imagens = new BufferedImage[4];
    private CartaoPersonagem[] cards = new CartaoPersonagem[4];
    private GerenciadorAudio musicaTela;

    public TelaSelecao(JogoLuta main) {
        // Configurar frames para cada personagem
        configurarFramesPersonagens();

        this.main = main;
        setPreferredSize(new Dimension(1000, 700));
        setBackground(new Color(10, 10, 30));
        setLayout(new BorderLayout(0, 20));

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

        // Painel superior com título e status
        JPanel painelSuperior = criarPainelSuperior();
        add(painelSuperior, BorderLayout.NORTH);

        // Painel central com cards dos personagens
        JPanel painelCards = criarPainelCards();
        add(painelCards, BorderLayout.CENTER);

        // Painel inferior com instruções
        JPanel painelInferior = criarPainelInferior();
        add(painelInferior, BorderLayout.SOUTH);

        // Carrega as imagens
        carregarImagens();
    }

    private JPanel criarPainelSuperior() {
        JPanel painel = new JPanel();
        painel.setBackground(new Color(10, 10, 30));
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel("⚔️ SELECIONE SEU LUTADOR ⚔️", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 36));
        titulo.setForeground(Color.WHITE);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        statusLabel = new JLabel("Aguardando P1...", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        statusLabel.setForeground(new Color(100, 200, 255));
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        painel.add(Box.createVerticalStrut(15));
        painel.add(titulo);
        painel.add(Box.createVerticalStrut(10));
        painel.add(statusLabel);
        painel.add(Box.createVerticalStrut(15));

        return painel;
    }

    private JPanel criarPainelCards() {
        JPanel painel = new JPanel(new GridLayout(1, 4, 20, 0));
        painel.setBackground(new Color(10, 10, 30));
        painel.setBorder(new EmptyBorder(30, 50, 30, 50)); // Aumentado de 20, 30, 20, 30

        for (int i = 0; i < catalogo.length; i++) {
            final int index = i;
            CartaoPersonagem card = new CartaoPersonagem(catalogo[i], index);
            card.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    selecionar(index);
                }
            });
            cards[i] = card;
            painel.add(card);
        }

        return painel;
    }

    private JPanel criarPainelInferior() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(new Color(10, 10, 30));
        painel.setBorder(new EmptyBorder(10, 0, 15, 0));

        // Instruções no centro
        JLabel instrucoes = new JLabel("Clique em um personagem para selecioná-lo");
        instrucoes.setFont(new Font("Arial", Font.ITALIC, 12));
        instrucoes.setForeground(new Color(150, 150, 150));
        painel.add(instrucoes, BorderLayout.CENTER);

        // Botão de retorno à direita
        JButton btnVoltar = new JButton("← VOLTAR");
        btnVoltar.setFont(new Font("Arial", Font.BOLD, 14));
        btnVoltar.setBackground(new Color(150, 50, 50));
        btnVoltar.setForeground(Color.WHITE);
        btnVoltar.setFocusPainted(false);
        btnVoltar.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        btnVoltar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnVoltar.addActionListener(e -> main.voltarParaInicio());

        JPanel painelBotao = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        painelBotao.setBackground(new Color(10, 10, 30));
        painelBotao.add(btnVoltar);
        painel.add(painelBotao, BorderLayout.EAST);

        return painel;
    }

    private void carregarImagens() {
        for (int i = 0; i < catalogo.length; i++) {
            try {
                // Usar imagem de seleção se disponível, senão usar a imagem parada
                String caminhoImagem = catalogo[i].imgSelecao;
                imagens[i] = ImageIO.read(getClass().getResourceAsStream(caminhoImagem));
            } catch (IOException e) {
                System.err.println("Erro ao carregar imagem para " + catalogo[i].nome);
            }
        }
    }

    private void selecionar(int index) {
        if (p1Index == -1) {
            p1Index = index;
            statusLabel.setText("P1 escolheu: " + catalogo[index].nome + "! Aguardando P2...");
            cards[index].setSelecionado(true);
            cards[index].setJogadorLabel("P1");
            repaint();
        } else if (p1Index != index) {
            int p2Index = index;
            cards[p2Index].setJogadorLabel("P2");
            cards[p2Index].setSelecionado(true);
            repaint();
            
            // Pequeno delay para mostrar a seleção de P2 antes de mudar de tela
            Timer timer = new Timer(500, e -> {
                cards[p1Index].setSelecionado(false);
                cards[p1Index].setJogadorLabel("");
                cards[p2Index].setSelecionado(false);
                cards[p2Index].setJogadorLabel("");
                main.irParaCenario(catalogo[p1Index], catalogo[p2Index]);
                p1Index = -1;
            });
            timer.setRepeats(false);
            timer.start();
        }
    }

    // ===== Classe interna para representar um card de personagem =====
    private class CartaoPersonagem extends JPanel {
        private Personagem personagem;
        private int index;
        private boolean selecionado = false;
        private int hoverAlpha = 0;
        private String jogadorLabel = ""; // "P1" ou "P2"

        public CartaoPersonagem(Personagem personagem, int index) {
            this.personagem = personagem;
            this.index = index;
            setBackground(new Color(40, 40, 60));
            setBorder(new LineBorder(personagem.cor, 2));
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            // Animação ao passar o mouse
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hoverAlpha = 100;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hoverAlpha = 0;
                    repaint();
                }
            });
        }

        public void setSelecionado(boolean selecionado) {
            this.selecionado = selecionado;
        }

        public void setJogadorLabel(String label) {
            this.jogadorLabel = label;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

            int width = getWidth();
            int height = getHeight();

            // Efeito hover
            if (hoverAlpha > 0) {
                g2d.setColor(new Color(255, 255, 255, hoverAlpha));
                g2d.fillRect(0, 0, width, height);
            }

            // Efeito selecionado
            if (selecionado) {
                g2d.setStroke(new BasicStroke(4));
                g2d.setColor(new Color(255, 215, 0));
                g2d.drawRect(2, 2, width - 4, height - 4);
            }

            // Desenha a imagem
            if (imagens[index] != null) {
                int imgWidth = imagens[index].getWidth();
                int imgHeight = imagens[index].getHeight();
                
                // Calcula escala para caber dentro do card
                double scale = Math.min(
                    (width * 0.8) / imgWidth,
                    (height * 0.5) / imgHeight
                );
                
                int newWidth = (int) (imgWidth * scale);
                int newHeight = (int) (imgHeight * scale);
                int x = (width - newWidth) / 2;
                int y = (height / 2 - newHeight) / 2;

                g2d.drawImage(imagens[index], x, y, newWidth, newHeight, null);
            }

            // Informações do personagem
            drawPersonagemInfo(g2d, width, height);
        }

        private void drawPersonagemInfo(Graphics2D g2d, int width, int height) {
            int infoY = (int) (height * 0.65);

            // Nome
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 14));
            FontMetrics fm = g2d.getFontMetrics();
            String nome = personagem.nome;
            int nameX = (width - fm.stringWidth(nome)) / 2;
            g2d.drawString(nome, nameX, infoY);

            // Stats em pequeno
            g2d.setFont(new Font("Arial", Font.PLAIN, 10));
            g2d.setColor(new Color(150, 200, 255));
            String stats = String.format("HP: %d | FOR: %d | VEL: %d",
                    personagem.hp, personagem.forca, personagem.velocidade);
            fm = g2d.getFontMetrics();
            int statsX = (width - fm.stringWidth(stats)) / 2;
            g2d.drawString(stats, statsX, infoY + 18);

            // Cor do personagem (indicador)
            g2d.setColor(personagem.cor);
            g2d.fillRect(10, height - 15, 10, 10);

            // Label do jogador (P1 ou P2)
            if (!jogadorLabel.isEmpty()) {
                g2d.setFont(new Font("Arial", Font.BOLD, 24));
                g2d.setColor(new Color(255, 215, 0)); // Dourado
                fm = g2d.getFontMetrics();
                int labelX = (width - fm.stringWidth(jogadorLabel)) / 2;
                int labelY = 30;
                
                // Sombra preta para melhor legibilidade
                g2d.setColor(Color.BLACK);
                g2d.drawString(jogadorLabel, labelX + 2, labelY + 2);
                
                // Texto dourado
                g2d.setColor(new Color(255, 215, 0));
                g2d.drawString(jogadorLabel, labelX, labelY);
            }
        }
    }

    /**
     * Configura o número de frames para cada movimento de cada personagem
     * NOVA ESTRUTURA DE SPRITE SHEETS (8 linhas x 7 colunas) - PADRÃO UNIVERSAL:
     * Linha 1: Parado (IDLE) - 7 frames
     * Linha 2: Andando (WALK) - 7 frames
     * Linha 3: Pulando (JUMP) - 7 frames
     * Linha 4: Ataque Simples (ATTACK) - 7 frames
     * Linha 5: Ataque Especial (SPECIAL) - 7 frames
     * Linha 6: Projétil (PROJECTILE) - 7 frames
     * Linha 7: Dano (HIT) - 7 frames
     * Linha 8: Vitória (VICTORY) - 7 frames
     */
    private void configurarFramesPersonagens() {
        // Chunli: configuração com sprite sheet completo (8x7)
        // Sprite sheet do Chunli tem 8 linhas x 7 colunas (PADRÃO UNIVERSAL)
        Personagem chunli = catalogo[2];
        chunli.spriteSheetPath = "/img/sprite_sheet/chunli.PNG";
        chunli.imgSelecao = "/img/players/chunli.jpeg";
        chunli.colunasAnimacao = 7;  // 7 colunas no sprite sheet
        chunli.linhasAnimacao = 8;   // 8 linhas no sprite sheet
        chunli.velocidadeFrames = 8; // Velocidade da animação

        // ===== NOVA ESTRUTURA (8 LINHAS x 7 COLUNAS) =====
        // Linha 1: Parado (IDLE) - 7 frames
        chunli.linhaParado = 0;
        chunli.colunaParado = 0;
        chunli.numFramesParado = 7;

        // Linha 2: Andando (WALK) - 7 frames
        chunli.linhaAndando = 1;
        chunli.colunaAndando = 0;
        chunli.numFramesAndando = 7;

        // Linha 3: Pulando (JUMP) - 7 frames
        chunli.linhaPulo = 2;
        chunli.colunaPulo = 0;
        chunli.numFramesPulo = 7;

        // Linha 4: Ataque Simples (ATTACK) - 7 frames
        chunli.linhaAtaque = 3;
        chunli.colunaAtaque = 0;
        chunli.numFramesAtaque = 7;

        // Linha 5: Ataque Especial (SPECIAL) - 7 frames
        chunli.linhaEspecial = 4;
        chunli.colunaEspecial = 0;
        chunli.numFramesEspecial = 7;

        // Linha 6: Projétil (PROJECTILE) - 4 frames (colunas 0-3)
        chunli.linhaProjetil = 5;
        chunli.colunaProjetil = 0;
        chunli.numFramesProjetil = 4;

        // Linha 7: Dano (HIT) - 7 frames
        chunli.linhaDano = 6;
        chunli.colunaDano = 0;
        chunli.numFramesDano = 7;

        // Linha 8: Vitória (VICTORY) - 7 frames (toda a sequência para movimento fluido)
        chunli.linhaVitoria = 7;
        chunli.colunaVitoria = 0;
        chunli.numFramesVitoria = 7;

        // ===== EFEITOS SONOROS - CHUN-LI =====
        chunli.configurarEfeitosSonoros(
            "/musics/chunli/chunli_attack.aiff",   // Som de ataque
            "/musics/chunli/chunli_special.aiff",  // Som de especial
            "/musics/chunli/chunli_hit.aiff",      // Som ao receber dano
            "/musics/chunli/chunli_intro.aiff",    // Som de entrada
            "/musics/chunli/chunli_victory.aiff",  // Som de vitória
            "/musics/chunli/chunli_jump.aiff"      // Som de pulo
        );

        // Garnet: configuração com sprite sheet completo (8x7)
        // Sprite sheet do Garnet tem 8 linhas x 7 colunas (PADRÃO UNIVERSAL)
        Personagem garnet = catalogo[0];
        garnet.spriteSheetPath = "/img/sprite_sheet/garnet.PNG";
        garnet.imgSelecao = "/img/players/garnet_palyer.jpeg";
        garnet.colunasAnimacao = 7;  // 7 colunas no sprite sheet
        garnet.linhasAnimacao = 8;   // 8 linhas no sprite sheet
        garnet.velocidadeFrames = 8; // Velocidade da animação

        // ===== NOVA ESTRUTURA (8 LINHAS x 7 COLUNAS) =====
        // Linha 1: Parado (IDLE) - 7 frames
        garnet.linhaParado = 0;
        garnet.colunaParado = 0;
        garnet.numFramesParado = 7;

        // Linha 2: Andando (WALK) - 7 frames
        garnet.linhaAndando = 1;
        garnet.colunaAndando = 0;
        garnet.numFramesAndando = 7;

        // Linha 3: Pulando (JUMP) - 7 frames
        garnet.linhaPulo = 2;
        garnet.colunaPulo = 0;
        garnet.numFramesPulo = 7;

        // Linha 4: Ataque Simples (ATTACK) - 7 frames
        garnet.linhaAtaque = 3;
        garnet.colunaAtaque = 0;
        garnet.numFramesAtaque = 7;

        // Linha 5: Ataque Especial (SPECIAL) - 7 frames
        garnet.linhaEspecial = 4;
        garnet.colunaEspecial = 0;
        garnet.numFramesEspecial = 7;

        // Linha 6: Projétil (PROJECTILE) - 3 frames (colunas 0-2) - Garnet tem apenas 3
        garnet.linhaProjetil = 5;
        garnet.colunaProjetil = 0;
        garnet.numFramesProjetil = 3;

        // Linha 7: Dano (HIT) - 7 frames
        garnet.linhaDano = 6;
        garnet.colunaDano = 0;
        garnet.numFramesDano = 7;

        // Linha 8: Vitória (VICTORY) - 7 frames (toda a sequência para movimento fluido)
        garnet.linhaVitoria = 7;
        garnet.colunaVitoria = 0;
        garnet.numFramesVitoria = 7;

        // ===== EFEITOS SONOROS - GARNET =====
        garnet.configurarEfeitosSonoros(
            "/musics/garnet/garnet_attack.aiff",   // Som de ataque
            "/musics/garnet/garnet_special.aiff",  // Som de especial
            "/musics/garnet/garnet_hit.aiff",      // Som ao receber dano
            "/musics/garnet/garnet_intro.aiff",    // Som de entrada
            "/musics/garnet/garnet_victory.aiff",  // Som de vitória
            "/musics/garnet/garnet_jump.aiff"      // Som de pulo
        );

        // Steven: configuração com sprite sheet completo (8x7)
        // Sprite sheet do Steven tem 8 linhas x 7 colunas
        Personagem steven = catalogo[1];
        steven.spriteSheetPath = "/img/sprite_sheet/steven.PNG";
        steven.imgSelecao = "/img/players/steven_player.jpeg";
        steven.colunasAnimacao = 7;  // 7 colunas no sprite sheet
        steven.linhasAnimacao = 8;   // 8 linhas no sprite sheet
        steven.velocidadeFrames = 8; // Velocidade da animação
        steven.escalaProjetil = 0.75f; // Projétil igual ao tamanho da Garnet (75% do tamanho padrão)

        // ===== NOVA ESTRUTURA (8 LINHAS x 7 COLUNAS) =====
        // Linha 1: Parado (IDLE) - 7 frames
        steven.linhaParado = 0;
        steven.colunaParado = 0;
        steven.numFramesParado = 7;

        // Linha 2: Andando (WALK) - 7 frames
        steven.linhaAndando = 1;
        steven.colunaAndando = 0;
        steven.numFramesAndando = 7;

        // Linha 3: Pulando (JUMP) - 7 frames
        steven.linhaPulo = 2;
        steven.colunaPulo = 0;
        steven.numFramesPulo = 7;

        // Linha 4: Ataque Simples (ATTACK) - 7 frames
        steven.linhaAtaque = 3;
        steven.colunaAtaque = 0;
        steven.numFramesAtaque = 7;

        // Linha 5: Ataque Especial (SPECIAL) - 7 frames
        steven.linhaEspecial = 4;
        steven.colunaEspecial = 0;
        steven.numFramesEspecial = 7;

        // Linha 6: Projétil (PROJECTILE) - 4 frames (colunas 0-3)
        steven.linhaProjetil = 5;
        steven.colunaProjetil = 0;
        steven.numFramesProjetil = 4;

        // Linha 7: Dano (HIT) - 7 frames
        steven.linhaDano = 6;
        steven.colunaDano = 0;
        steven.numFramesDano = 7;

        // Linha 8: Vitória (VICTORY) - 7 frames (toda a sequência para movimento fluido)
        steven.linhaVitoria = 7;
        steven.colunaVitoria = 0;
        steven.numFramesVitoria = 7;

        // ===== EFEITOS SONOROS - STEVEN =====
        steven.configurarEfeitosSonoros(
            "/musics/steven/steven_attack.aiff",   // Som de ataque
            "/musics/steven/steven_special.aiff",  // Som de especial
            "/musics/steven/steven_hit.aiff",      // Som ao receber dano
            "/musics/steven/steven_intro.aiff",    // Som de entrada
            "/musics/steven/steven_victory.aiff",  // Som de vitória
            "/musics/steven/steven_jump.aiff"      // Som de pulo
        );

        // Capitão América: configuração com sprite sheet completo (8x7)
        // Sprite sheet do Capitão América tem 8 linhas x 7 colunas
        Personagem capitao = catalogo[3];
        capitao.spriteSheetPath = "/img/sprite_sheet/capitao_america.PNG";
        capitao.imgSelecao = "/img/players/capitao_america_player.jpeg";
        capitao.colunasAnimacao = 7;  // 7 colunas no sprite sheet
        capitao.linhasAnimacao = 8;   // 8 linhas no sprite sheet
        capitao.velocidadeFrames = 8; // Velocidade da animação

        // ===== NOVA ESTRUTURA (8 LINHAS x 7 COLUNAS) =====
        // Linha 1: Parado (IDLE) - 7 frames
        capitao.linhaParado = 0;
        capitao.colunaParado = 0;
        capitao.numFramesParado = 7;

        // Linha 2: Andando (WALK) - 7 frames
        capitao.linhaAndando = 1;
        capitao.colunaAndando = 0;
        capitao.numFramesAndando = 7;

        // Linha 3: Pulando (JUMP) - 7 frames
        capitao.linhaPulo = 2;
        capitao.colunaPulo = 0;
        capitao.numFramesPulo = 7;

        // Linha 4: Ataque Simples (ATTACK) - 7 frames
        capitao.linhaAtaque = 3;
        capitao.colunaAtaque = 0;
        capitao.numFramesAtaque = 7;

        // Linha 5: Ataque Especial (SPECIAL) - 7 frames
        capitao.linhaEspecial = 4;
        capitao.colunaEspecial = 0;
        capitao.numFramesEspecial = 7;

        // Linha 6: Projétil (PROJECTILE) - 4 frames (colunas 0-3)
        capitao.linhaProjetil = 5;
        capitao.colunaProjetil = 0;
        capitao.numFramesProjetil = 4;

        // Linha 7: Dano (HIT) - 7 frames
        capitao.linhaDano = 6;
        capitao.colunaDano = 0;
        capitao.numFramesDano = 7;

        // Linha 8: Vitória (VICTORY) - 7 frames (toda a sequência para movimento fluido)
        capitao.linhaVitoria = 7;
        capitao.colunaVitoria = 0;
        capitao.numFramesVitoria = 7;

        // ===== EFEITOS SONOROS - CAPITÃO AMÉRICA =====
        capitao.configurarEfeitosSonoros(
            "/musics/capitao_america/capitao_america_attack.aiff",   // Som de ataque
            "/musics/capitao_america/capitao_america_special.aiff",  // Som de especial
            "/musics/capitao_america/capitao_america_hit.aiff",      // Som ao receber dano
            "/musics/capitao_america/capitao_america_intro.aiff",    // Som de entrada
            "/musics/capitao_america/capitao_america_victory.aiff",  // Som de vitória
            "/musics/capitao_america/capitao_america_jump.aiff"      // Som de pulo
        );
    }
}

