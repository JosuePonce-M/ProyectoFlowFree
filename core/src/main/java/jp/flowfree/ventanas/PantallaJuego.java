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
import com.badlogic.gdx.utils.Align;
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

    // Color de las tarjetas del encabezado (el mismo de los paneles de pausa y fin)
    private static final Color COLOR_TARJETA = new Color(0.16f, 0.16f, 0.21f, 1);

    
    private static final float TABLERO_X = 20;
    private static final float TABLERO_Y = 210;
    private static final float TABLERO_LADO = 410;

    private static final Color COLOR_GANAR = Color.valueOf("97C459");
    private static final Color COLOR_PERDER = Color.valueOf("F09595");
    private static final Color CORAZON_LLENO = Color.valueOf("E24B4A");
    private static final Color CORAZON_VACIO = Color.valueOf("555566");
    private static final Color COLOR_NUEVO_FONDO = Color.valueOf("3A3320");
    private static final Color COLOR_NUEVO_TEXTO = Color.valueOf("FAC775");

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

   
    private Table capaInicio;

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
        arriba.top().pad(12);

        // Tarjeta de arriba: nivel, reloj y usuario
        Table filaSuperior = new Table();
        filaSuperior.setBackground(skin.newDrawable("redondeado", COLOR_TARJETA));
        filaSuperior.pad(6, 15, 6, 12);
        filaSuperior.add(new Label(juego.texto("juego.nivel", nivel.getNumero()), skin)).expandX().left();
        textoTiempo = new Label(textoReloj(0), skin);
        filaSuperior.add(textoTiempo).expandX();
        Table usuarioArriba = new Table();  
        usuarioArriba.add(new Label(nombre, skin)).padRight(8);
        usuarioArriba.add(crearAvatar(juego.getGestionUsuarios().getUsuarioActual())).size(36);
        filaSuperior.add(usuarioArriba).expandX().right();
        arriba.add(filaSuperior).expandX().fillX().row();

        // Marcador
        String fallos = "0";
        if (nivel.tieneLimiteFallos()) {
            fallos = "0 / " + nivel.getFallosPermitidos();
        }
        Table marcador = new Table();
        marcador.setBackground(skin.newDrawable("redondeado", COLOR_TARJETA));
        marcador.pad(8, 5, 8, 5);
        textoPuntaje = agregarDato(marcador, String.valueOf(partida.getPuntajeTotal()), juego.texto("juego.puntaje"), skin);
        textoVidas = agregarDato(marcador, String.valueOf(partida.getVidas()), juego.texto("juego.vidas"), skin);
        textoFallos = agregarDato(marcador, fallos, juego.texto("juego.fallos"), skin);
        textoMovimientos = agregarDato(marcador, "0", juego.texto("juego.movimientos"), skin);
        textoLleno = agregarDato(marcador, "0%", juego.texto("juego.lleno"), skin);
        arriba.add(marcador).expandX().fillX().padTop(10);
        escenario.addActor(arriba);

        //  Abajo: botones 
        Table abajo = new Table();
        abajo.setFillParent(true);
        abajo.bottom().pad(20);

        mensaje = new Label("", skin);
        mensaje.setWrap(true);
        mensaje.setAlignment(Align.center);
        abajo.add(mensaje).colspan(2).width(395).padBottom(15).row();

        TextButton botonDeshacer = new TextButton(juego.texto("juego.deshacer"), skin);
        TextButton botonPausa = new TextButton(juego.texto("juego.pausa"), skin);
        abajo.add(botonDeshacer).width(190).height(40).padRight(15);
        abajo.add(botonPausa).width(190).height(40);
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

      
        mostrarInicio(skin);

      
        juego.getAudio().entrarNivel(this, juegoFlow.getNivel().getNumero());
    }

    // Panel de instrucciones: objetivo, lo nuevo del nivel, reglas y vidas
    private void mostrarInicio(Skin skin) {
        Nivel nivel = juegoFlow.getNivel();
        juegoFlow.setOculto(true);   // el tablero no se ve hasta empezar

        capaInicio = new Table();
        capaInicio.setFillParent(true);
        capaInicio.setBackground(skin.newDrawable("white", 0, 0, 0, 0.55f));
        capaInicio.setTouchable(Touchable.enabled);

        Table panel = new Table();
        panel.setBackground(skin.newDrawable("redondeado", 0.16f, 0.16f, 0.21f, 1));
        panel.pad(20);

        Label titulo = new Label(juego.texto("juego.nivel", nivel.getNumero()), skin, "titulo");
        panel.add(titulo).colspan(2).padBottom(10).row();

        Label objetivo = new Label(juego.texto(nivel.getDescripcion()), skin);
        objetivo.setWrap(true);
        objetivo.setAlignment(Align.center);
        objetivo.setColor(0.8f, 0.8f, 0.8f, 1);
        panel.add(objetivo).colspan(2).width(300).padBottom(12).row();

       
        if (nivel.getNovedad() == null) {
           
        } else {
            Table recuadro = new Table();
            recuadro.setBackground(skin.newDrawable("white", COLOR_NUEVO_FONDO));
            recuadro.pad(8);
            Label textoNuevo = new Label(juego.texto("nivel.nuevo") + " " + juego.texto(nivel.getNovedad()), skin);
            textoNuevo.setWrap(true);
            textoNuevo.setColor(COLOR_NUEVO_TEXTO);
            recuadro.add(textoNuevo).width(284);
            panel.add(recuadro).colspan(2).width(300).padBottom(12).row();
        }

        // Reglas del nivel
        agregarRegla(panel, juego.texto("inicio.tablero"), juego.texto("inicio.tamano", nivel.getTamano(), nivel.getTamano()), skin);
        String tiempo = juego.texto("inicio.sinLimite");
        if (nivel.tieneTiempoLimite()) {
            tiempo = juego.texto("inicio.segundos", nivel.getTiempoLimite());
        }
        agregarRegla(panel, juego.texto("inicio.tiempo"), tiempo, skin);
        String fallos = juego.texto("inicio.sinLimite");
        String vidas = juego.texto("inicio.vidasNo");
        if (nivel.tieneTiempoLimite()) {
            vidas = juego.texto("inicio.vidasTiempo");
        }
        if (nivel.tieneLimiteFallos()) {
            fallos = juego.texto("inicio.maxFallos", nivel.getFallosPermitidos());
            vidas = juego.texto("inicio.vidasTiempoFallos", nivel.getFallosPermitidos());
        }
        agregarRegla(panel, juego.texto("inicio.fallos"), fallos, skin);
        agregarRegla(panel, juego.texto("inicio.vidas"), vidas, skin);

    
        vidasAlTerminar = partida.getVidas();
        espacioCorazones = new Actor();
        panel.add(espacioCorazones).colspan(2).width(110).height(24).padTop(10).padBottom(15).row();

        TextButton botonEmpezar = new TextButton(juego.texto("inicio.empezar"), skin);
        marcarPrincipal(botonEmpezar);
        TextButton botonMapa = new TextButton(juego.texto("fin.volverMapa"), skin);
        panel.add(botonEmpezar).colspan(2).width(220).height(40).padBottom(10).row();
        panel.add(botonMapa).colspan(2).width(220).height(40);

        capaInicio.add(panel);
        escenario.addActor(capaInicio);

        botonEmpezar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                empezarNivel();
            }
        });

        // El nivel no empezó: salir no cuesta vida ni cuenta en las estadísticas
        botonMapa.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                juego.regresar();
            }
        });
    }

    private void agregarRegla(Table panel, String nombre, String valor, Skin skin) {
        Label etiqueta = new Label(nombre, skin);
        etiqueta.setColor(0.6f, 0.6f, 0.6f, 1);
        panel.add(etiqueta).left().width(110).padBottom(4);
        panel.add(new Label(valor, skin)).right().width(190).padBottom(4).row();
    }

   
    private void empezarNivel() {
        capaInicio.remove();
        espacioCorazones = null;
        juegoFlow.setOculto(false);

        hiloLogica = new HiloLogica(juegoFlow, this, juego.getAudio());
        hiloTemporizador = new HiloTemporizador(juegoFlow.getNivel().getTiempoLimite(), this);
        hiloLogica.start();
        hiloTemporizador.start();
    }

    private void crearMenuPausa(Skin skin) {
        capaPausa = new Table();
        capaPausa.setFillParent(true);
        capaPausa.setBackground(skin.newDrawable("white", 0, 0, 0, 0.55f));  
        capaPausa.setTouchable(Touchable.enabled);  

        Table panel = new Table();
        panel.setBackground(skin.newDrawable("redondeado", 0.16f, 0.16f, 0.21f, 1));
        panel.pad(20);

        Label titulo = new Label(juego.texto("juego.pausa"), skin, "titulo");
        panel.add(titulo).padBottom(5).row();

        textoPausaInfo = new Label("", skin);
        textoPausaInfo.setColor(0.7f, 0.7f, 0.7f, 1);
        panel.add(textoPausaInfo).padBottom(20).row();

        TextButton botonContinuar = new TextButton(juego.texto("juego.continuar"), skin);
        TextButton botonReiniciarNivel = new TextButton(juego.texto("juego.reiniciarNivel"), skin);
        TextButton botonAudio = new TextButton(juego.texto("juego.ajustarAudio"), skin);
        TextButton botonSalir = new TextButton(juego.texto("juego.salirMapa"), skin);
        marcarPrincipal(botonContinuar);
        panel.add(botonContinuar).width(240).height(40).padBottom(10).row();
        panel.add(botonReiniciarNivel).width(240).height(40).padBottom(10).row();
        panel.add(botonAudio).width(240).height(40).padBottom(10).row();
        panel.add(botonSalir).width(240).height(40);

        capaPausa.add(panel);
        capaPausa.setVisible(false);
        escenario.addActor(capaPausa);

        botonContinuar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                cerrarPausa();
            }
        });

       
        botonReiniciarNivel.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                confirmar(juego.texto("juego.reiniciarNivel"), juego.texto("juego.confirmarReiniciar"), new Runnable() {
                    @Override
                    public void run() {
                        if (terminar()) {
                            registrarEstadisticas(ResultadoNivel.ABANDONADO, 0);
                        }
                        repetirNivel();
                    }
                });
            }
        });

      
        botonAudio.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                juego.AbrirPantalla(new PantallaAudio(juego, true));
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
        partida.completarNivel(nivel, puntaje, segundosJugados);
        guardarPartida();
        registrarEstadisticas(ResultadoNivel.GANADO, puntaje);
        vidasAlTerminar = partida.getVidas();

        // Al ganar el último nivel sale el resumen de toda la partida
        if (nivel == Partida.TOTAL_NIVELES) {
            mostrarResumen();
            return;
        }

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
        String detalle = juego.texto("fin.perdisteVida");
        if (partida.estaCompletada()) {
            detalle = juego.texto("fin.sinCastigo");   // partida terminada: repetir niveles no cuesta vidas
        }
        mostrarFin(motivo, false, null, detalle, true);
    }

    // Salir te resta una vida
    private void salirAlMapa() {
        if (terminar() == false) {
            return;
        }
        registrarEstadisticas(ResultadoNivel.ABANDONADO, 0);
        guardarPartida();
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
        juego.getAudio().terminarNivel(this);   
        return true;
    }

    // Se llama una vez al terminar el nivel 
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
        panel.setBackground(skin.newDrawable("redondeado", 0.16f, 0.16f, 0.21f, 1));
        panel.pad(20);

        Label textoTitulo = new Label(titulo, skin, "titulo");
        if (gano) {
            textoTitulo.setColor(COLOR_GANAR);
        } else {
            textoTitulo.setColor(COLOR_PERDER);
        }
        panel.add(textoTitulo).padBottom(8).row();

        if (puntaje == null) {
            
        } else {
            Label textoPuntajeFin = new Label(puntaje, skin, "titulo");
            panel.add(textoPuntajeFin).row();
        }

        Label textoDetalle = new Label(detalle, skin);
        textoDetalle.setColor(0.7f, 0.7f, 0.7f, 1);
        panel.add(textoDetalle).padBottom(12).row();

        String tiempo = String.format("%d:%02d", segundosJugados / 60, segundosJugados % 60);
        Label textoDatos = new Label(juego.texto("fin.datos", juegoFlow.getFallos(), juegoFlow.getMovimientos(), tiempo), skin);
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

    // ===== Resumen al terminar los 5 niveles =====

    private void mostrarResumen() {
        Skin skin = juego.getSkin();
        ponerFondo();   

        Table capa = new Table();
        capa.setFillParent(true);
        capa.setTouchable(Touchable.enabled);

        Table panel = crearPanel();
        panel.pad(25);

        Label titulo = new Label(juego.texto("fin.felicidades"), skin, "titulo");
        titulo.setColor(COLOR_GANAR);
        panel.add(titulo).colspan(3).row();
        panel.add(new Label(juego.texto("fin.completaste"), skin)).colspan(3).padBottom(4).row();
        Label textoPartida = new Label(juego.texto("partidas.partida", partida.getNumero()), skin);
        textoPartida.setColor(0.7f, 0.7f, 0.75f, 1);
        panel.add(textoPartida).colspan(3).padBottom(15).row();

        panel.add(new Label(String.valueOf(partida.getPuntajeTotal()), skin, "titulo")).colspan(3).row();
        Label textoTotal = new Label(juego.texto("fin.puntajeTotal"), skin);
        textoTotal.setColor(0.7f, 0.7f, 0.75f, 1);
        panel.add(textoTotal).colspan(3).padBottom(18).row();

        // Tabla: nivel, puntaje y tiempo
        agregarFilaResumen(panel, juego.texto("fin.nivel"), juego.texto("juego.puntaje"), juego.texto("inicio.tiempo"), true, skin);
        for (int nivel = 1; nivel <= Partida.TOTAL_NIVELES; nivel++) {
            String tiempo = "-";
            if (partida.getTiempo(nivel) > 0) {
                int segundos = partida.getTiempo(nivel);
                tiempo = String.format("%d:%02d", segundos / 60, segundos % 60);
            }
            agregarFilaResumen(panel, juego.texto("juego.nivel", nivel), String.valueOf(partida.getPuntaje(nivel)), tiempo, false, skin);
        }
        long total = partida.getTiempoJugado();
        Label textoTiempoTotal = new Label(juego.texto("fin.tiempoTotal"), skin);
        panel.add(textoTiempoTotal).colspan(2).left().padTop(12);
        panel.add(new Label((total / 60) + " min " + (total % 60) + " s", skin)).right().padTop(12).row();

        // Corazones con los que terminó
        vidasAlTerminar = partida.getVidas();
        espacioCorazones = new Actor();
        panel.add(espacioCorazones).colspan(3).width(110).height(24).padTop(15).padBottom(15).row();

        TextButton botonMapa = new TextButton(juego.texto("fin.volverMapa"), skin);
        marcarPrincipal(botonMapa);
        panel.add(botonMapa).colspan(3).width(260).height(44);

        capa.add(panel).width(380);
        escenario.addActor(capa);

        botonMapa.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                juego.regresar();
            }
        });
    }

    private void agregarFilaResumen(Table panel, String nivel, String puntaje, String tiempo, boolean encabezado, Skin skin) {
        Label a = new Label(nivel, skin);
        Label b = new Label(puntaje, skin);
        Label c = new Label(tiempo, skin);
        if (encabezado) {
            a.setColor(0.6f, 0.6f, 0.65f, 1);
            b.setColor(0.6f, 0.6f, 0.65f, 1);
            c.setColor(0.6f, 0.6f, 0.65f, 1);
        }
        panel.add(a).left().expandX().padBottom(6);
        panel.add(b).center().width(90).padBottom(6);
        panel.add(c).right().width(80).padBottom(6).row();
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
        juego.getAudio().salirNivel(this); 
        detenerHilos();   
        super.dispose();
        pincel.dispose();
    }
}
