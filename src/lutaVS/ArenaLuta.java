package lutaVS;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.HashSet;
import java.util.Set;

public class ArenaLuta extends JPanel implements ActionListener {
    // Limites da arena
    private static final int LARGURA_ARENA = 1000; // Aumentado de 800 para 1000
    private static final int ALTURA_ARENA = 600;
    private static final int CHAO_Y = 480; // Posição Y do chão (ajustado para mais abaixo)
    private static final int LIMITE_ESQUERDO = 0;
    private static final int LIMITE_SUPERIOR = 0;
    
    private Timer timer;
    private Lutador p1, p2;
    private Cenario cenarioAtual;
    private Set<Integer> teclasAtivas = new HashSet<>();
    private JogoLuta main;
    private String mensagemKO = "";
    private Personagem personagem1, personagem2;
    private boolean lutaTerminou = false;
    private int contadorFimLuta = 0;
    private static final int ATRASO_RESULTADO = 180; // 3 segundos (60 fps * 3)
    
    // ===== ANIMAÇÃO DE VITÓRIA =====
    private boolean mostrouAnimacaoVitoria = false;
    private int contadorAnimacaoVitoria = 0;
    private static final int DURACAO_ANIMACAO_VITORIA = 180; // ~3 segundos (60 fps * 3) - Tempo extra para animação

    // ===== COUNTDOWN INICIAL (3 FASES) COM DURAÇÕES DINÂMICAS =====
    private enum FaseInicial { INTRO_P1, INTRO_P2, COUNTDOWN, LUTAR }
    private FaseInicial faseAtual = FaseInicial.INTRO_P1;
    private int contadorFase = 0;
    private int duraçãoIntroP1;  // Duração dinâmica do intro P1 (em frames)
    private int duraçãoIntroP2;  // Duração dinâmica do intro P2 (em frames)
    private static final int DURACAO_COUNTDOWN = 180; // 3 segundos (60 fps * 3)
    private static final int FRAMES_POR_NUMERO = 60; // 1 segundo por número
    private int countdownNumero = 3; // 3, 2, 1, Lutem!

    // ===== MAPA DE DURAÇÕES DE ÁUDIO REAL (em segundos) =====
    private static final java.util.Map<String, Double> DURACAO_INTRO_SEGUNDOS = new java.util.HashMap<>();
    static {
        // Durações dos áudios de intro
        DURACAO_INTRO_SEGUNDOS.put("Chun-Li", 1.52);     // chunli_intro.aiff = 1.524979s
        DURACAO_INTRO_SEGUNDOS.put("Steven", 5.0);       // Duração aumentada para 3s para tocar a frase completa
        DURACAO_INTRO_SEGUNDOS.put("Garnet", 5.0);       // Ajustado para mesmo tempo do Capitão América
        DURACAO_INTRO_SEGUNDOS.put("Capitão América", 2.0); // Padrão: 2 segundos
    }

    private boolean p1Andando = false, p2Andando = false;

    // ===== CONTROLE DE ATAQUES - EVITA MANTER PRESSIONADO =====
    private Set<Integer> teclasJaProcessadas = new HashSet<>(); // Teclas que já foram processadas neste pressionamento

    // ===== SISTEMA DE ROUNDS (BALANCEAMENTO) =====
    private static final int TEMPO_ROUND = 90; // AUMENTADO: 20s → 45s (mais tempo estratégico)
    private int tempoRestante = TEMPO_ROUND; // Tempo em segundos
    private int framesContados = 0; // Para contar frames e decrementar segundos
    private static final int FRAMES_POR_SEGUNDO = 60; // 60 FPS

    private int roundAtual = 1;
    private static final int MAX_ROUNDS = 3; // Melhor de 3
    private int vitoriasP1 = 0;
    private int vitoriasP2 = 0;

    private boolean roundTerminou = false;
    private int contadorFimRound = 0;
    private static final int ATRASO_NOVO_ROUND = 90; // 2 segundos entre rounds
    private String mensagemRound = "";

    // ===== CONSTANTES DE BALANCEAMENTO DE ENERGIA E DANO =====
    // Carregamento passivo: 20 pontos a cada 5 segundos (300 frames)
    private static final int ENERGIA_PASSIVA_POR_CICLO = 20;
    private static final int FRAMES_CARREGAMENTO_PASSIVO = 300; // 5 segundos

    // Ganhos de energia por ações
    private static final int ENERGIA_AO_ACERTAR_ATAQUE = 15;
    private static final int ENERGIA_AO_RECEBER_DANO = 5;
    private static final int ENERGIA_CUSTO_ESPECIAL = 100;

    // Dano
    private static final int DANO_PROJETIL = 20;

    // Cooldowns (em frames)
    private static final int COOLDOWN_ATAQUE = 20;
    private static final int COOLDOWN_ESPECIAL = 15;
    private static final int COOLDOWN_DANO = 12;

    public ArenaLuta(JogoLuta main, Personagem char1, Personagem char2, Cenario cenario) {
        this.main = main;
        this.cenarioAtual = cenario;
        this.personagem1 = char1;
        this.personagem2 = char2;
        setPreferredSize(new Dimension(LARGURA_ARENA, ALTURA_ARENA));
        setDoubleBuffered(true); // smoother rendering

        p1 = new Lutador(150, CHAO_Y, char1, true); // Ajustado de 100 para 150
        p2 = new Lutador(700, CHAO_Y, char2, false); // Ajustado de 600 para 700

        // Aplicar escala aos personagens para ficar mais proporcional com o cenário
        p1.setScale(1.75f); // 75% maior (35% da altura da tela)
        p2.setScale(1.75f); // 75% maior (35% da altura da tela)

        // ===== CALCULAR DURAÇÕES DE INTRO BASEADO NO ÁUDIO REAL =====
        duraçãoIntroP1 = calcularFramesIntro(char1.nome);
        duraçãoIntroP2 = calcularFramesIntro(char2.nome);

        timer = new Timer(16, this);
        timer.start();

        // Reproduz a música de ambientação do cenário
        if (cenario != null) {
            cenario.reproduzirMusica();
            // Configura o volume para -15dB (nível de ambientação)
            cenario.setVolume(-15f);
        }

        // Sons de entrada dos personagens serão tocados após o countdown

        // Configure key handling on the panel
        setFocusable(true);
        // request focus when the panel is added/shown
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0) {
                if (isShowing()) {
                    requestFocusInWindow();
                }
            }
        });

        addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                teclasAtivas.add(e.getKeyCode());

                // Para teclas de ataque e especial, processar apenas uma vez
                int codigo = e.getKeyCode();
                if ((codigo == KeyEvent.VK_J || codigo == KeyEvent.VK_L ||
                     codigo == KeyEvent.VK_NUMPAD1 || codigo == KeyEvent.VK_NUMPAD3)
                    && !teclasJaProcessadas.contains(codigo)) {
                    teclasJaProcessadas.add(codigo);

                    // Executar o ataque imediatamente
                    if (codigo == KeyEvent.VK_J) p1.atacar();
                    if (codigo == KeyEvent.VK_L) p1.usarEspecial();
                    if (codigo == KeyEvent.VK_NUMPAD1) p2.atacar();
                    if (codigo == KeyEvent.VK_NUMPAD3) p2.usarEspecial();
                }
            }

            public void keyReleased(KeyEvent e) {
                teclasAtivas.remove(e.getKeyCode());
                teclasJaProcessadas.remove(e.getKeyCode()); // Remove da lista de processadas
            }
        });
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        // ===== GERENCIAMENTO DAS FASES INICIAIS =====
        if (faseAtual != FaseInicial.LUTAR) {
            contadorFase++;

            switch (faseAtual) {
                case INTRO_P1:
                    // Toca o áudio do P1 no primeiro frame
                    if (contadorFase == 1) {
                        p1.tocarSomIntro();
                    }
                    // Após a duração real do áudio, passa para intro do P2
                    if (contadorFase >= duraçãoIntroP1) {
                        faseAtual = FaseInicial.INTRO_P2;
                        contadorFase = 0;
                    }
                    break;

                case INTRO_P2:
                    // Toca o áudio do P2 no primeiro frame
                    if (contadorFase == 1) {
                        p2.tocarSomIntro();
                    }
                    // Após a duração real do áudio, passa para o countdown
                    if (contadorFase >= duraçãoIntroP2) {
                        faseAtual = FaseInicial.COUNTDOWN;
                        contadorFase = 0;
                        countdownNumero = 3;
                    }
                    break;

                case COUNTDOWN:
                    // Calcula o número atual do countdown (3, 2, 1)
                    int framesTotais = DURACAO_COUNTDOWN - contadorFase;
                    int novoNumero = Math.max(0, (framesTotais / FRAMES_POR_NUMERO));
                    if (novoNumero != countdownNumero && novoNumero > 0) {
                        countdownNumero = novoNumero;
                    }

                    // Após 3 segundos, mostra "LUTEM!" e inicia a luta
                    if (contadorFase >= DURACAO_COUNTDOWN) {
                        faseAtual = FaseInicial.LUTAR;
                        countdownNumero = 0;
                    }
                    break;
            }

            repaint();
            return; // Não processa nada enquanto está nas fases iniciais
        }

        if (!lutaTerminou && !roundTerminou) {
            // Atualiza o timer
            framesContados++;
            if (framesContados >= FRAMES_POR_SEGUNDO) {
                framesContados = 0;
                tempoRestante--;

                // Se o tempo acabou, termina o round
                if (tempoRestante <= 0) {
                    finalizarRoundPorTempo();
                }
            }

            processarComandos();
            p1.atualizar(CHAO_Y, LIMITE_SUPERIOR);
            p2.atualizar(CHAO_Y, LIMITE_SUPERIOR);
            p1.resetarFlagasColisao(); // Reset flags de colisão
            p2.resetarFlagasColisao();
            resolverColisao();
            verificarColisao();
        }
        
        // Se o round terminou, aguarda antes de iniciar o próximo
        if (roundTerminou) {
            contadorFimRound++;
            if (contadorFimRound >= ATRASO_NOVO_ROUND) {
                iniciarNovoRound();
            }
        }

        // Se a luta terminou, aguarda a animação de vitória executar
        if (lutaTerminou && !mostrouAnimacaoVitoria) {
            contadorAnimacaoVitoria++;

            // Depois que a animação de vitória termina, mostra a mensagem
            if (contadorAnimacaoVitoria >= DURACAO_ANIMACAO_VITORIA) {
                mostrouAnimacaoVitoria = true;
                mensagemKO = determinarVencedorFinal();
                System.out.println("✓ Animação de vitória terminou! Mostrando mensagem de vitória: " + mensagemKO);
            }
        }
        
        // Se a luta terminou E a mensagem foi mostrada, aguarda e depois vai para resultado
        if (mostrouAnimacaoVitoria && !mensagemKO.isEmpty()) {
            contadorFimLuta++;
            if (contadorFimLuta >= ATRASO_RESULTADO) {
                timer.stop();
                // Para a música do cenário ao terminar a luta
                if (cenarioAtual != null) {
                    cenarioAtual.pararMusica();
                }
                String vencedor = determinarVencedorFinal();
                main.irParaResultado(personagem1, personagem2, cenarioAtual, vencedor);
            }
        }
        
        repaint();
    }
    
    // Resolve colisões entre personagens, separando-os se estiverem sobrepostos
    private void resolverColisao() {
        if (p1 == null || p2 == null) return;
        
        // Se algum dos dois está no ar, permite passar por cima
        if (!p1.isNoChao() || !p2.isNoChao()) {
            return;
        }

        // Obtém a largura real do painel para o limite direito
        int limiteDireito = getWidth();
        
        // Verifica se os personagens estão colidindo
        if (p1.colideCom(p2)) {
            // Calcula o centro de cada personagem
            int centro1 = p1.x + p1.largura / 2;
            int centro2 = p2.x + p2.largura / 2;
            
            // Calcula o overlap (sobreposição)
            Rectangle bounds1 = p1.getBounds();
            Rectangle bounds2 = p2.getBounds();
            Rectangle intersection = bounds1.intersection(bounds2);
            
            if (intersection.width > 0) {
                // Determina a direção de separação baseada na posição dos centros
                int empurrao = (intersection.width / 2) + 1;
                
                if (centro1 < centro2) {
                    // P1 está à esquerda, empurra P1 para esquerda e P2 para direita
                    p1.x -= empurrao;
                    p2.x += empurrao;
                } else {
                    // P1 está à direita, empurra P1 para direita e P2 para esquerda
                    p1.x += empurrao;
                    p2.x -= empurrao;
                }
                
                // Garante que nenhum personagem saia dos limites após a separação
                if (p1.x < LIMITE_ESQUERDO) p1.x = LIMITE_ESQUERDO;
                if (p1.x + p1.largura > limiteDireito) p1.x = limiteDireito - p1.largura;
                if (p2.x < LIMITE_ESQUERDO) p2.x = LIMITE_ESQUERDO;
                if (p2.x + p2.largura > limiteDireito) p2.x = limiteDireito - p2.largura;
            }
        }
    }

    private void processarComandos() {
        p1Andando = false; p2Andando = false;
        
        // Obtém a largura real do painel para o limite direito
        int limiteDireito = getWidth();

        // Comandos P1 (movimento e pulo continuam funcionando com tecla mantida)
        if (teclasAtivas.contains(KeyEvent.VK_A)) { p1.moverComColisao(-1, p2, LIMITE_ESQUERDO, limiteDireito); p1Andando = true; }
        if (teclasAtivas.contains(KeyEvent.VK_D)) { p1.moverComColisao(1, p2, LIMITE_ESQUERDO, limiteDireito); p1Andando = true; }
        if (teclasAtivas.contains(KeyEvent.VK_W)) p1.pular();
        // J e L agora processados no KeyListener (evita manter pressionado)

        // Comandos P2 (movimento e pulo continuam funcionando com tecla mantida)
        if (teclasAtivas.contains(KeyEvent.VK_LEFT)) { p2.moverComColisao(-1, p1, LIMITE_ESQUERDO, limiteDireito); p2Andando = true; }
        if (teclasAtivas.contains(KeyEvent.VK_RIGHT)) { p2.moverComColisao(1, p1, LIMITE_ESQUERDO, limiteDireito); p2Andando = true; }
        if (teclasAtivas.contains(KeyEvent.VK_UP)) p2.pular();
        // Numpad1 e Numpad3 agora processados no KeyListener (evita manter pressionado)
    }

    private void verificarColisao() {
        // Colisão de Soco P1 -> P2 (melhorada + sistema de dominância)
        if (p1 != null && p2 != null) {
            if (p1.atacando && !p1.isAtaqueProcessado()) {
                Rectangle hitboxAtaqueP1 = p1.getHitboxAtaque();
                Rectangle hitboxP2 = p2.getBounds();

                // Verifica se as hitboxes se intersectam
                if (hitboxAtaqueP1.intersects(hitboxP2)) {
                    // Ativar efeito de dano no P2 (animação + feedback visual)
                    p2.receberDano(p1.forca);
                    p1.energia = Math.min(100, p1.energia + ENERGIA_AO_ACERTAR_ATAQUE);
                    p1.setAtaqueProcessado(true); // Marca como processado

                    // Registra soco acertado para sistema de recuperação de vida
                    p1.registrarSocoAcertado();

                    // SISTEMA DE DOMINÂNCIA: Se P1 ataca rápido, atordoa P2
                    if (p1.ataqueRapido() && !p2.atordoado) {
                        p2.atordoar();
                        System.out.println("⚡ " + p1.nome + " dominou com combo rápido!");
                    }
                }
            }

            // Colisão de Projétil P1 -> P2 (melhorada: hitbox expandida)
            if (p1.projetil != null && p1.projetil.ativo && !p1.isProjetilProcessado() && p2.getBounds() != null) {
                Rectangle hitboxProjetilExpandido = p1.projetil.getHitboxExpandido();
                if (hitboxProjetilExpandido.intersects(p2.getBounds())) {
                    // Ativar efeito de dano no P2 (animação + feedback visual)
                    p2.receberDano(DANO_PROJETIL);
                    p1.energia = Math.min(100, p1.energia + ENERGIA_AO_ACERTAR_ATAQUE);
                    p1.projetil.ativo = false;
                    p1.setProjetilProcessado(true); // Marca projétil como processado
                    System.out.println("✓ Projétil P1 acertou P2! Dano: " + DANO_PROJETIL + " | P2 ativou animação de dano");
                }
            }

            // Colisão de Soco P2 -> P1 (melhorada)
            if (p2.atacando && !p2.isAtaqueProcessado()) {
                Rectangle hitboxAtaqueP2 = p2.getHitboxAtaque();
                Rectangle hitboxP1 = p1.getBounds();

                // Verifica se as hitboxes se intersectam
                if (hitboxAtaqueP2.intersects(hitboxP1)) {
                    // Ativar efeito de dano no P1 (animação + feedback visual)
                    p1.receberDano(p2.forca);
                    p2.energia = Math.min(100, p2.energia + ENERGIA_AO_ACERTAR_ATAQUE);
                    p2.setAtaqueProcessado(true); // Marca como processado

                    // Registra soco acertado para sistema de recuperação de vida
                    p2.registrarSocoAcertado();

                    // SISTEMA DE DOMINÂNCIA: Se P2 ataca rápido, atordoa P1
                    if (p2.ataqueRapido() && !p1.atordoado) {
                        p1.atordoar();
                        System.out.println("⚡ " + p2.nome + " dominou com combo rápido!");
                    }
                }
            }

            // Colisão de Projétil P2 -> P1 (melhorada: hitbox expandida)
            if (p2.projetil != null && p2.projetil.ativo && !p2.isProjetilProcessado() && p1.getBounds() != null) {
                Rectangle hitboxProjetilExpandido = p2.projetil.getHitboxExpandido();
                if (hitboxProjetilExpandido.intersects(p1.getBounds())) {
                    // Ativar efeito de dano no P1 (animação + feedback visual)
                    p1.receberDano(DANO_PROJETIL);
                    p2.energia = Math.min(100, p2.energia + ENERGIA_AO_ACERTAR_ATAQUE);
                    p2.projetil.ativo = false;
                    p2.setProjetilProcessado(true); // Marca projétil como processado
                    System.out.println("✓ Projétil P2 acertou P1! Dano: " + DANO_PROJETIL + " | P1 ativou animação de dano");
                }
            }

            // Verifica se alguém foi nocauteado (HP zerou)
            if (p1.hp <= 0 && !roundTerminou) {
                finalizarRound(p2.nome);
            } else if (p2.hp <= 0 && !roundTerminou) {
                finalizarRound(p1.nome);
            }
        }
    }

    // Finaliza o round quando o tempo acaba
    private void finalizarRoundPorTempo() {
        if (p1.hp > p2.hp) {
            finalizarRound(p1.nome);
        } else if (p2.hp > p1.hp) {
            finalizarRound(p2.nome);
        } else {
            // Empate - ninguém ganha
            mensagemRound = "EMPATE!";
            roundTerminou = true;
            contadorFimRound = 0;
        }
    }

    // Finaliza o round e atribui vitória
    private void finalizarRound(String vencedorNome) {
        roundTerminou = true;
        contadorFimRound = 0;

        if (vencedorNome.equals(p1.nome)) {
            vitoriasP1++;
            mensagemRound = p1.nome + " VENCEU O ROUND!";
        } else {
            vitoriasP2++;
            mensagemRound = p2.nome + " VENCEU O ROUND!";
        }

        // Verifica se alguém ganhou a melhor de 3
        if (vitoriasP1 >= 2 || vitoriasP2 >= 2 || roundAtual >= MAX_ROUNDS) {
            // Luta terminou - Ativar animação de vitória
            lutaTerminou = true;
            mostrouAnimacaoVitoria = false;
            contadorAnimacaoVitoria = 0;

            // Ativar animação de vitória para o vencedor
            if (vencedorNome.equals(p1.nome)) {
                p1.setVitorioso(true);
                System.out.println(p1.nome + " ativou animação de vitória!");
            } else if (vencedorNome.equals(p2.nome)) {
                p2.setVitorioso(true);
                System.out.println(p2.nome + " ativou animação de vitória!");
            }
        }
    }

    // Inicia um novo round
    private void iniciarNovoRound() {
        if (lutaTerminou) return; // Não inicia novo round se a luta acabou

        roundAtual++;
        roundTerminou = false;
        contadorFimRound = 0;
        mensagemRound = "";

        // Reseta o timer
        tempoRestante = TEMPO_ROUND;
        framesContados = 0;

        // Reseta as posições e vida dos lutadores
        p1.x = 150; // Ajustado de 100 para 150
        p2.x = 700; // Ajustado de 600 para 700
        p1.y = CHAO_Y;
        p2.y = CHAO_Y;
        p1.hp = p1.baseHp;
        p2.hp = p2.baseHp;
        p1.energia = 0;
        p2.energia = 0;
        p1.velY = 0;
        p2.velY = 0;
        p1.atacando = false;
        p2.atacando = false;

        // Reseta contador de carregamento passivo
        p1.resetarCargamentoPassivo();
        p2.resetarCargamentoPassivo();

        // Reseta contador de socos para recuperação de vida
        p1.resetarContadorSocos();
        p2.resetarContadorSocos();

        // Desativa projéteis e reseta suas flags
        if (p1.projetil != null) {
            p1.projetil.ativo = false;
            p1.setProjetilProcessado(false);
        }
        if (p2.projetil != null) {
            p2.projetil.ativo = false;
            p2.setProjetilProcessado(false);
        }
    }

    // Determina o vencedor final da luta
    private String determinarVencedorFinal() {
        if (vitoriasP1 > vitoriasP2) {
            return p1.nome + " VENCEU! (" + vitoriasP1 + "-" + vitoriasP2 + ")";
        } else if (vitoriasP2 > vitoriasP1) {
            return p2.nome + " VENCEU! (" + vitoriasP2 + "-" + vitoriasP1 + ")";
        } else {
            // Empate geral - decide por HP final
            if (p1.hp > p2.hp) {
                return p1.nome + " VENCEU POR HP!";
            } else if (p2.hp > p1.hp) {
                return p2.nome + " VENCEU POR HP!";
            } else {
                return "EMPATE TOTAL!";
            }
        }
    }

    // Em ArenaLuta.java - paintComponent desenha o fundo e demais camadas

    @Override
    protected void paintComponent(Graphics g) {
        // 1. LIMPEZA: Apaga o frame anterior (evita rastros fantasmas)
        super.paintComponent(g);
        
        Graphics2D g2 = (Graphics2D) g;
        
        // Obtém o tamanho real do painel
        int largura = getWidth();
        int altura = getHeight();

        // 2. FUNDO: O cenário TEM que ser desenhado primeiro (atrás de tudo)
        if (cenarioAtual.imagem != null) {
            // O 'this' no final garante que o GIF anime
            g2.drawImage(cenarioAtual.imagem, 0, 0, largura, altura, this);
        } else {
            // Se não tiver imagem, usa cor sólida
            g2.setColor(cenarioAtual.corFundo);
            g2.fillRect(0, 0, largura, altura);
        }

        // 3. ELEMENTOS DO JOGO: Desenhados POR CIMA do fundo
        
        // Projéteis (ficam atrás dos bonecos ou na frente? Você decide. Aqui estão atrás)
        p1.projetil.desenhar(g2);
        p2.projetil.desenhar(g2);

        // Lutadores (Camada principal)
        desenharLutador(g2, p1, p1Andando);
        desenharLutador(g2, p2, p2Andando);

        // Efeitos de sangue (desenhados sobre os lutadores para maior impacto visual)
        p1.desenharEfeitoSangue(g2);
        p2.desenharEfeitoSangue(g2);

        // 4. INTERFACE (HUD): Desenhada POR CIMA de tudo (barras de vida)
        desenharHUD(g2);

        // 4.5. FASES INICIAIS (intro dos personagens e countdown)
        if (faseAtual != FaseInicial.LUTAR) {
            desenharFaseInicial(g2, largura, altura);
        }

        // 5. MENSAGEM DE ROUND (exibida entre rounds)
        if (!mensagemRound.isEmpty() && roundTerminou) {
            g2.setFont(new Font("Arial", Font.BOLD, 48));
            FontMetrics fm = g2.getFontMetrics();
            int msgX = (largura - fm.stringWidth(mensagemRound)) / 2;
            int msgY = altura / 2 - 80; // Movido mais para cima

            // Fundo semitransparente para melhor legibilidade
            int bgWidth = fm.stringWidth(mensagemRound) + 40;
            int bgHeight = fm.getHeight() + 20;
            int bgX = msgX - 20;
            int bgY = msgY - fm.getHeight() + 5;

            g2.setColor(new Color(0, 0, 0, 180));
            g2.fillRoundRect(bgX, bgY, bgWidth, bgHeight, 15, 15);

            g2.setColor(new Color(255, 215, 0, 150));
            g2.setStroke(new BasicStroke(2));
            g2.drawRoundRect(bgX, bgY, bgWidth, bgHeight, 15, 15);

            // Sombra preta
            g2.setColor(Color.BLACK);
            g2.drawString(mensagemRound, msgX + 2, msgY + 2);

            // Texto dourado
            g2.setColor(new Color(255, 215, 0));
            g2.drawString(mensagemRound, msgX, msgY);
        }

        // 6. MENSAGEM DE VITÓRIA FINAL (A camada mais alta de todas)
        if (!mensagemKO.isEmpty()) {
            g2.setFont(new Font("Arial", Font.BOLD, 50));
            FontMetrics fm = g2.getFontMetrics();
            int msgX = (largura - fm.stringWidth(mensagemKO)) / 2;
            int msgY = altura / 2 - 100; // Ajustado para melhor espaçamento

            // Fundo semitransparente grande para toda a mensagem
            int bgWidth = fm.stringWidth(mensagemKO) + 60;
            int bgHeight = fm.getHeight() * 3 + 40; // Espaço para mensagem + placar
            int bgX = msgX - 30;
            int bgY = msgY - fm.getHeight() + 5;

            g2.setColor(new Color(0, 0, 0, 200));
            g2.fillRoundRect(bgX, bgY, bgWidth, bgHeight, 20, 20);

            g2.setColor(new Color(255, 50, 50, 150));
            g2.setStroke(new BasicStroke(3));
            g2.drawRoundRect(bgX, bgY, bgWidth, bgHeight, 20, 20);

            // Sombra preta para ler melhor
            g2.setColor(Color.BLACK);
            g2.drawString(mensagemKO, msgX + 2, msgY + 2);

            // Texto vermelho
            g2.setColor(new Color(255, 50, 50));
            g2.drawString(mensagemKO, msgX, msgY);

            // Placar final - com espaçamento maior
            String placar = "Placar: " + vitoriasP1 + " - " + vitoriasP2;
            g2.setFont(new Font("Arial", Font.BOLD, 32));
            fm = g2.getFontMetrics();
            int placarX = (largura - fm.stringWidth(placar)) / 2;
            int placarY = msgY + 80; // Espaço bem definido abaixo da mensagem

            g2.setColor(Color.BLACK);
            g2.drawString(placar, placarX + 2, placarY + 2);
            g2.setColor(Color.WHITE);
            g2.drawString(placar, placarX, placarY);
        }
    }
    private void desenharLutador(Graphics2D g2, Lutador l, boolean andando) {
        if (l == null) return;
        Image img = l.getImagemAtual(andando);
        if (img != null) {
            if (l.olhandoDireita) {
                g2.drawImage(img, l.x, l.y, l.largura, l.altura, null);
            } else {
                g2.drawImage(img, l.x + l.largura, l.y, -l.largura, l.altura, null);
            }
        } else {
            // Fallback: desenha um retângulo colorido se a imagem não carregar
            g2.setColor(l.cor);
            g2.fillRect(l.x, l.y, l.largura, l.altura);
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(2));
            g2.drawRect(l.x, l.y, l.largura, l.altura);
            
            // Desenha nome do personagem
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 12));
            FontMetrics fm = g2.getFontMetrics();
            int textX = l.x + (l.largura - fm.stringWidth(l.nome)) / 2;
            int textY = l.y + ((l.altura - fm.getHeight()) / 2) + fm.getAscent();
            g2.drawString(l.nome, textX, textY);
        }
    }

    private void desenharHUD(Graphics2D g2) {
        if (p1 == null || p2 == null) return;
        
        // Configurações de renderização de qualidade
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Configurações de fonte
        Font fonteInfo = new Font("Arial", Font.BOLD, 14);
        Font fonteMenor = new Font("Arial", Font.PLAIN, 12);
        
        // Constantes de estilo
        int raioCantos = 12; // Raio para bordas arredondadas
        int x1Vida = 50;
        int y1Vida = 20;
        int larguraVida = 300;
        int alturaVida = 25;
        
        // ===== PLAYER 1 (Esquerda) =====
        desenharBarraVida(g2, x1Vida, y1Vida, larguraVida, alturaVida, p1, raioCantos);
        desenharBarraEnergia(g2, x1Vida, y1Vida + 35, larguraVida, 15, p1, raioCantos, fonteInfo, fonteMenor);

        // ===== PLAYER 2 (Direita) =====
        // Posiciona a barra no extremo direito da tela
        int larguraTela = getWidth();
        int x2Vida = larguraTela - larguraVida - 50; // 50 pixels de margem da direita
        desenharBarraVida(g2, x2Vida, y1Vida, larguraVida, alturaVida, p2, raioCantos);
        desenharBarraEnergia(g2, x2Vida, y1Vida + 35, larguraVida, 15, p2, raioCantos, fonteInfo, fonteMenor);

        // ===== MARCADORES DE VITÓRIA (Centralizados abaixo do timer) =====
        int centerX = larguraTela / 2;
        int yMarcadores = 110; // Posição abaixo do timer
        desenharMarcadoresVitoriacentro(g2, centerX, yMarcadores, vitoriasP1, vitoriasP2);

        // ===== TIMER E ROUND NO CENTRO =====
        desenharTimerERound(g2);
    }
    
    private void desenharBarraVida(Graphics2D g2, int x, int y, int largura, int altura, Lutador lutador, int raioCantos) {
        // Fundo preto arredondado
        g2.setColor(new Color(0, 0, 0, 200)); // Semi-transparente
        g2.fillRoundRect(x, y, largura, altura, raioCantos, raioCantos);
        
        // Calcula percentual de vida
        float percVida = (float) lutador.hp / lutador.baseHp;
        int larguVidaAtual = (int) (largura * percVida);
        
        // Gradiente de cor baseado na saúde
        Color corInicio, corFim;
        if (percVida > 0.5f) {
            // Verde para verde mais claro (Saúde alta)
            corInicio = new Color(0, 180, 0);
            corFim = new Color(100, 255, 100);
        } else if (percVida > 0.25f) {
            // Amarelo para laranja (Saúde média)
            corInicio = new Color(220, 180, 0);
            corFim = new Color(255, 200, 50);
        } else {
            // Vermelho para vermelho claro (Saúde baixa)
            corInicio = new Color(180, 0, 0);
            corFim = new Color(255, 100, 100);
        }
        
        // Criar gradiente linear horizontal
        GradientPaint gradiente = new GradientPaint(x, y, corInicio, x + larguVidaAtual, y, corFim, false);
        g2.setPaint(gradiente);
        g2.fillRoundRect(x, y, larguVidaAtual, altura, raioCantos, raioCantos);
        
        // Efeito de brilho/reflexo (linha branca fina no topo)
        g2.setColor(new Color(255, 255, 255, 100));
        g2.setStroke(new BasicStroke(1));
        g2.drawLine(x + 2, y + 1, x + larguVidaAtual - 2, y + 1);
        
        // Contorno branco arredondado
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(x, y, largura, altura, raioCantos, raioCantos);
        
        // Texto de HP (sobreposto e centralizado)
        String textoHP = lutador.hp + " / " + lutador.baseHp;
        Font fonteInfo = new Font("Arial", Font.BOLD, 14);
        g2.setFont(fonteInfo);
        FontMetrics fm = g2.getFontMetrics();
        int textX = x + (largura - fm.stringWidth(textoHP)) / 2;
        int textY = y + ((altura - fm.getHeight()) / 2) + fm.getAscent();
        
        // Sombra de texto
        g2.setColor(new Color(0, 0, 0, 150));
        g2.drawString(textoHP, textX + 1, textY + 1);
        
        // Texto principal branco
        g2.setColor(Color.WHITE);
        g2.drawString(textoHP, textX, textY);
    }
    
    private void desenharBarraEnergia(Graphics2D g2, int x, int y, int largura, int altura, Lutador lutador, int raioCantos, Font fonteInfo, Font fonteMenor) {
        // Fundo preto arredondado
        g2.setColor(new Color(0, 0, 0, 200));
        g2.fillRoundRect(x, y, largura, altura, raioCantos, raioCantos);
        
        // Calcula largura da barra de energia
        int largEneriaAtual = (int) (largura * (lutador.energia / 100f));
        
        // Gradiente de energia (azul ciano a azul brilhante)
        GradientPaint gradienteEnergia = new GradientPaint(x, y, new Color(0, 150, 200), x + largEneriaAtual, y, new Color(100, 220, 255), false);
        g2.setPaint(gradienteEnergia);
        g2.fillRoundRect(x, y, largEneriaAtual, altura, raioCantos / 2, raioCantos / 2);
        
        // Efeito de brilho na barra de energia
        g2.setColor(new Color(200, 255, 255, 120));
        g2.setStroke(new BasicStroke(1));
        g2.drawLine(x + 1, y, x + largEneriaAtual - 1, y);
        
        // Contorno branco arredondado
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(x, y, largura, altura, raioCantos, raioCantos);
        
        // Texto de Energia com nome do personagem
        String textoEnergia = lutador.nome + " - " + (int) lutador.energia + "%";
        g2.setFont(fonteMenor);
        FontMetrics fm = g2.getFontMetrics();
        
        // Centraliza o texto na barra
        int textX = x + (largura - fm.stringWidth(textoEnergia)) / 2;
        int textY = y + ((altura - fm.getHeight()) / 2) + fm.getAscent();

        // Sombra
        g2.setColor(new Color(0, 0, 0, 150));
        g2.drawString(textoEnergia, textX + 1, textY + 1);

        // Texto principal
        g2.setColor(Color.WHITE);
        g2.drawString(textoEnergia, textX, textY);
    }

    // Desenha marcadores de vitória (estrelas ou círculos)
    private void desenharMarcadoresVitoria(Graphics2D g2, int x, int y, int vitorias, boolean esquerda) {
        int tamanho = 24;
        int espacamento = 35;

        for (int i = 0; i < MAX_ROUNDS; i++) {
            int posX = esquerda ? x + (i * espacamento) : x - (i * espacamento);

            if (i < vitorias) {
                // Vitória - Estrela dourada com efeito de brilho
                g2.setColor(new Color(255, 215, 0)); // Dourado
                desenharEstrela(g2, posX, y, tamanho);

                // Contorno preto para destaque
                g2.setColor(new Color(0, 0, 0, 200));
                g2.setStroke(new BasicStroke(2));
                desenharEstrelaContorno(g2, posX, y, tamanho);

                // Efeito de brilho
                g2.setColor(new Color(255, 255, 255, 150));
                g2.setStroke(new BasicStroke(1));
                desenharEstrela(g2, posX, y, (int)(tamanho * 0.6));
            } else {
                // Não conquistado - Círculo vazio com sombra
                g2.setColor(new Color(0, 0, 0, 100));
                g2.fillOval(posX - tamanho/2, y - tamanho/2, tamanho, tamanho);

                g2.setColor(new Color(100, 100, 100, 180));
                g2.setStroke(new BasicStroke(2));
                g2.drawOval(posX - tamanho/2, y - tamanho/2, tamanho, tamanho);
            }
        }
    }

    // Desenha marcadores de vitória centralizados com labels dos jogadores
    private void desenharMarcadoresVitoriacentro(Graphics2D g2, int centerX, int y, int vitoriasP1, int vitoriasP2) {
        int tamanho = 24;
        int espacamento = 35;
        int distanciaP1P2 = 150; // Distância entre P1 e P2

        // P1 - Esquerda do centro
        int xP1Base = centerX - distanciaP1P2 / 2 - (MAX_ROUNDS - 1) * espacamento / 2;
        g2.setFont(new Font("Arial", Font.BOLD, 12));
        g2.setColor(new Color(100, 200, 255));
        FontMetrics fm = g2.getFontMetrics();
        int labelX1 = xP1Base - 30;
        g2.drawString("P1", labelX1, y + 6);

        for (int i = 0; i < MAX_ROUNDS; i++) {
            int posX = xP1Base + (i * espacamento);

            if (i < vitoriasP1) {
                g2.setColor(new Color(255, 215, 0)); // Dourado
                desenharEstrela(g2, posX, y, tamanho);
                g2.setColor(new Color(0, 0, 0, 200));
                g2.setStroke(new BasicStroke(2));
                desenharEstrelaContorno(g2, posX, y, tamanho);
                g2.setColor(new Color(255, 255, 255, 150));
                g2.setStroke(new BasicStroke(1));
                desenharEstrela(g2, posX, y, (int)(tamanho * 0.6));
            } else {
                g2.setColor(new Color(0, 0, 0, 100));
                g2.fillOval(posX - tamanho/2, y - tamanho/2, tamanho, tamanho);
                g2.setColor(new Color(100, 100, 100, 180));
                g2.setStroke(new BasicStroke(2));
                g2.drawOval(posX - tamanho/2, y - tamanho/2, tamanho, tamanho);
            }
        }

        // P2 - Direita do centro
        int xP2Base = centerX + distanciaP1P2 / 2 - (MAX_ROUNDS - 1) * espacamento / 2;
        g2.setFont(new Font("Arial", Font.BOLD, 12));
        g2.setColor(new Color(255, 100, 100));
        int labelX2 = xP2Base + espacamento * MAX_ROUNDS + 5;
        g2.drawString("P2", labelX2, y + 6);

        for (int i = 0; i < MAX_ROUNDS; i++) {
            int posX = xP2Base + (i * espacamento);

            if (i < vitoriasP2) {
                g2.setColor(new Color(255, 215, 0)); // Dourado
                desenharEstrela(g2, posX, y, tamanho);
                g2.setColor(new Color(0, 0, 0, 200));
                g2.setStroke(new BasicStroke(2));
                desenharEstrelaContorno(g2, posX, y, tamanho);
                g2.setColor(new Color(255, 255, 255, 150));
                g2.setStroke(new BasicStroke(1));
                desenharEstrela(g2, posX, y, (int)(tamanho * 0.6));
            } else {
                g2.setColor(new Color(0, 0, 0, 100));
                g2.fillOval(posX - tamanho/2, y - tamanho/2, tamanho, tamanho);
                g2.setColor(new Color(100, 100, 100, 180));
                g2.setStroke(new BasicStroke(2));
                g2.drawOval(posX - tamanho/2, y - tamanho/2, tamanho, tamanho);
            }
        }
    }

    // Desenha uma estrela (5 pontas)
    private void desenharEstrela(Graphics2D g2, int cx, int cy, int tamanho) {
        int[] xPoints = new int[10];
        int[] yPoints = new int[10];

        double raioExterno = tamanho / 2.0;
        double raioInterno = raioExterno * 0.4;

        for (int i = 0; i < 10; i++) {
            double angulo = Math.PI / 2 + (i * Math.PI / 5);
            double raio = (i % 2 == 0) ? raioExterno : raioInterno;
            xPoints[i] = (int) (cx + raio * Math.cos(angulo));
            yPoints[i] = (int) (cy - raio * Math.sin(angulo));
        }

        g2.fillPolygon(xPoints, yPoints, 10);
    }

    // Desenha contorno da estrela
    private void desenharEstrelaContorno(Graphics2D g2, int cx, int cy, int tamanho) {
        int[] xPoints = new int[10];
        int[] yPoints = new int[10];

        double raioExterno = tamanho / 2.0;
        double raioInterno = raioExterno * 0.4;

        for (int i = 0; i < 10; i++) {
            double angulo = Math.PI / 2 + (i * Math.PI / 5);
            double raio = (i % 2 == 0) ? raioExterno : raioInterno;
            xPoints[i] = (int) (cx + raio * Math.cos(angulo));
            yPoints[i] = (int) (cy - raio * Math.sin(angulo));
        }

        g2.drawPolygon(xPoints, yPoints, 10);
    }

    // Desenha o timer e informação do round no centro superior
    private void desenharTimerERound(Graphics2D g2) {
        int larguraTela = getWidth();
        int centerX = larguraTela / 2;

        // Fundo para o timer e round
        int larguraFundo = 180;
        int alturaFundo = 80;
        int xFundo = centerX - larguraFundo / 2;
        int yFundo = 10;

        g2.setColor(new Color(0, 0, 0, 180));
        g2.fillRoundRect(xFundo, yFundo, larguraFundo, alturaFundo, 15, 15);
        g2.setColor(new Color(255, 215, 0));
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(xFundo, yFundo, larguraFundo, alturaFundo, 15, 15);

        // Round atual
        String textoRound = "ROUND " + roundAtual;
        g2.setFont(new Font("Arial", Font.BOLD, 16));
        FontMetrics fm = g2.getFontMetrics();
        int roundX = centerX - fm.stringWidth(textoRound) / 2;

        g2.setColor(Color.BLACK);
        g2.drawString(textoRound, roundX + 1, yFundo + 23);
        g2.setColor(Color.WHITE);
        g2.drawString(textoRound, roundX, yFundo + 22);

        // Timer
        String textoTimer = String.format("%02d", tempoRestante);
        g2.setFont(new Font("Arial", Font.BOLD, 36));
        fm = g2.getFontMetrics();
        int timerX = centerX - fm.stringWidth(textoTimer) / 2;

        // Cor do timer muda quando está acabando
        Color corTimer;
        if (tempoRestante <= 5) {
            corTimer = new Color(255, 50, 50); // Vermelho quando < 5s
        } else if (tempoRestante <= 10) {
            corTimer = new Color(255, 200, 0); // Amarelo quando < 10s
        } else {
            corTimer = new Color(100, 255, 100); // Verde normal
        }

        g2.setColor(Color.BLACK);
        g2.drawString(textoTimer, timerX + 2, yFundo + 65);
        g2.setColor(corTimer);
        g2.drawString(textoTimer, timerX, yFundo + 63);
    }

    // Desenha as fases iniciais (intro P1, intro P2, countdown)
    private void desenharFaseInicial(Graphics2D g2, int largura, int altura) {
        String textoFase = "";
        Color corTexto = Color.WHITE;
        Color corBorda = new Color(255, 215, 0, 200);

        // Determina o texto e cores baseado na fase atual
        switch (faseAtual) {
            case INTRO_P1:
                textoFase = p1.nome.toUpperCase() + "!";
                corTexto = new Color(100, 150, 255); // Azul para P1
                corBorda = new Color(100, 150, 255, 200);
                break;

            case INTRO_P2:
                textoFase = p2.nome.toUpperCase() + "!";
                corTexto = new Color(255, 100, 100); // Vermelho para P2
                corBorda = new Color(255, 100, 100, 200);
                break;

            case COUNTDOWN:
                if (countdownNumero > 0) {
                    textoFase = String.valueOf(countdownNumero);
                    corTexto = new Color(255, 215, 0); // Amarelo para números
                    corBorda = new Color(255, 215, 0, 200);
                } else {
                    textoFase = "LUTEM!";
                    corTexto = new Color(255, 100, 100); // Vermelho vibrante
                    corBorda = new Color(255, 100, 100, 200);
                }
                break;
        }

        if (textoFase.isEmpty()) return;

        // Configuração de fonte grande com ajuste dinâmico para textos longos
        int tamanhoFonte = 120;
        g2.setFont(new Font("Arial", Font.BOLD, tamanhoFonte));
        FontMetrics fm = g2.getFontMetrics();

        // Ajusta o tamanho da fonte se o texto for muito largo (com margem de 100px de cada lado)
        int margemLateral = 100;
        int larguraMaxima = largura - (margemLateral * 2);

        while (fm.stringWidth(textoFase) > larguraMaxima && tamanhoFonte > 60) {
            tamanhoFonte -= 10;
            g2.setFont(new Font("Arial", Font.BOLD, tamanhoFonte));
            fm = g2.getFontMetrics();
        }

        int textX = (largura - fm.stringWidth(textoFase)) / 2;
        int textY = (altura - fm.getHeight()) / 2 + fm.getAscent();

        // Fundo semitransparente com borda
        int bgWidth = fm.stringWidth(textoFase) + 60;
        int bgHeight = fm.getHeight() + 40;
        int bgX = textX - 30;
        int bgY = textY - fm.getAscent() - 20;

        // Fundo semitransparente
        g2.setColor(new Color(0, 0, 0, 200));
        g2.fillRoundRect(bgX, bgY, bgWidth, bgHeight, 30, 30);

        // Borda brilhante
        g2.setColor(corBorda);
        g2.setStroke(new BasicStroke(4));
        g2.drawRoundRect(bgX, bgY, bgWidth, bgHeight, 30, 30);

        // Efeito de sombra
        g2.setColor(Color.BLACK);
        g2.drawString(textoFase, textX + 3, textY + 3);

        // Texto principal com cor dinâmica
        g2.setColor(corTexto);
        g2.drawString(textoFase, textX, textY);

        // Texto adicional menor para as fases de intro
        if (faseAtual == FaseInicial.INTRO_P1 || faseAtual == FaseInicial.INTRO_P2) {
            String subtexto = "PRONTO PARA A BATALHA!";
            g2.setFont(new Font("Arial", Font.BOLD, 30));
            FontMetrics fmSub = g2.getFontMetrics();
            int subX = (largura - fmSub.stringWidth(subtexto)) / 2;
            int subY = textY + 80;

            // Sombra
            g2.setColor(Color.BLACK);
            g2.drawString(subtexto, subX + 2, subY + 2);

            // Texto
            g2.setColor(new Color(255, 255, 255, 200));
            g2.drawString(subtexto, subX, subY);
        }
    }

    /**
     * Calcula a duração em frames do áudio de intro baseado no nome do personagem.
     * Usa as durações reais obtidas com ffprobe.
     *
     * @param nomePersonagem Nome do personagem
     * @return Duração em frames (a 60 FPS)
     */
    private int calcularFramesIntro(String nomePersonagem) {
        // Obtém a duração em segundos do mapa
        Double durationSeconds = DURACAO_INTRO_SEGUNDOS.get(nomePersonagem);

        // Se não encontrar, usa 2 segundos como padrão
        if (durationSeconds == null) {
            System.out.println("⚠️  Duração de intro desconhecida para: " + nomePersonagem + " (usando padrão: 2s)");
            durationSeconds = 2.0;
        }

        // Adiciona 0.5 segundo de margem para garantir que o áudio não seja cortado
        durationSeconds += 0.5;

        // Converte para frames (60 fps)
        int frames = (int) (durationSeconds * 60);

        System.out.println("📊 Intro " + nomePersonagem + ": " + durationSeconds + "s = " + frames + " frames");

        return frames;
    }
}

