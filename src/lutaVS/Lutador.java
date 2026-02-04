package lutaVS;

import java.awt.*;
import javax.swing.ImageIcon;
import java.net.URL;

public class Lutador {
    int x, y; 
    // Largura/altura base e escaladas
    private static final int BASE_LARGURA = 80;
    private static final int BASE_ALTURA = 120;
    public int largura = BASE_LARGURA, altura = BASE_ALTURA; // Ajustei largura para caber sprites melhor

    // Fator de escala (1.0 é tamanho normal). Pode ser ajustado externamente.
    public float SCALE = 1.0f;

    int hp, baseHp, forca, vel;
    boolean noChao = true;
    int velY = 0;
    public int energia = 0; // Acumula de 0 a 100
    public Projetil projetil;
    String nome;
    Color cor;
    
    boolean atacando = false;
    int cooldownAtaque = 0;
    boolean olhandoDireita;
    
    // Novos estados de animação
    boolean usandoEspecial = false;
    boolean recebendoDano = false;
    boolean vitorioso = false;
    int cooldownEspecial = 0;
    int cooldownDano = 0;

    // Flags para evitar dano duplo na mesma colisão
    private boolean ataqueProcessado = false;
    private boolean projetilProcessado = false;

    // Imagens carregadas na memória (para compatibilidade)
    private Image spriteParado;
    private Image spriteAndando;
    private Image spriteAtaque;
    private Image spriteSheetCompleto; // Sprite sheet completo

    // Sistema de animação por frames
    private AnimacaoSprite animacaoParado;
    private AnimacaoSprite animacaoAndando;
    private AnimacaoSprite animacaoAtaque;
    private AnimacaoSprite animacaoPulo;
    private AnimacaoSprite animacaoEspecial;
    private AnimacaoSprite animacaoProjetil;
    private AnimacaoSprite animacaoDano;
    private AnimacaoSprite animacaoVitoria;
    private Personagem personagemConfig; // Guardar configuração do personagem

    // Imagens simples (1 frame por ação)
    private Image imgIdleSimple, imgWalkSimple, imgAttackSimple;
    private Image imgJumpSimple, imgSpecialSimple, imgHitSimple, imgVictorySimple;

    // ===== CARREGAMENTO PASSIVO DE ENERGIA =====
    private int contadorCargamentoPassivo = 0; // Contador para carregamento a cada 5 segundos

    // ===== SISTEMA DE RECUPERAÇÃO DE VIDA POR SOCOS =====
    private int socosAcertados = 0; // Contador de socos que acertaram o oponente
    private static final int SOCOS_PARA_RECUPERAR = 5; // A cada 5 socos, recupera vida
    private static final int VIDA_RECUPERADA = 10; // Quantidade de HP recuperada

    // ===== SISTEMA DE STUN/IMOBILIZAÇÃO POR COMBO =====
    public boolean atordoado = false; // Personagem está imobilizado/atordoado
    private int cooldownAtordoamento = 0; // Duração do atordoamento
    private static final int DURACAO_STUN = 30; // 30 frames = ~0.5 segundos de stun
    private long ultimoAtaque = 0; // Timestamp do último ataque
    private static final long INTERVALO_COMBO = 500; // 500ms para considerar combo rápido

    // Ajuste de hitbox para aproximar do sprite real
    private static final float HITBOX_PADDING_X = 0.12f; // 12% de cada lado
    private static final float HITBOX_PADDING_Y = 0.08f; // 8% topo/baixo

    // ===== SISTEMA DE EFEITO VISUAL DE SANGUE =====
    private EfeitoSangue efeitoSangue;

    public Lutador(int x, int y, Personagem p, boolean olhandoDireita) {
        this.x = x; 
        this.y = y;
        this.nome = p.nome;
        this.cor = p.cor;
        this.forca = p.forca;
        this.vel = p.velocidade;
        this.baseHp = p.hp;
        this.hp = p.hp;
        this.SCALE = 1.0f; // padrão
        this.personagemConfig = p; // Guardar configuração
        // aplica escala inicial às dimensões
        aplicarEscalaDimensoes();
        // Criar projétil com escala personalizada (se definida)
        this.projetil = new Projetil(p.cor, p.escalaProjetil);
        this.olhandoDireita = olhandoDireita;

        // Inicializar sistema de efeito de sangue
        this.efeitoSangue = new EfeitoSangue();

        // ===== SISTEMA SIMPLIFICADO: IMAGENS INDIVIDUAIS =====
        if (p.usarImagensSimples) {
            carregarImagensSimples(p);
        }
        // ===== SISTEMA SPRITE SHEET COMPLETO =====
        else if (p.spriteSheetPath != null && !p.spriteSheetPath.isEmpty()) {
            // Modo sprite sheet completo
            this.spriteSheetCompleto = carregarImagem(p.spriteSheetPath);

            if (spriteSheetCompleto != null) {
                // Criar animações a partir do sprite sheet completo
                animacaoParado = new AnimacaoSprite(spriteSheetCompleto, p.colunasAnimacao, p.linhasAnimacao,
                    p.numFramesParado, p.velocidadeFrames, p.linhaParado, p.colunaParado);

                animacaoAndando = new AnimacaoSprite(spriteSheetCompleto, p.colunasAnimacao, p.linhasAnimacao,
                    p.numFramesAndando, p.velocidadeFrames, p.linhaAndando, p.colunaAndando);

                animacaoAtaque = new AnimacaoSprite(spriteSheetCompleto, p.colunasAnimacao, p.linhasAnimacao,
                    p.numFramesAtaque, p.velocidadeFrames, p.linhaAtaque, p.colunaAtaque);

                animacaoPulo = new AnimacaoSprite(spriteSheetCompleto, p.colunasAnimacao, p.linhasAnimacao,
                    p.numFramesPulo, p.velocidadeFrames, p.linhaPulo, p.colunaPulo);

                animacaoEspecial = new AnimacaoSprite(spriteSheetCompleto, p.colunasAnimacao, p.linhasAnimacao,
                    p.numFramesEspecial, p.velocidadeFrames, p.linhaEspecial, p.colunaEspecial);

                animacaoProjetil = new AnimacaoSprite(spriteSheetCompleto, p.colunasAnimacao, p.linhasAnimacao,
                    p.numFramesProjetil, p.velocidadeFrames, p.linhaProjetil, p.colunaProjetil);

                animacaoDano = new AnimacaoSprite(spriteSheetCompleto, p.colunasAnimacao, p.linhasAnimacao,
                    p.numFramesDano, p.velocidadeFrames, p.linhaDano, p.colunaDano);

                animacaoVitoria = new AnimacaoSprite(spriteSheetCompleto, p.colunasAnimacao, p.linhasAnimacao,
                    p.numFramesVitoria, p.velocidadeFrames, p.linhaVitoria, p.colunaVitoria);

                // Passar animação do projétil para o objeto Projetil
                if (projetil != null) {
                    projetil.setAnimacaoSprite(animacaoProjetil);
                }
            }
        }
        // ===== SISTEMA SPRITE SHEET SEPARADO (COMPATIBILIDADE) =====
        else {
            // Modo compatibilidade: imagens separadas
            this.spriteParado = carregarImagem(p.imgParado);
            this.spriteAndando = carregarImagem(p.imgAndando);
            this.spriteAtaque = carregarImagem(p.imgAtaque);

            // Inicializar animações com os frames
            if (spriteParado != null) {
                animacaoParado = new AnimacaoSprite(spriteParado, p.colunasAnimacao, p.linhasAnimacao,
                                                   p.numFramesParado, p.velocidadeFrames);
            }
            if (spriteAndando != null) {
                animacaoAndando = new AnimacaoSprite(spriteAndando, p.colunasAnimacao, p.linhasAnimacao,
                                                    p.numFramesAndando, p.velocidadeFrames);
            }
            if (spriteAtaque != null) {
                animacaoAtaque = new AnimacaoSprite(spriteAtaque, p.colunasAnimacao, p.linhasAnimacao,
                                                   p.numFramesAtaque, p.velocidadeFrames);
            }
        }
    }
    
    // ===== NOVO: Carregar imagens simples (1 frame cada) =====
    private void carregarImagensSimples(Personagem p) {
        imgIdleSimple = carregarImagem(p.imgIdleSingle);
        imgWalkSimple = carregarImagem(p.imgWalkSingle);
        imgAttackSimple = carregarImagem(p.imgAttackSingle);
        imgJumpSimple = carregarImagem(p.imgJumpSingle);
        imgSpecialSimple = carregarImagem(p.imgSpecialSingle);
        imgHitSimple = carregarImagem(p.imgHitSingle);
        imgVictorySimple = carregarImagem(p.imgVictorySingle);
    }

    // Permite alterar a escala em tempo de execução
    public void setScale(float scale) {
        if (scale <= 0) return;
        this.SCALE = scale;
        aplicarEscalaDimensoes();
        // atualiza o projetil com nova escala
        if (this.projetil != null) this.projetil.setScale(this.SCALE);
    }

    private void aplicarEscalaDimensoes() {
        this.largura = Math.max(8, (int)(BASE_LARGURA * SCALE));
        this.altura = Math.max(8, (int)(BASE_ALTURA * SCALE));
    }

    private Image carregarImagem(String caminho) {
        if (caminho == null || caminho.isEmpty()) return null;
        try {
            URL url = getClass().getResource(caminho);
            if (url != null) {
                return new ImageIcon(url).getImage();
            }
        } catch (Exception e) {
            System.err.println("Erro ao carregar imagem do classpath: " + caminho);
        }
        
        // Fallback: tenta carregamento direto do filesystem
        try {
            return new ImageIcon(caminho).getImage();
        } catch (Exception e) {
            System.err.println("Erro ao carregar imagem do filesystem: " + caminho);
            return null; // Retorna null se não achar em nenhum lugar
        }
    }

    public void atualizar() {
        atualizar(400, 0); // Valores padrão para compatibilidade
    }
    
    public void atualizar(int chaoY, int limiteSuperior) {
        // Atualizar animações
        if (animacaoParado != null) animacaoParado.atualizar();
        if (animacaoAndando != null) animacaoAndando.atualizar();
        if (animacaoAtaque != null) animacaoAtaque.atualizar();
        if (animacaoPulo != null) animacaoPulo.atualizar();
        if (animacaoEspecial != null) animacaoEspecial.atualizar();
        if (animacaoProjetil != null) animacaoProjetil.atualizar();
        if (animacaoDano != null) animacaoDano.atualizar();
        if (animacaoVitoria != null) animacaoVitoria.atualizar();

        // ===== CARREGAMENTO PASSIVO DE ENERGIA =====
        // Ganha 20 pontos de energia a cada 5 segundos (300 frames)
        contadorCargamentoPassivo++;
        if (contadorCargamentoPassivo >= 300) { // 5 segundos em 60 FPS
            energia = Math.min(100, energia + 20); // Máx. 100 (constante em ArenaLuta)
            contadorCargamentoPassivo = 0;
            System.out.println(nome + " ganhou 20 de energia (carregamento passivo). Total: " + energia);
        }

        // Gravidade e Física
        if (!noChao) {
            y += velY;
            velY += 1; 
            
            // Limita ao chão
            if (y >= chaoY) {
                y = chaoY;
                noChao = true;
                velY = 0;
            }
            
            // Limita ao teto (evita sair pela parte superior)
            if (y < limiteSuperior) {
                y = limiteSuperior;
                velY = 0; // Para o movimento vertical ao bater no teto
            }
        }

        // Gerenciar cooldowns
        if (cooldownAtaque > 0) cooldownAtaque--;
        else atacando = false;

        if (cooldownEspecial > 0) cooldownEspecial--;
        else usandoEspecial = false;

        if (cooldownDano > 0) cooldownDano--;
        else recebendoDano = false;

        // Atualizar estado de atordoamento
        atualizarAtordoamento();

        // Atualizar efeito de sangue
        if (efeitoSangue != null) {
            efeitoSangue.atualizar();
        }

        projetil.atualizar();
    }

    // Método novo para entregar a imagem certa para a Arena
    public Image getImagemAtual(boolean seMovendo) {
        // ===== SISTEMA SIMPLIFICADO: IMAGENS INDIVIDUAIS =====
        if (personagemConfig != null && personagemConfig.usarImagensSimples) {
            // Prioridade: Vitória > Dano > Especial > Ataque > Pulo > Andando > Parado
            if (vitorioso && imgVictorySimple != null) return imgVictorySimple;
            if (recebendoDano && imgHitSimple != null) return imgHitSimple;
            if (usandoEspecial && imgSpecialSimple != null) return imgSpecialSimple;
            if (atacando && imgAttackSimple != null) return imgAttackSimple;
            if (!noChao && imgJumpSimple != null) return imgJumpSimple;
            if (seMovendo && !atacando && imgWalkSimple != null) return imgWalkSimple;
            if (imgIdleSimple != null) return imgIdleSimple;

            // Fallback para sprite se imagens simples não existirem
            return spriteParado;
        }

        // ===== SISTEMA SPRITE SHEET (ANIMADO) =====
        // Prioridade: Vitória > Dano > Especial > Ataque > Pulo > Andando > Parado

        if (vitorioso && animacaoVitoria != null) {
            return animacaoVitoria.getFrameAtual();
        }

        if (recebendoDano && animacaoDano != null) {
            return animacaoDano.getFrameAtual();
        }

        if (usandoEspecial && animacaoEspecial != null) {
            return animacaoEspecial.getFrameAtual();
        }

        if (atacando && animacaoAtaque != null) {
            return animacaoAtaque.getFrameAtual();
        }

        if (!noChao && animacaoPulo != null) {
            return animacaoPulo.getFrameAtual();
        }

        if (seMovendo && !atacando && animacaoAndando != null) {
            return animacaoAndando.getFrameAtual();
        }

        if (animacaoParado != null) {
            return animacaoParado.getFrameAtual();
        }

        // Fallback para imagens inteiras se animações não estiverem disponíveis
        if (atacando && spriteAtaque != null) return spriteAtaque;
        if (seMovendo && !atacando && spriteAndando != null) return spriteAndando;
        return spriteParado; // Padrão
    }

    public Rectangle getBounds() {
        return getHitboxAjustado();
    }

    // Hitbox ajustado proporcional ao sprite para colisões mais justas
    public Rectangle getHitboxAjustado() {
        return getHitboxAjustadoAt(x, y);
    }

    private Rectangle getHitboxAjustadoAt(int posX, int posY) {
        int padX = Math.max(2, (int)(largura * HITBOX_PADDING_X));
        int padY = Math.max(2, (int)(altura * HITBOX_PADDING_Y));
        int w = Math.max(4, largura - (padX * 2));
        int h = Math.max(4, altura - (padY * 2));
        return new Rectangle(posX + padX, posY + padY, w, h);
    }

    public boolean isNoChao() {
        return noChao;
    }

    // Verifica se este lutador colidiria com outro em uma posição específica
    public boolean colidiria(int novoX, int novoY, Lutador outro) {
        if (outro == null) return false;
        Rectangle novaBounds = getHitboxAjustadoAt(novoX, novoY);
        return novaBounds.intersects(outro.getBounds());
    }
    
    // Verifica se este lutador está colidindo com outro
    public boolean colideCom(Lutador outro) {
        if (outro == null) return false;
        return getBounds().intersects(outro.getBounds());
    }
    
    public Rectangle getHitboxAtaque() {
        if (!atacando) return new Rectangle(0,0,0,0);
        // Hitbox proporcional à escala: base 50x40
        int hbW = Math.max(4, (int)(50 * SCALE));
        int hbH = Math.max(4, (int)(40 * SCALE));
        int offsetY = (int)(20 * SCALE);
        int offsetX = (int)(largura * 0.6f);
        return olhandoDireita ? new Rectangle(x + offsetX, y + offsetY, hbW, hbH) 
                              : new Rectangle(x - offsetX - hbW, y + offsetY, hbW, hbH);
    }
    public void mover(int dir) { 
        x += dir * vel; 
        olhandoDireita = (dir > 0); 
    }
    
    // Move apenas se não colidir com o outro lutador e dentro dos limites da arena
    public void moverComColisao(int dir, Lutador outro, int limiteEsquerdo, int limiteDireito) {
        int novoX = x + (dir * vel);
        
        // Verifica limites da arena
        if (novoX < limiteEsquerdo) {
            novoX = limiteEsquerdo;
        } else if (novoX + largura > limiteDireito) {
            novoX = limiteDireito - largura;
        }
        
        // Se algum dos dois está no ar, permite passar por cima
        if (outro != null && (!this.noChao || !outro.isNoChao())) {
            x = novoX;
            olhandoDireita = (dir > 0);
            return;
        }
        // Verifica se a nova posição causaria colisão com outro lutador
        if (!colidiria(novoX, y, outro)) {
            x = novoX;
            olhandoDireita = (dir > 0);
        }
        // Se houver colisão, o movimento é bloqueado
    }
    
    public void pular() {
        if(noChao) {
            velY = -18;
            noChao = false;

            // Reproduz som de pulo (se configurado)
            if (personagemConfig != null && personagemConfig.somPulo != null) {
                GerenciadorAudio.reproduzirEfeitoSonoro(personagemConfig.somPulo, -5f);
            }
        }
    }

    public void atacar() {
        // Não pode atacar se estiver atordoado
        if (!atacando && !atordoado) {
            atacando = true;
            cooldownAtaque = 20;
            ultimoAtaque = System.currentTimeMillis(); // Registra tempo do ataque

            // Reproduz som de ataque
            if (personagemConfig != null && personagemConfig.somAtaque != null) {
                GerenciadorAudio.reproduzirEfeitoSonoro(personagemConfig.somAtaque, -5f);
            }
        }
    }

    // Atordoa este lutador (chamado quando leva combo rápido)
    public void atordoar() {
        atordoado = true;
        cooldownAtordoamento = DURACAO_STUN;
        System.out.println("💫 " + nome + " foi atordoado!");
    }

    // Verifica se o ataque foi rápido o suficiente para combo
    public boolean ataqueRapido() {
        long agora = System.currentTimeMillis();
        long intervalo = agora - ultimoAtaque;
        return intervalo > 0 && intervalo <= INTERVALO_COMBO; // Ataque em menos de 500ms
    }

    // Atualiza o estado de atordoamento
    private void atualizarAtordoamento() {
        if (atordoado) {
            cooldownAtordoamento--;
            if (cooldownAtordoamento <= 0) {
                atordoado = false;
                System.out.println("✓ " + nome + " recuperou do atordoamento");
            }
        }
    }

    public void usarEspecial() {
        // Requer 100 de energia (constante em ArenaLuta: ENERGIA_CUSTO_ESPECIAL)
        if (energia >= 100 && !projetil.ativo) {
            // posicao inicial do projetil deve respeitar a escala do lutador
            int startX = olhandoDireita ? x + (int)(largura * 0.75f) : x - (int)(largura * 0.25f);
            int startY = y + (int)(altura * 0.35f);
            projetil.disparar(startX, startY, olhandoDireita);
            energia = 0; // Gasta toda a barra

            // Ativar animação especial
            usandoEspecial = true;
            cooldownEspecial = 15; // Duração da animação especial
            if (animacaoEspecial != null) {
                animacaoEspecial.resetar();
            }

            // Reproduz som de ataque especial
            if (personagemConfig != null && personagemConfig.somEspecial != null) {
                GerenciadorAudio.reproduzirEfeitoSonoro(personagemConfig.somEspecial, -5f);
            }

            System.out.println(nome + " usou ataque especial!");
        }
    }
    
    public void ganharEnergia(int qtd) {
        energia += qtd;
        if(energia > 100) energia = 100;
    }
    
    public void receberDano(int dano) {
        hp -= dano;
        // Ganha energia ao receber dano (constante em ArenaLuta: ENERGIA_AO_RECEBER_DANO)
        ganharEnergia(5);

        // Ativar animação de dano
        recebendoDano = true;
        cooldownDano = 12; // Duração da animação de dano
        if (animacaoDano != null) {
            animacaoDano.resetar();
        }

        // ===== CRIAR EFEITO DE SANGUE =====
        // Intensidade baseada no dano (mais dano = mais sangue)
        int intensidade = Math.min(15, dano / 2 + 5); // 5-15 partículas
        // Posição do efeito: centro superior do personagem
        int efeitoX = x + largura / 2;
        int efeitoY = y + altura / 3;
        efeitoSangue.criarEfeito(efeitoX, efeitoY, intensidade, olhandoDireita);

        // Reproduz som de dano
        if (personagemConfig != null && personagemConfig.somDano != null) {
            GerenciadorAudio.reproduzirEfeitoSonoro(personagemConfig.somDano, -5f);
        }
    }

    // Método para ativar animação de vitória
    public void setVitorioso(boolean vitorioso) {
        this.vitorioso = vitorioso;
        if (vitorioso && animacaoVitoria != null) {
            animacaoVitoria.resetar();
        }

        // Reproduz som de vitória
        if (vitorioso && personagemConfig != null && personagemConfig.somVitoria != null) {
            GerenciadorAudio.reproduzirEfeitoSonoro(personagemConfig.somVitoria, -5f);
        }
    }
    
    // Métodos para controlar dano duplo
    public boolean isAtaqueProcessado() {
        return ataqueProcessado;
    }
    
    public void setAtaqueProcessado(boolean processado) {
        this.ataqueProcessado = processado;
    }
    
    public boolean isProjetilProcessado() {
        return projetilProcessado;
    }
    
    public void setProjetilProcessado(boolean processado) {
        this.projetilProcessado = processado;
    }
    
    // Reseta as flags de colisão quando um ataque termina
    public void resetarFlagasColisao() {
        if (!atacando) {
            ataqueProcessado = false;
            if (animacaoAtaque != null) {
                animacaoAtaque.resetar();
            }
        }
        // Reseta flag de projétil também
        projetilProcessado = false;
    }

    // Registra um soco acertado e verifica se deve recuperar vida
    public void registrarSocoAcertado() {
        socosAcertados++;
        System.out.println(nome + " acertou " + socosAcertados + " socos");

        // A cada SOCOS_PARA_RECUPERAR socos, recupera vida
        if (socosAcertados >= SOCOS_PARA_RECUPERAR) {
            recuperarVida(VIDA_RECUPERADA);
            socosAcertados = 0; // Reseta o contador
        }
    }

    // Recupera vida (não pode passar do HP máximo)
    private void recuperarVida(int quantidade) {
        int hpAntes = hp;
        hp = Math.min(baseHp, hp + quantidade);
        int hpRecuperado = hp - hpAntes;

        if (hpRecuperado > 0) {
            System.out.println("✚ " + nome + " recuperou " + hpRecuperado + " HP! (HP: " + hp + "/" + baseHp + ")");
        }
    }

    // Reseta o contador de socos (usado ao iniciar novo round)
    public void resetarContadorSocos() {
        socosAcertados = 0;
    }

    // Reseta o contador de carregamento passivo de energia
    public void resetarCargamentoPassivo() {
        contadorCargamentoPassivo = 0;
    }

    /**
     * Reproduz o som de entrada/introdução do personagem.
     * Deve ser chamado quando o lutador entra na arena.
     */
    public void tocarSomIntro() {
        if (personagemConfig != null && personagemConfig.somIntro != null) {
            GerenciadorAudio.reproduzirEfeitoSonoro(personagemConfig.somIntro, -5f);
        }
    }

    /**
     * Desenha o efeito de sangue (partículas) na tela.
     * Deve ser chamado após desenhar o sprite do personagem.
     */
    public void desenharEfeitoSangue(Graphics2D g2) {
        if (efeitoSangue != null) {
            efeitoSangue.desenhar(g2);
        }
    }
}
