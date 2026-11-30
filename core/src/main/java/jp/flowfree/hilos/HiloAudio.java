package jp.flowfree.hilos;

import com.badlogic.gdx.Gdx;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import jp.flowfree.audio.GestorAudio;
import jp.flowfree.enums.TipoSonido;


public class HiloAudio extends HiloJuego {

    private static final long ESPERA_MINIMA = 60;   

    private final BlockingQueue<TipoSonido> cola = new LinkedBlockingQueue<>();
    private final GestorAudio audio;
    private final long[] ultimaVez = new long[TipoSonido.values().length];

    public HiloAudio(GestorAudio audio) {
        super("Audio");
        this.audio = audio;
    }

  
    public void reproducir(TipoSonido sonido) {
        cola.offer(sonido);
    }

    @Override
    protected void procesar() throws InterruptedException {
        final TipoSonido sonido = cola.take();   

       
        long ahora = System.currentTimeMillis();
        if (ahora - ultimaVez[sonido.ordinal()] < ESPERA_MINIMA) {
            return;
        }
        ultimaVez[sonido.ordinal()] = ahora;

        final float volumen = audio.getVolumenEfectosReal();  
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
