package jp.flowfree.hilos;

import com.badlogic.gdx.Gdx;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import jp.flowfree.audio.GestorAudio;
import jp.flowfree.enums.TipoSonido;

/**
 * Hilo de audio: atiende la cola de sonidos.
 * Cualquier hilo pide un sonido con reproducir(); este hilo decide si suena
 * (silencio, volumen, que no se amontonen) y manda tocarlo al hilo principal,
 * porque libGDX solo permite usar el audio desde ahí.
 */
public class HiloAudio extends HiloJuego {

    private static final long ESPERA_MINIMA = 60;   // milisegundos entre dos sonidos iguales

    private final BlockingQueue<TipoSonido> cola = new LinkedBlockingQueue<>();
    private final GestorAudio audio;
    private final long[] ultimaVez = new long[TipoSonido.values().length];

    public HiloAudio(GestorAudio audio) {
        super("Audio");
        this.audio = audio;
    }

    /** Se puede llamar desde cualquier hilo: solo deja el pedido en la cola */
    public void reproducir(TipoSonido sonido) {
        cola.offer(sonido);
    }

    @Override
    protected void procesar() throws InterruptedException {
        final TipoSonido sonido = cola.take();   // espera hasta que haya un pedido

        // Si el mismo sonido se pidió hace muy poco, no se repite
        long ahora = System.currentTimeMillis();
        if (ahora - ultimaVez[sonido.ordinal()] < ESPERA_MINIMA) {
            return;
        }
        ultimaVez[sonido.ordinal()] = ahora;

        final float volumen = audio.getVolumenEfectosReal();   // 0 si está en silencio
        if (volumen == 0) {
            return;
        }
        Gdx.app.postRunnable(new Runnable() {
            @Override
            public void run() {
                audio.tocar(sonido, volumen);
            }
        });
    }
}
