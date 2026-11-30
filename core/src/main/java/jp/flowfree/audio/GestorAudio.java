package jp.flowfree.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import jp.flowfree.enums.TipoSonido;
import jp.flowfree.hilos.HiloAudio;
import jp.flowfree.modelo.Preferencias;


public class GestorAudio {

    public static final int TOTAL_PISTAS = 6;
   
    public static final String[] NOMBRES_PISTAS = {
        "Puzzle Game Loop",
        "Ping Pong",
        "Cossack Puzzle",
        "Assembled With Chair",
        "Cube Focus",
        "Quiz Thinking"
    };

    private Music[] pistas = new Music[TOTAL_PISTAS];
    private Sound[] sonidos = new Sound[TipoSonido.values().length];
    private HiloAudio hiloAudio;

    private Preferencias preferencias = null;   
    private Music sonando = null;               
    private int vistaPrevia = 0;                

    
    private float volumenEfectos = 0.8f;
    private boolean silencio = false;

    public GestorAudio() {
        for (int i = 0; i < TOTAL_PISTAS; i++) {
            pistas[i] = cargarMusica(i + 1);
        }
        sonidos[TipoSonido.CLIC.ordinal()] = cargarSonido("clic");
        sonidos[TipoSonido.ACIERTO.ordinal()] = cargarSonido("acierto");
        sonidos[TipoSonido.FALLO.ordinal()] = cargarSonido("fallo");
        sonidos[TipoSonido.VICTORIA.ordinal()] = cargarSonido("victoria");

        hiloAudio = new HiloAudio(this);
        hiloAudio.start();
    }

    // Busca audio/musicaN.mp3 o .ogg. 
    private Music cargarMusica(int numero) {
        FileHandle archivo = Gdx.files.internal("audio/musica" + numero + ".mp3");
        if (archivo.exists() == false) {
            archivo = Gdx.files.internal("audio/musica" + numero + ".ogg");
        }
        if (archivo.exists() == false) {
            return null;
        }
        Music musica = Gdx.audio.newMusic(archivo);
        musica.setLooping(true);
        return musica;
    }

    private Sound cargarSonido(String nombre) {
        return Gdx.audio.newSound(Gdx.files.internal("audio/" + nombre + ".wav"));
    }

   
    public void aplicarPreferencias(Preferencias preferencias) {
        this.preferencias = preferencias;
        synchronized (this) {
            volumenEfectos = preferencias.getVolumenEfectos();
            silencio = preferencias.isSilencio();
        }
        actualizarMusica();
    }

    /** Se llama al cerrar sesión o eliminar la cuenta */
    public void detenerTodo() {
        detenerSonando();
        preferencias = null;
        vistaPrevia = 0;
    }

    

    public void elegirPista(int numero) {
        vistaPrevia = 0;
        preferencias.setPistaMenu(numero);
        actualizarMusica();
    }

    public void setVolumenMusica(float volumen) {
        preferencias.setVolumenMusica(volumen);
        if (sonando == null) {
            return;
        }
        sonando.setVolume(volumen);
    }

    public void setVolumenEfectos(float volumen) {
        preferencias.setVolumenEfectos(volumen);
        synchronized (this) {
            volumenEfectos = volumen;
        }
    }

    public void setMusicaActiva(boolean activa) {
        preferencias.setMusicaActiva(activa);
        actualizarMusica();
    }

    public void setSilencio(boolean silenciar) {
        preferencias.setSilencio(silenciar);
        synchronized (this) {
            silencio = silenciar;
        }
        actualizarMusica();
    }

    /** Escucha una pista sin elegirla */
    public void escucharVistaPrevia(int numero) {
        vistaPrevia = numero;
        actualizarMusica();
    }

  
    public void detenerVistaPrevia() {
        if (vistaPrevia == 0) {
            return;
        }
        vistaPrevia = 0;
        actualizarMusica();
    }

    public int getVistaPrevia() {
        return vistaPrevia;
    }

    public boolean existePista(int numero) {
        if (pistas[numero - 1] == null) {
            return false;
        }
        return true;
    }

    //  Efectos 

    /** Pide un efecto */
    public void sonar(TipoSonido sonido) {
        hiloAudio.reproducir(sonido);
    }

   
    public synchronized float getVolumenEfectosReal() {
        if (silencio) {
            return 0;
        }
        return volumenEfectos;
    }

   
    public void tocar(TipoSonido sonido, float volumen) {
        sonidos[sonido.ordinal()].play(volumen);
    }

    // Música 

   
    private void actualizarMusica() {
        if (preferencias == null) {
            detenerSonando();
            return;
        }
        int numero = preferencias.getPistaMenu();
        boolean debeSonar = preferencias.isMusicaActiva() && preferencias.isSilencio() == false;
        if (vistaPrevia > 0) {
            numero = vistaPrevia;
            debeSonar = preferencias.isSilencio() == false;  
        }
        Music nueva = pistas[numero - 1];
        if (debeSonar == false || nueva == null) {
            detenerSonando();
            return;
        }
        if (nueva == sonando) {
            sonando.setVolume(preferencias.getVolumenMusica());
            return;
        }
        detenerSonando();
        sonando = nueva;
        sonando.setVolume(preferencias.getVolumenMusica());
        sonando.play();
    }

    private void detenerSonando() {
        if (sonando == null) {
            return;
        }
        sonando.stop();
        sonando = null;
    }

    public void dispose() {
        hiloAudio.detener();
        for (Music pista : pistas) {
            if (pista == null) {
                continue;
            }
            pista.dispose();
        }
        for (Sound sonido : sonidos) {
            sonido.dispose();
        }
    }
}
