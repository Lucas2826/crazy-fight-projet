package lutaVS;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class TelaTutorial extends JPanel {
    private JogoLuta main;
    private int largura = 1000;
    private int altura = 700;
    private JButton botaoVoltar;
    private Image imagemTutorial;
    private GerenciadorAudio musicaTela;

    public TelaTutorial(JogoLuta main) {
        this.main = main;
        setPreferredSize(new Dimension(largura, altura));
        setBackground(new Color(10, 10, 30));
        setLayout(new BorderLayout());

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

        // Carrega a imagem do tutorial
        try {
            imagemTutorial = new ImageIcon(getClass().getResource("/img/tutorial/tutorial.jpeg")).getImage();
        } catch (Exception e) {
            System.err.println("❌ Erro ao carregar imagem do tutorial: " + e.getMessage());
        }

        // Painel para o botão voltar
        JPanel painelBotao = new JPanel();
        painelBotao.setBackground(new Color(10, 10, 30));
        painelBotao.setBorder(BorderFactory.createEmptyBorder(10, 0, 15, 20));

        botaoVoltar = new JButton("← VOLTAR");
        botaoVoltar.setFont(new Font("Arial", Font.BOLD, 16));
        botaoVoltar.setForeground(Color.WHITE);
        botaoVoltar.setBackground(new Color(100, 0, 0));
        botaoVoltar.setFocusPainted(false);
        botaoVoltar.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
        botaoVoltar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        botaoVoltar.addActionListener(e -> main.voltarParaInicio());
        
        painelBotao.add(botaoVoltar, BorderLayout.EAST);
        add(painelBotao, BorderLayout.SOUTH);

        // Painel de conteúdo com a imagem
        JPanel painelTopo = new JPanel();
        painelTopo.setBackground(new Color(10, 10, 30));
        painelTopo.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));

        JLabel titulo = new JLabel("TUTORIAL - GUIA DE CONTROLES", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 40));
        titulo.setForeground(new Color(255, 100, 100));
        painelTopo.add(titulo);
        add(painelTopo, BorderLayout.NORTH);

        // Painel com a imagem do tutorial
        JPanel painelImagem = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (imagemTutorial != null) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

                    // Calcula dimensões mantendo proporção
                    int imgWidth = imagemTutorial.getWidth(null);
                    int imgHeight = imagemTutorial.getHeight(null);
                    int panelWidth = getWidth();
                    int panelHeight = getHeight();

                    // Calcula escala para caber na tela mantendo proporção
                    double scale = Math.min((double) panelWidth / imgWidth, (double) panelHeight / imgHeight);
                    int scaledWidth = (int) (imgWidth * scale);
                    int scaledHeight = (int) (imgHeight * scale);

                    // Centraliza a imagem
                    int x = (panelWidth - scaledWidth) / 2;
                    int y = (panelHeight - scaledHeight) / 2;

                    g2.drawImage(imagemTutorial, x, y, scaledWidth, scaledHeight, null);
                }
            }
        };
        painelImagem.setBackground(new Color(10, 10, 30));

        // Adiciona scroll caso a imagem seja muito grande
        JScrollPane scrollPane = new JScrollPane(painelImagem);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBackground(new Color(10, 10, 30));
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // Estilizar scrollbar
        scrollPane.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(100, 150, 200);
                this.trackColor = new Color(20, 20, 40);
            }
        });

        add(scrollPane, BorderLayout.CENTER);
    }
}
