package lutaVS;

import java.awt.Color;

public class Personagem {
    String nome;
    int hp, forca, velocidade;
    Color cor; // Mantemos a cor caso a imagem falhe
    
    // ===== SISTEMA SIMPLIFICADO: IMAGENS INDIVIDUAIS =====
    // Apenas uma imagem PNG por ação - MUITO MAIS FÁCIL!
    String imgIdleSingle;      // Imagem parado (1 frame)
    String imgWalkSingle;      // Imagem andando (1 frame)
    String imgAttackSingle;    // Imagem atacando (1 frame)
    String imgJumpSingle;      // Imagem pulando (1 frame)
    String imgSpecialSingle;   // Imagem especial (1 frame)
    String imgHitSingle;       // Imagem recebendo dano (1 frame)
    String imgVictorySingle;   // Imagem vitória (1 frame)

    // ===== SISTEMA AVANÇADO: SPRITE SHEETS (OPCIONAL) =====
    // Caminhos das imagens (mantido para compatibilidade)
    String imgParado, imgAndando, imgAtaque;
    String imgSelecao; // Imagem para tela de seleção

    // Caminho do sprite sheet completo (opcional)
    String spriteSheetPath;

    // Flag para indicar qual sistema usar
    boolean usarImagensSimples = false; // Se true, usa imgIdleSingle, etc.

    // Configuração de animação (frames e layout) - VALORES PADRÃO
    public int numFramesParado = 4;      // Número de frames na animação parada
    public int numFramesAndando = 4;     // Número de frames na animação andando
    public int numFramesAtaque = 4;      // Número de frames na animação ataque
    public int numFramesPulo = 4;        // Número de frames na animação de pulo
    public int numFramesEspecial = 3;    // Número de frames no ataque especial
    public int numFramesProjetil = 7;   // Número de frames da animação do projétil
    public int numFramesDano = 4;        // Número de frames recebendo dano
    public int numFramesVitoria = 4;     // Número de frames vitória

    public int velocidadeFrames = 10;    // Ciclos por frame (maior = mais lento)
    public int colunasAnimacao = 4;      // Quantas colunas na sprite sheet
    public int linhasAnimacao = 4;       // Quantas linhas na sprite sheet

    // Escala do projétil (1.0 = tamanho padrão, valores menores = menor)
    public float escalaProjetil = 1.0f;

    // ===== SISTEMA DE EFEITOS SONOROS =====
    // Caminhos para arquivos de áudio de efeitos (WAV, AIFF, AU)
    public String somAtaque;      // Som quando ataca (soco/chute)
    public String somEspecial;    // Som quando usa ataque especial
    public String somDano;        // Som quando recebe dano/hit
    public String somIntro;       // Som quando entra na arena
    public String somVitoria;     // Som quando vence
    public String somPulo;        // Som quando pula (opcional)

    // Offset de linha e coluna para cada animação (0-based)
    // NOVA ESTRUTURA (8 linhas x 7 colunas):
    // Linha 0: IDLE (parado) - 7 frames
    // Linha 1: WALK (andando) - 7 frames
    // Linha 2: JUMP (pulando) - 7 frames
    // Linha 3: ATTACK (ataque) - 7 frames
    // Linha 4: SPECIAL (ataque especial) - 7 frames
    // Linha 5: PROJECTILE (projétil) - 7 frames (reservado)
    // Linha 6: HIT (dano) - 7 frames
    // Linha 7: VICTORY (vitória) - 7 frames
    public int linhaParado = 0, colunaParado = 0;
    public int linhaAndando = 0, colunaAndando = 0;
    public int linhaAtaque = 0, colunaAtaque = 0;
    public int linhaPulo = 0, colunaPulo = 0;
    public int linhaEspecial = 0, colunaEspecial = 0;
    public int linhaProjetil = 5, colunaProjetil = 0; // Linha 5 reservada para projétil
    public int linhaDano = 0, colunaDano = 0;
    public int linhaVitoria = 0, colunaVitoria = 0;

    // Construtor original (sprite sheets)
    public Personagem(String nome, Color cor, int hp, int forca, int vel,
                      String imgParado, String imgAndando, String imgAtaque) {
        this.nome = nome;
        this.cor = cor;
        this.hp = hp;
        this.forca = forca;
        this.velocidade = vel;
        this.imgParado = imgParado;
        this.imgAndando = imgAndando;
        this.imgAtaque = imgAtaque;
        this.imgSelecao = imgParado; // Padrão: usar a imagem parada
        this.usarImagensSimples = false;
    }

    // Construtor alternativo para usar sprite sheet completo
    public Personagem(String nome, Color cor, int hp, int forca, int vel, String spriteSheetPath) {
        this.nome = nome;
        this.cor = cor;
        this.hp = hp;
        this.forca = forca;
        this.velocidade = vel;
        this.spriteSheetPath = spriteSheetPath;
        this.imgSelecao = spriteSheetPath; // Padrão
        this.usarImagensSimples = false;
    }

    // ===== NOVO: CONSTRUTOR SIMPLIFICADO =====
    // Use este construtor para o sistema de imagens individuais (mais fácil!)
    public Personagem(String nome, Color cor, int hp, int forca, int vel) {
        this.nome = nome;
        this.cor = cor;
        this.hp = hp;
        this.forca = forca;
        this.velocidade = vel;
        this.usarImagensSimples = true;

        // Define valores padrão para compatibilidade
        this.numFramesParado = 1;
        this.numFramesAndando = 1;
        this.numFramesAtaque = 1;
        this.numFramesPulo = 1;
        this.numFramesEspecial = 1;
        this.numFramesDano = 1;
        this.numFramesVitoria = 1;
    }

    // Método auxiliar para configurar todas as imagens de uma vez
    public void configurarImagensSimples(
        String idle, String walk, String attack, String jump,
        String special, String hit, String victory, String selection) {

        this.imgIdleSingle = idle;
        this.imgWalkSingle = walk;
        this.imgAttackSingle = attack;
        this.imgJumpSingle = jump;
        this.imgSpecialSingle = special;
        this.imgHitSingle = hit;
        this.imgVictorySingle = victory;
        this.imgSelecao = selection;
        this.usarImagensSimples = true;
    }

    // ===== CONFIGURAÇÃO DE EFEITOS SONOROS =====
    /**
     * Configura os efeitos sonoros do personagem.
     * @param ataque Som ao atacar (soco/chute)
     * @param especial Som ao usar ataque especial
     * @param dano Som ao receber dano
     * @param intro Som ao entrar na arena
     * @param vitoria Som ao vencer
     */
    public void configurarEfeitosSonoros(String ataque, String especial, String dano,
                                         String intro, String vitoria) {
        this.somAtaque = ataque;
        this.somEspecial = especial;
        this.somDano = dano;
        this.somIntro = intro;
        this.somVitoria = vitoria;
    }

    /**
     * Configura os efeitos sonoros do personagem (versão com pulo).
     */
    public void configurarEfeitosSonoros(String ataque, String especial, String dano,
                                         String intro, String vitoria, String pulo) {
        configurarEfeitosSonoros(ataque, especial, dano, intro, vitoria);
        this.somPulo = pulo;
    }
}