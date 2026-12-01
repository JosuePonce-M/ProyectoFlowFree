package jp.flowfree.ventanas;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.ScreenUtils;
import java.io.IOException;
import jp.flowfree.Main;
import jp.flowfree.enums.ResultadoNivel;
import jp.flowfree.enums.TipoEvento;
import jp.flowfree.hilos.EventoJuego;
import jp.flowfree.hilos.HiloLogica;
import jp.flowfree.hilos.HiloTemporizador;
import jp.flowfree.hilos.AvisosJuego;
import jp.flowfree.juego.JuegoFlowFree;
import jp.flowfree.juego.Nivel;
import jp.flowfree.modelo.Partida;


public class PantallaJuego extends Pantalla implements AvisosJuego {

    
    private static final float TABLERO_X = 20;
    private static final float TABLERO_Y = 210;
    private static final float TABLERO_LADO = 410;

    private static final Color COLOR_GANAR = Color.valueOf("97C459");
    private static final Color COLOR_PERDER = Color.valueOf("F09595");
    private static final Color CORAZON_LLENO = Color.valueOf("E24B4A");
    private static final Color CORAZON_VACIO = Color.valueOf("555566");

    private JuegoFlowFree juegoFlow;
    private ShapeRenderer pincel;  
    private Label mensaje;
    private Label textoFallos;
    private Label textoMovimientos;
    private Label textoLleno;
    private Label textoTiempo;
    private boolean terminado = false;
    private boolean pausadoPorJugador = false;

    private Partida partida;
    private Label textoPuntaje;
    private Label textoVidas;
    private int segundosJugados = 0;

    // Fin del nivel
    private Actor espacioCorazones = null;
    private int vidasAlTerminar;

    // Menú de pausa 
    private Table capaPausa;
    private Label textoPausaInfo;

   
    private HiloLogica hiloLogica;
    private HiloTemporizador hiloTemporizador;

    public PantallaJuego(Main juego, Partida partida, Nivel nivel) {
        super(juego);
        this.partida = partida;
        juegoFlow = new JuegoFlowFree(nivel);
        juegoFlow.setArea(TABLERO_X, TABLERO_Y, TABLERO_LADO);
        pincel = new ShapeRenderer();
    }

    @Override
    public void construir() {
        Skin skin = juego.getSkin();
        Nivel nivel = juegoFlow.getNivel();
        String nombre = juego.getGestionUsuarios().getUsuarioActual().getNombreCompleto();

      // Parte de arriba
        Table arriba = new Table();
        arriba.setFillParent(true);
        arriba.top().pad(15);
        arriba.add(new Label(juego.texto("juego.nivel", nivel.getNumero()), skin)).expandX().left();
        textoTiempo = new Label(textoReloj(0), skin);
        arriba.add(textoTiempo).expandX();
        Table usuarioArriba = new Table();  
        usuarioArriba.add(new Label(nombre, skin)).padRight(8);
        usuarioArriba.add(crearAvatar(juego.getGestionUsuarios().getUsuarioActual())).size(36);
        arriba.add(usuarioArriba).expandX().right();
        arriba.row();

        // Marcador
        String fallos = "0";
        if (nivel.tieneLimiteFallos()) {
            fallos = "0 / " + nivel.getFallosPermitidos();
        }
        Table marcador = new Table();
        textoPuntaje = agregarDato(marcador, String.valueOf(partida.getPuntajeTotal()), juego.texto("juego.puntaje"), skin);
        textoVidas = agregarDato(marcador, String.valueOf(partida.getVidas()), juego.texto("juego.vidas"), skin);
        textoFallos = agregarDato(marcador, fallos, juego.texto("juego.fallos"), skin);
        textoMovimientos = agregarDato(marcador, "0", juego.texto("juego.movimientos"), skin);
        textoLleno = agregarDato(marcador, "0%", juego.texto("juego.lleno"), skin);
        arriba.add(marcador).colspan(3).expandX().fillX().padTop(20);
        escenario.addActor(arriba);

        //  Abajo: botones 
        Table abajo = new Table();
        abajo.setFillParent(true);
        abajo.bottom().pad(20);

        mensaje = new Label("", skin);
        abajo.add(mensaje).colspan(3).padBottom(15).row();

        TextButton botonDeshacer = new TextButton(juego.texto("juego.deshacer"), skin);
        TextButton botonReiniciar = new TextButton(juego.texto("juego.reiniciar"), skin);
        TextButton botonPausa = new TextButton(juego.texto("juego.pausa"), skin);
        abajo.add(botonDeshacer).width(125).height(40).padRight(10);
        abajo.add(botonReiniciar).width(125).height(40).padRight(10);
        abajo.add(botonPausa).width(125).height(40);
        escenario.addActor(abajo);

       
        // Deshacer
        botonDeshacer.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                if (terminado) {
                    return;
                }
                hiloLogica.enviar(new EventoJuego(TipoEvento.DESHACER, 0, 0));
            }
        });

        // Reiniciar
        botonReiniciar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                if (terminado) {
                    return;
                }
                hiloLogica.enviar(new EventoJuego(TipoEvento.REINICIAR, 0, 0));
            }
        });

        crearZonaTablero();

       // pausa
        botonPausa.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                if (terminado) {
                    return;
                }
                mostrarPausa();
            }
        });

        crearMenuPausa(skin);

        // Se crean y arrancan los hilos
        hiloLogica = new HiloLogica(juegoFlow, this, juego.getAudio());
        hiloTemporizador = new HiloTemporizador(nivel.getTiempoLimite(), this);
        hiloLogica.start();
        hiloTemporizador.start();
    }

    
    private void crearMenuPausa(Skin skin) {
        capaPausa = new Table();
        capaPausa.setFillParent(true);
        capaPausa.setBackground(skin.newDrawable("white", 0, 0, 0, 0.55f));  
        capaPausa.setTouchable(Touchable.enabled);  

        Table panel = new Table();
        panel.setBackground(skin.newDrawable("white", 0.16f, 0.16f, 0.21f, 1));
        panel.pad(20);

        Label titulo = new Label(juego.texto("juego.pausa"), skin);
        titulo.setFontScale(1.5f);
        panel.add(titulo).padBottom(5).row();

        textoPausaInfo = new Label("", skin);
        textoPausaInfo.setColor(0.7f, 0.7f, 0.7f, 1);
        panel.add(textoPausaInfo).padBottom(20).row();

        TextButton botonContinuar = new TextButton(juego.texto("juego.continuar"), skin);
        TextButton botonSalir = new TextButton(juego.texto("juego.salirMapa"), skin);
        panel.add(botonContinuar).width(220).height(40).padBottom(10).row();
        panel.add(botonSalir).width(220).height(40);

        capaPausa.add(panel);
        capaPausa.setVisible(false);
        escenario.addActor(capaPausa);

        botonContinuar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                cerrarPausa();
            }
        });

        botonSalir.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                confirmar(juego.texto("juego.salirMapa"), juego.texto("juego.confirmarSalir"), new Runnable() {
                    @Override
                    public void run() {
                        salirAlMapa();
                    }
                });
            }
        });
    }

    private void mostrarPausa() {
        pausadoPorJugador = true;
        hiloTemporizador.pausar();
        hiloLogica.pausar();
        juegoFlow.setOculto(true);

        String tiempo = juego.texto("juego.tiempo") + " ";
        if (juegoFlow.getNivel().tieneTiempoLimite()) {
            tiempo = juego.texto("juego.tiempoRestante") + " ";
        }
        textoPausaInfo.setText(juego.texto("juego.nivel", juegoFlow.getNivel().getNumero()) + "  ·  " + tiempo + textoTiempo.getText());
        capaPausa.setVisible(true);
        capaPausa.toFront();  
    }

    private void cerrarPausa() {
        capaPausa.setVisible(false);
        pausadoPorJugador = false;
        juegoFlow.setOculto(false);
        hiloTemporizador.reanudar();
        hiloLogica.reanudar();
    }

    
    private void crearZonaTablero() {
        Actor zona = new Actor();
        zona.setBounds(TABLERO_X, TABLERO_Y, TABLERO_LADO, TABLERO_LADO);
        zona.addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent evento, float x, float y, int puntero, int boton) {
                if (terminado || pausadoPorJugador) {
                    return false;
                }
                // El mouse ya no cambia el tablero: solo deja el evento en la cola
                hiloLogica.enviar(new EventoJuego(TipoEvento.PRESIONAR, filaDe(y), columnaDe(x)));
                return true;
            }

            @Override
            public void touchDragged(InputEvent evento, float x, float y, int puntero) {
                hiloLogica.enviar(new EventoJuego(TipoEvento.MOVER, filaDe(y), columnaDe(x)));
            }

            @Override
            public void touchUp(InputEvent evento, float x, float y, int puntero, int boton) {
                hiloLogica.enviar(new EventoJuego(TipoEvento.SOLTAR, 0, 0));
            }
        });
        escenario.addActor(zona);
    }

    
    private int filaDe(float y) {
        return juegoFlow.filaEn(TABLERO_Y + y);
    }

    private int columnaDe(float x) {
        return juegoFlow.columnaEn(TABLERO_X + x);
    }

    private void actualizarMarcador() {
        Nivel nivel = juegoFlow.getNivel();
        String fallos = String.valueOf(juegoFlow.getFallos());
        if (nivel.tieneLimiteFallos()) {
            fallos = fallos + " / " + nivel.getFallosPermitidos();
        }
        textoFallos.setText(fallos);
        textoMovimientos.setText(String.valueOf(juegoFlow.getMovimientos()));
        textoLleno.setText(juegoFlow.getPorcentajeLleno() + "%");
    }


    
    private Label agregarDato(Table marcador, String valor, String nombre, Skin skin) {
        Table dato = new Table();
        Label textoValor = new Label(valor, skin);
        dato.add(textoValor).row();
        Label etiqueta = new Label(nombre, skin);
        etiqueta.setColor(0.6f, 0.6f, 0.6f, 1);
        dato.add(etiqueta);
        marcador.add(dato).expandX();
        return textoValor;
    }

    // Avisos de los hilos 

    @Override
    public void alCambiarTablero() {
        actualizarMarcador();
    }

    @Override
    public void alGanar() {
        ganarNivel();
    }

    @Override
    public void alLlegarLimiteFallos() {
        perderNivel(juego.texto("juego.limiteFallos"), ResultadoNivel.FALLOS);
    }

    @Override
    public void alPasarSegundo(int segundos) {
        segundosJugados = segundos;
        textoTiempo.setText(textoReloj(segundos));
    }

    @Override
    public void alAgotarseTiempo() {
        perderNivel(juego.texto("juego.sinTiempo"), ResultadoNivel.TIEMPO);
    }

   
    // Fin del nivel 

    private void ganarNivel() {
        if (terminar() == false) {
            return;
        }
        int nivel = juegoFlow.getNivel().getNumero();
        int puntaje = calcularPuntaje();
        partida.completarNivel(nivel, puntaje);
        guardarPartida();
        registrarEstadisticas(ResultadoNivel.GANADO, puntaje);
        vidasAlTerminar = partida.getVidas();

        String detalle = juego.texto("fin.detalle", bonoTiempo(), castigoFallos());
        mostrarFin(juego.texto("fin.completado"), true, String.valueOf(puntaje), detalle, true);
    }

    private void perderNivel(String motivo, ResultadoNivel resultado) {
        if (terminar() == false) {
            return;
        }
        registrarEstadisticas(resultado, 0);
        boolean perdioTodas = partida.perderVida();
        guardarPartida();
        if (perdioTodas) {
            vidasAlTerminar = 0;   
            mostrarFin(juego.texto("fin.sinVidas"), false, null, juego.texto("fin.vuelveNivel1"), false);
            return;
        }
        vidasAlTerminar = partida.getVidas();
        mostrarFin(motivo, false, null, juego.texto("fin.perdisteVida"), true);
    }

    // Salir te resta una vida
    private void salirAlMapa() {
        if (terminar() == false) {
            return;
        }
        registrarEstadisticas(ResultadoNivel.ABANDONADO, 0);
        boolean perdioTodas = partida.perderVida();
        guardarPartida();
        if (perdioTodas) {
            avisar(juego.texto("fin.sinVidas"), juego.texto("fin.perdisteTodas"), new Runnable() {
                @Override
                public void run() {
                    juego.regresar();
                }
            });
            return;
        }
        juego.regresar();
    }

    // Marca el nivel como terminado
   
    private boolean terminar() {
        if (terminado) {
            return false;
        }
        terminado = true;
        detenerHilos();
        partida.sumarTiempo(segundosJugados);
        return true;
    }

    // Se llama una vez al terminar el nivel (antes de que la partida pueda reiniciarse)
    private void registrarEstadisticas(ResultadoNivel resultado, int puntaje) {
        try {
            juego.getGestionUsuarios().registrarNivel(partida.getNumero(), juegoFlow.getNivel().getNumero(),
                    resultado, puntaje, segundosJugados);
        } catch (IOException e) {
            mensaje.setText(juego.texto("error.guardarEstadisticas"));
        }
    }

    private int calcularPuntaje() {
        return Math.max(0, 100 + bonoTiempo() - castigoFallos());
    }

    private int bonoTiempo() {
        Nivel nivel = juegoFlow.getNivel();
        if (nivel.tieneTiempoLimite()) {
            return 2 * Math.max(0, nivel.getTiempoLimite() - segundosJugados);
        }
        return Math.max(0, 60 - segundosJugados);
    }

    private int castigoFallos() {
        return 10 * (juegoFlow.getFallos() / 3);
    }

    
    // puntaje es null cuando se pierde 
    private void mostrarFin(String titulo, boolean gano, String puntaje, String detalle, boolean puedeRepetir) {
        Skin skin = juego.getSkin();

        Table capa = new Table();
        capa.setFillParent(true);
        capa.setBackground(skin.newDrawable("white", 0, 0, 0, 0.55f));
        capa.setTouchable(Touchable.enabled);

        Table panel = new Table();
        panel.setBackground(skin.newDrawable("white", 0.16f, 0.16f, 0.21f, 1));
        panel.pad(20);

        Label textoTitulo = new Label(titulo, skin);
        textoTitulo.setFontScale(1.4f);
        if (gano) {
            textoTitulo.setColor(COLOR_GANAR);
        } else {
            textoTitulo.setColor(COLOR_PERDER);
        }
        panel.add(textoTitulo).padBottom(8).row();

        if (puntaje == null) {
            
        } else {
            Label textoPuntajeFin = new Label(puntaje, skin);
            textoPuntajeFin.setFontScale(2f);
            panel.add(textoPuntajeFin).row();
        }

        Label textoDetalle = new Label(detalle, skin);
        textoDetalle.setColor(0.7f, 0.7f, 0.7f, 1);
        panel.add(textoDetalle).padBottom(12).row();

        Label textoDatos = new Label(juego.texto("fin.datos", juegoFlow.getFallos(), juegoFlow.getMovimientos()), skin);
        panel.add(textoDatos).padBottom(12).row();

        
        espacioCorazones = new Actor();
        panel.add(espacioCorazones).width(110).height(24).padBottom(16).row();

        if (puedeRepetir) {
            TextButton botonRepetir = new TextButton(juego.texto("fin.repetir"), skin);
            panel.add(botonRepetir).width(220).height(40).padBottom(10).row();
            botonRepetir.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent evento, Actor actor) {
                    repetirNivel();
                }
            });
        }

        TextButton botonMapa = new TextButton(juego.texto("fin.volverMapa"), skin);
        panel.add(botonMapa).width(220).height(40);
        botonMapa.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                juego.regresar();
            }
        });

        capa.add(panel);
        escenario.addActor(capa);
    }

    private void dibujarCorazones() {
       
        Vector2 posicion = espacioCorazones.localToStageCoordinates(new Vector2(0, 0));
        pincel.begin(ShapeRenderer.ShapeType.Filled);
        for (int k = 0; k < Partida.VIDAS_INICIALES; k++) {
            if (k < vidasAlTerminar) {
                pincel.setColor(CORAZON_LLENO);
            } else {
                pincel.setColor(CORAZON_VACIO);
            }
            corazon(posicion.x + 21 + k * 34, posicion.y + 16);
        }
        pincel.end();
    }

    private void corazon(float x, float y) {
        pincel.circle(x - 6, y, 7, 20);
        pincel.circle(x + 6, y, 7, 20);
        pincel.triangle(x - 13, y - 2, x + 13, y - 2, x, y - 16);
    }

    private void guardarPartida() {
        try {
            juego.getGestionUsuarios().guardarPartida(partida);
        } catch (IOException e) {
            mensaje.setText(juego.texto("error.guardarPartida"));
        }
        textoPuntaje.setText(String.valueOf(partida.getPuntajeTotal()));
        textoVidas.setText(String.valueOf(partida.getVidas()));
    }

   
    private void repetirNivel() {
        Nivel nivel = juegoFlow.getNivel();
        juego.regresar();
        juego.AbrirPantalla(new PantallaJuego(juego, partida, nivel));
    }

    private String textoReloj(int segundosPasados) {
        int mostrar = segundosPasados;
        Nivel nivel = juegoFlow.getNivel();
        if (nivel.tieneTiempoLimite()) {
            mostrar = Math.max(0, nivel.getTiempoLimite() - segundosPasados);
        }
        return String.format("%02d:%02d", mostrar / 60, mostrar % 60);
    }

    private void detenerHilos() {
        if (hiloLogica == null) {
            return;
        }
        hiloLogica.detener();
        hiloTemporizador.detener();
    }

  
    @Override
    public void pause() {
        if (hiloLogica == null) {
            return;
        }
        hiloTemporizador.pausar();
        hiloLogica.pausar();
    }

    @Override
    public void resume() {
        if (hiloLogica == null || pausadoPorJugador) {
            return;
        }
        hiloTemporizador.reanudar();
        hiloLogica.reanudar();
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.1f, 0.1f, 0.15f, 1);
        juegoFlow.actualizar(delta);

        escenario.getViewport().apply();
        pincel.setProjectionMatrix(escenario.getViewport().getCamera().combined);
        juegoFlow.dibujar(pincel);

        escenario.act(delta);
        escenario.draw();

        if (espacioCorazones != null) {
            dibujarCorazones();  
        }
    }

    @Override
    public void dispose() {
        detenerHilos();   
        super.dispose();
        pincel.dispose();
    }
}
