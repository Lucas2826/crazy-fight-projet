package lutaVS;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class TelaResultado extends JPanel {
    private JogoLuta main;
    private Personagem p1, p2;
    private Cenario cenario;

    public TelaResultado(JogoLuta main, Personagem p1, Personagem p2, Cenario cenario, String vencedor) {
        this.main = main;
        this.p1 = p1;
        this.p2 = p2;
        this.cenario = cenario;

        // Para a música ao exibir a tela de resultado
        if (cenario != null) {
            cenario.pararMusica();
        }

        setPreferredSize(new Dimension(1000, 700));
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(10, 10, 30));

        // Título com o vencedor
        JLabel titulo = new JLabel(vencedor, SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 50));
        titulo.setForeground(new Color(255, 215, 0));
        titulo.setBorder(new EmptyBorder(50, 0, 40, 0)); // Aumentado de 30, 0, 20, 0
        add(titulo, BorderLayout.NORTH);

        // Painel central vazio
        JPanel painelCentral = new JPanel();
        painelCentral.setBackground(new Color(10, 10, 30));
        add(painelCentral, BorderLayout.CENTER);

        // Painel inferior com os botões organizados verticalmente
        JPanel painelBotoes = new JPanel(new GridLayout(3, 1, 0, 20)); // Aumentado espaçamento de 15
        painelBotoes.setBackground(new Color(10, 10, 30));
        painelBotoes.setBorder(new EmptyBorder(40, 280, 70, 280)); // Aumentado de 30, 300, 50, 300

        // Botão Revanche
        JButton btnRevanche = new JButton("REVANCHE");
        btnRevanche.setFont(new Font("Arial", Font.BOLD, 24));
        btnRevanche.setBackground(new Color(0, 150, 0));
        btnRevanche.setForeground(Color.WHITE);
        btnRevanche.setFocusPainted(false);
        btnRevanche.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        btnRevanche.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRevanche.addActionListener(e -> main.iniciarCombateFinal(p1, p2, cenario));
        painelBotoes.add(btnRevanche);

        // Botão Voltar à Seleção
        JButton btnSelecao = new JButton("SELEÇÃO");
        btnSelecao.setFont(new Font("Arial", Font.BOLD, 24));
        btnSelecao.setBackground(new Color(0, 100, 200));
        btnSelecao.setForeground(Color.WHITE);
        btnSelecao.setFocusPainted(false);
        btnSelecao.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        btnSelecao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSelecao.addActionListener(e -> main.irParaSelecao());
        painelBotoes.add(btnSelecao);

        // Botão Menu Principal
        JButton btnMenu = new JButton("MENU");
        btnMenu.setFont(new Font("Arial", Font.BOLD, 24));
        btnMenu.setBackground(new Color(150, 0, 0));
        btnMenu.setForeground(Color.WHITE);
        btnMenu.setFocusPainted(false);
        btnMenu.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        btnMenu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnMenu.addActionListener(e -> main.voltarParaInicio());
        painelBotoes.add(btnMenu);

        add(painelBotoes, BorderLayout.SOUTH);
    }
}
