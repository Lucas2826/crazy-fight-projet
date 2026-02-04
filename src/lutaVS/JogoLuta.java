package lutaVS;

import javax.swing.*;
import java.awt.*;

public class JogoLuta extends JFrame {
    private CardLayout cardLayout = new CardLayout();
    private JPanel container = new JPanel(cardLayout);

    public JogoLuta() {
        setTitle("Crazy Fight - Multiverses Edition");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        // Adiciona a tela inicial
        container.add(new TelaInicial(this), "INICIAL");
        
        add(container);
        cardLayout.show(container, "INICIAL");

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // Navega para a tela de seleção de personagens
    public void irParaSelecao() {
        container.add(new TelaSelecao(this), "SELECAO");
        cardLayout.show(container, "SELECAO");
    }

    // Navega para a tela de tutorial
    public void irParaTutorial() {
        container.add(new TelaTutorial(this), "TUTORIAL");
        cardLayout.show(container, "TUTORIAL");
    }

    // Volta para a tela inicial
    public void voltarParaInicio() {
        container.add(new TelaInicial(this), "INICIAL");
        cardLayout.show(container, "INICIAL");
    }

    // Passo 1: Recebe os chars e manda escolher o cenário
    public void irParaCenario(Personagem p1, Personagem p2) {
        TelaCenario telaCen = new TelaCenario(this, p1, p2);
        container.add(telaCen, "CENARIO");
        cardLayout.show(container, "CENARIO");
    }

    // Passo 2: Recebe tudo e cria a Arena
    public void iniciarCombateFinal(Personagem p1, Personagem p2, Cenario cenario) {
        ArenaLuta arena = new ArenaLuta(this, p1, p2, cenario);
        container.add(arena, "ARENA");
        cardLayout.show(container, "ARENA");
        arena.requestFocusInWindow();
    }

    // Navega para a tela de resultado
    public void irParaResultado(Personagem p1, Personagem p2, Cenario cenario, String vencedor) {
        TelaResultado telaResultado = new TelaResultado(this, p1, p2, cenario, vencedor);
        container.add(telaResultado, "RESULTADO");
        cardLayout.show(container, "RESULTADO");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(JogoLuta::new);
    }
}