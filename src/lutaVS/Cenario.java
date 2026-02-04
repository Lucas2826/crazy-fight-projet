package lutaVS;

import java.awt.Color;
import java.awt.Image;
import javax.swing.ImageIcon;

class Cenario {
    String nome;
    Color corFundo; // Fallback caso a imagem não carregue
    String caminhoImagem;
    ImageIcon imagemIcon; // store as ImageIcon to preserve GIF animation
    Image imagem; // imagem pronta para desenhar (compatível com drawImage)

    // Nova opção: imagem frontal (ex: partes do cenário que devem ficar na frente dos lutadores)
    String caminhoImagemFrente;
    ImageIcon imagemIconFrente;
    Image imagemFrente;

    // Sistema de áudio
    String caminhoMusica;
    GerenciadorAudio gerenciadorAudio;

    public Cenario(String nome, Color corFundo, String caminhoImagem) {
        this.nome = nome;
        this.corFundo = corFundo;
        this.caminhoImagem = caminhoImagem;
        this.imagemIcon = loadImage(caminhoImagem);
        this.imagem = (this.imagemIcon != null) ? this.imagemIcon.getImage() : null;
        this.caminhoImagemFrente = null;
        this.imagemIconFrente = null;
        this.imagemFrente = null;
        this.caminhoMusica = null;
    }

    // Construtor opcional que aceita também uma imagem frontal
    public Cenario(String nome, Color corFundo, String caminhoImagem, String caminhoImagemFrente) {
        this.nome = nome;
        this.corFundo = corFundo;
        this.caminhoImagem = caminhoImagem;
        this.imagemIcon = loadImage(caminhoImagem);
        this.imagem = (this.imagemIcon != null) ? this.imagemIcon.getImage() : null;
        this.caminhoImagemFrente = caminhoImagemFrente;
        this.imagemIconFrente = loadImage(caminhoImagemFrente);
        this.imagemFrente = (this.imagemIconFrente != null) ? this.imagemIconFrente.getImage() : null;
        this.caminhoMusica = null;
    }

    // Construtor com música
    public Cenario(String nome, Color corFundo, String caminhoImagem, String caminhoImagemFrente, String caminhoMusica) {
        this.nome = nome;
        this.corFundo = corFundo;
        this.caminhoImagem = caminhoImagem;
        this.imagemIcon = loadImage(caminhoImagem);
        this.imagem = (this.imagemIcon != null) ? this.imagemIcon.getImage() : null;
        this.caminhoImagemFrente = caminhoImagemFrente;
        this.imagemIconFrente = loadImage(caminhoImagemFrente);
        this.imagemFrente = (this.imagemIconFrente != null) ? this.imagemIconFrente.getImage() : null;
        this.caminhoMusica = caminhoMusica;
    }


    // Tenta carregar a imagem a partir do classpath primeiro (getResource),
    // caso não encontre, tenta carregar pela path do sistema de arquivos.
    private ImageIcon loadImage(String caminho) {
        if (caminho == null || caminho.isEmpty()) return null;
        try {
            // Tenta como recurso no classpath
            java.net.URL res = getClass().getResource(caminho);
            if (res != null) {
                return new ImageIcon(res);
            }
        } catch (Exception ignored) {
            // continue to filesystem fallback
        }

        try {
            return new ImageIcon(caminho);
        } catch (Exception e) {
            return null;
        }
    }

    // Métodos para gerenciar a música do cenário
    public void reproduzirMusica() {
        if (caminhoMusica != null && !caminhoMusica.isEmpty()) {
            if (gerenciadorAudio == null) {
                gerenciadorAudio = new GerenciadorAudio();
            }
            gerenciadorAudio.reproduzirEmLoop(caminhoMusica);
        }
    }

    public void pararMusica() {
        if (gerenciadorAudio != null) {
            gerenciadorAudio.parar();
        }
    }

    public void setVolume(float volumeDB) {
        if (gerenciadorAudio != null) {
            gerenciadorAudio.setVolume(volumeDB);
        }
    }

    public void liberar() {
        if (gerenciadorAudio != null) {
            gerenciadorAudio.liberar();
        }
    }
}