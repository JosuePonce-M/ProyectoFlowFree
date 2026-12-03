package jp.flowfree.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import jp.flowfree.enums.TipoSonido;
import jp.flowfree.hilos.HiloAudio;
import jp.flowfree.modelo.Partida;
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

    public static final float DURACION_FUNDIDO = 1.2f;   

    private Music[] pistas = new Music[TOTAL_PISTAS];
    private Music[] pistasNivel = new Music[Partida.TOTAL_NIVELES];
    private int nivelActual = 0;        
    private Object pantallaNivel = null;  

    private Music siguiente = null;       
    private boolean cambiando = false;    
    private float fuerza = 0;            
    private boolean nivelTerminado = false;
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
        for (int i = 0; i < Partida.TOTAL_NIVELES; i++) {
            pistasNivel[i] = cargarArchivo("audio/nivel" + (i + 1));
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
        return cargarArchivo("audio/musica" + numero);
    }

    // Busca nombre.mp3
    private Music cargarArchivo(String nombre) {
        FileHandle archivo = Gdx.files.internal(nombre + ".mp3");
        if (archivo.exists() == false) {
            archivo = Gdx.files.internal(nombre + ".ogg");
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
        sonando.setVolume(volumen * fuerza);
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

    // Música de cada nivel

    public void entrarNivel(Object pantalla, int nivel) {
        pantallaNivel = pantalla;
        nivelActual = nivel;
        nivelTerminado = false;
        actualizarMusica();
    }

    /** Al ganar o perder: la música del nivel baja  */
    public void terminarNivel(Object pantalla) {
        if (pantalla != pantallaNivel) {
            return;
        }
        nivelTerminado = true;
        actualizarMusica();
    }

    public void salirNivel(Object pantalla) {
        if (pantalla != pantallaNivel) {
            return;   
        }
        pantallaNivel = null;
        nivelActual = 0;
        nivelTerminado = false;
        actualizarMusica();
    }

    
    public void actualizar(float delta) {
        if (preferencias == null || sonando == null) {
            return;
        }
        float paso = delta / DURACION_FUNDIDO;
        if (cambiando) {
            fuerza = fuerza - paso;
            if (fuerza <= 0) {
               
                sonando.stop();
                cambiando = false;
                Music proxima = siguiente;
                siguiente = null;
                iniciar(proxima);
                return;
            }
        } else if (fuerza < 1) {
            fuerza = Math.min(1, fuerza + paso);
        }
        sonando.setVolume(preferencias.getVolumenMusica() * fuerza);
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
        if (vistaPrevia == 0 && nivelActual > 0 && pistasNivel[nivelActual - 1] != null) {
            nueva = pistasNivel[nivelActual - 1];
        }
        if (debeSonar == false || nueva == null) {
            detenerSonando();
            return;
        }
        if (vistaPrevia == 0 && nivelActual > 0 && nivelTerminado) {
            nueva = null;   
        }
        cambiarA(nueva);
    }

   
    private void cambiarA(Music nueva) {
        if (sonando == null) {
            iniciar(nueva);
            return;
        }
        if (nueva == sonando) {
            cambiando = false;   
            siguiente = null;
            sonando.setVolume(preferencias.getVolumenMusica() * fuerza);
            return;
        }
        siguiente = nueva;
        cambiando = true;
    }

    private void iniciar(Music pista) {
        sonando = pista;
        fuerza = 0;
        if (pista == null) {
            return;
        }
        pista.setVolume(0);
        pista.play();
    }

    private void detenerSonando() {
        siguiente = null;
        cambiando = false;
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
        for (Music pista : pistasNivel) {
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
