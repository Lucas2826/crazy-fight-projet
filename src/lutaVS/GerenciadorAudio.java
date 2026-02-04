package lutaVS;

import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Gerenciador de áudio para reprodução de músicas de ambientação.
 * Utiliza JavaSound para reprodução de arquivos de áudio.
 */
public class GerenciadorAudio {
    private Clip clip;
    private float volumeAtual = -10f; // Volume em dB (padrão: -10dB para ambiente)

    // Lista para manter referências aos clips de efeitos sonoros ativos
    // Evita que sejam coletados pelo garbage collector antes de terminar
    private static final List<Clip> clipsAtivos = new ArrayList<>();

    /**
     * Carrega e inicia a reprodução de um arquivo de áudio em loop.
     * Suporta: WAV, AIFF, AU
     * @param caminhoRecurso Caminho do recurso no classpath (ex: "/musics/cen-dragao.wav")
     *
     * NOTA IMPORTANTE: MP4 e MP3 NÃO são suportados nativamente pelo Java Sound API.
     * Use formatos WAV, AIFF ou AU para melhor compatibilidade.
     */
    public void reproduzirEmLoop(String caminhoRecurso) {
        try {
            // Validação básica
            if (caminhoRecurso == null || caminhoRecurso.isEmpty()) {
                System.err.println("Caminho de áudio inválido: null ou vazio");
                return;
            }

            // Libera o clip anterior se existir
            if (clip != null && clip.isRunning()) {
                clip.stop();
                clip.close();
            }

            // Carrega o arquivo de áudio
            InputStream is = getClass().getResourceAsStream(caminhoRecurso);
            if (is == null) {
                // Tenta alternativas de formato se o arquivo original não existir
                String caminhoAlternativo = tentarFormatoAlternativo(caminhoRecurso);
                if (caminhoAlternativo != null) {
                    is = getClass().getResourceAsStream(caminhoAlternativo);
                    System.out.println("Arquivo não encontrado. Tentando alternativa: " + caminhoAlternativo);
                }

                if (is == null) {
                    System.err.println("❌ Arquivo de áudio não encontrado (nenhuma alternativa disponível): " + caminhoRecurso);
                    System.err.println("   Verifique o caminho e o formato (WAV é recomendado)");
                    return;
                }
            }

            BufferedInputStream bis = new BufferedInputStream(is);

            // Tenta obter o áudio stream
            AudioInputStream audioStream = null;
            try {
                audioStream = AudioSystem.getAudioInputStream(bis);
            } catch (javax.sound.sampled.UnsupportedAudioFileException e) {
                System.err.println("❌ Formato de áudio não suportado: " + caminhoRecurso);
                System.err.println("   Formatos suportados: WAV, AIFF, AU");
                System.err.println("   Seu arquivo parece ser: " + extrairExtensao(caminhoRecurso));
                System.err.println("   Conversão recomendada: Use FFmpeg para converter para WAV");
                System.err.println("   Comando: ffmpeg -i arquivo.mp4 -vn -acodec pcm_s16le -ar 44100 -ac 2 arquivo.wav");
                return;
            }

            // Obtém o clip e abre o stream
            clip = AudioSystem.getClip();
            clip.open(audioStream);

            // Configura o volume
            setVolume(volumeAtual);

            // Toca em loop
            clip.loop(Clip.LOOP_CONTINUOUSLY);
            System.out.println("✓ Áudio reproduzindo em loop: " + caminhoRecurso);

        } catch (Exception e) {
            System.err.println("❌ Erro ao reproduzir áudio: " + caminhoRecurso);
            System.err.println("   Detalhes: " + e.getClass().getSimpleName() + " - " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Tenta encontrar o arquivo em formato alternativo (WAV se original é MP4, etc)
     */
    private String tentarFormatoAlternativo(String caminhoOriginal) {
        if (caminhoOriginal.endsWith(".mp4") || caminhoOriginal.endsWith(".mp3")) {
            // Tenta trocar a extensão por WAV
            String caminhoWav = caminhoOriginal.replaceAll("\\.(mp4|mp3)$", ".wav");
            return caminhoWav;
        }
        return null;
    }

    /**
     * Extrai a extensão do arquivo para diagnóstico
     */
    private String extrairExtensao(String caminho) {
        if (caminho.contains(".")) {
            return caminho.substring(caminho.lastIndexOf(".")).toUpperCase();
        }
        return "DESCONHECIDA";
    }

    /**
     * Para a reprodução da música.
     */
    public void parar() {
        if (clip != null && clip.isRunning()) {
            clip.stop();
        }
    }

    /**
     * Define o volume do áudio.
     * @param volumeDB Volume em decibéis (-80 a 6, onde 0 é o máximo e números negativos reduzem)
     */
    public void setVolume(float volumeDB) {
        this.volumeAtual = Math.max(-80f, Math.min(6f, volumeDB)); // Limita entre -80 e 6

        if (clip != null && clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            gainControl.setValue(this.volumeAtual);
        }
    }

    /**
     * Retorna o volume atual em dB.
     */
    public float getVolume() {
        return volumeAtual;
    }

    /**
     * Verifica se o áudio está sendo reproduzido.
     */
    public boolean estaoFuncionando() {
        return clip != null && clip.isRunning();
    }

    /**
     * Libera os recursos do clip.
     */
    public void liberar() {
        if (clip != null) {
            clip.stop();
            clip.close();
        }
    }

    /**
     * Reproduz um efeito sonoro uma única vez (sem loop).
     * Útil para sons de ataques, impactos, vitória, etc.
     * @param caminhoRecurso Caminho do recurso no classpath
     * @param volume Volume em dB (-80 a 6, padrão 0)
     */
    public static void reproduzirEfeitoSonoro(String caminhoRecurso, float volume) {
        // Executa em uma thread separada para não bloquear o jogo
        new Thread(() -> {
            try {
                if (caminhoRecurso == null || caminhoRecurso.isEmpty()) {
                    return;
                }

                // Carrega o arquivo de áudio
                InputStream is = GerenciadorAudio.class.getResourceAsStream(caminhoRecurso);
                if (is == null) {
                    System.err.println("❌ Efeito sonoro não encontrado: " + caminhoRecurso);
                    return;
                }

                BufferedInputStream bis = new BufferedInputStream(is);
                AudioInputStream audioStream = AudioSystem.getAudioInputStream(bis);

                // Cria um novo clip para este efeito
                Clip clipEfeito = AudioSystem.getClip();
                clipEfeito.open(audioStream);

                // Configura o volume
                if (clipEfeito.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                    FloatControl gainControl = (FloatControl) clipEfeito.getControl(FloatControl.Type.MASTER_GAIN);
                    float volumeAjustado = Math.max(-80f, Math.min(6f, volume));
                    gainControl.setValue(volumeAjustado);
                }

                // Adiciona à lista de clips ativos (evita garbage collection)
                synchronized (clipsAtivos) {
                    clipsAtivos.add(clipEfeito);
                }

                // Listener para liberar recursos quando terminar
                clipEfeito.addLineListener(event -> {
                    if (event.getType() == LineEvent.Type.STOP) {
                        // Remove da lista e fecha após um pequeno delay
                        new Thread(() -> {
                            try {
                                Thread.sleep(200); // Delay para garantir reprodução completa
                                synchronized (clipsAtivos) {
                                    clipsAtivos.remove(clipEfeito);
                                }
                                clipEfeito.close();
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                            }
                        }).start();
                    }
                });

                // Inicia a reprodução
                clipEfeito.start();

            } catch (Exception e) {
                System.err.println("❌ Erro ao reproduzir efeito sonoro: " + caminhoRecurso);
                // Silencioso - não imprime stack trace para não poluir console
            }
        }).start();
    }

    /**
     * Reproduz um efeito sonoro com volume padrão (0 dB).
     */
    public static void reproduzirEfeitoSonoro(String caminhoRecurso) {
        reproduzirEfeitoSonoro(caminhoRecurso, 0f);
    }
}
