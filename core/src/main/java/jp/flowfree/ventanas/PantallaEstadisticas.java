package jp.flowfree.ventanas;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import jp.flowfree.util.ListaEnlazada;
import java.util.Date;
import jp.flowfree.Main;
import jp.flowfree.enums.ResultadoNivel;
import jp.flowfree.modelo.Estadisticas;
import jp.flowfree.modelo.RegistroPartida;
import jp.flowfree.modelo.Usuario;


public class PantallaEstadisticas extends Pantalla {

    private static final Color AZUL = new Color(0.22f, 0.54f, 0.87f, 1);
    private static final Color GRIS = new Color(0.6f, 0.6f, 0.6f, 1);
    private static final Color VERDE = new Color(0.59f, 0.77f, 0.35f, 1);
    private static final Color ROJO = new Color(0.94f, 0.58f, 0.58f, 1);
    private static final Color FILA_PROPIA = new Color(0.13f, 0.21f, 0.35f, 1);
    private static final int TOP = 10;

    private SimpleDateFormat formatoFecha = new SimpleDateFormat("dd/MM");
    private Table contenido;         
    private TextButton pestanaMias;
    private TextButton pestanaRanking;

    public PantallaEstadisticas(Main juego) {
        super(juego);
    }

    @Override
    public void construir() {
        Skin skin = juego.getSkin();
        ponerFondoSuave();   // primero, para que quede detrás de todo
        Usuario usuario = juego.getGestionUsuarios().getUsuarioActual();

        Table esquina = new Table();
        esquina.setFillParent(true);
        esquina.top().right().pad(15);
        esquina.add(new Label(usuario.getNombreCompleto(), skin)).padRight(8);
        esquina.add(crearAvatar(usuario)).size(36);
        escenario.addActor(esquina);

        Table tabla = crearPanel();  

        // Pestañas
        pestanaMias = new TextButton(juego.texto("estad.mias"), skin);
        pestanaRanking = new TextButton(juego.texto("estad.ranking"), skin);
        Table pestanas = new Table();
        pestanas.add(pestanaMias).width(200).height(40);
        pestanas.add(pestanaRanking).width(200).height(40);
        tabla.add(pestanas).padBottom(20).row();

        contenido = new Table();
        contenido.top();
        tabla.add(contenido).expand().fill().top();
        mostrarPanel(tabla, 440, 600);

        Table abajo = new Table();
        abajo.setFillParent(true);
        abajo.bottom().right().pad(15);
        TextButton botonVolver = new TextButton(juego.texto("comun.volver"), skin);
        abajo.add(botonVolver).width(110).height(40);
        escenario.addActor(abajo);

        pestanaMias.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                mostrarMisEstadisticas();
            }
        });

        pestanaRanking.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                mostrarRanking();
            }
        });

        botonVolver.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                juego.regresar();
            }
        });

        mostrarMisEstadisticas();
    }

    //  Pestaña 1 

    private void mostrarMisEstadisticas() {
        marcarPestana(pestanaMias, pestanaRanking);
        Skin skin = juego.getSkin();
        Estadisticas estadisticas = juego.getGestionUsuarios().getEstadisticas();
        Usuario usuario = juego.getGestionUsuarios().getUsuarioActual();

        contenido.clearChildren();
        agregarDato(juego.texto("estad.partidasJugadas"), String.valueOf(estadisticas.getPartidasJugadas()), skin);
        agregarDato(juego.texto("estad.nivelesCompletados"), String.valueOf(estadisticas.getNivelesCompletados()), skin);
        agregarDato(juego.texto("estad.tiempoPromedio"), reloj(estadisticas.getTiempoPromedio()), skin);
        agregarDato(juego.texto("estad.tiempoTotal"), tiempoLargo(estadisticas.getTiempoTotalJugado()), skin);
        agregarDato(juego.texto("estad.puntajeGeneral"), String.valueOf(usuario.getPuntajeGeneral()), skin);

        Label titulo = new Label(juego.texto("estad.historial"), skin);
        titulo.setColor(GRIS);
        contenido.add(titulo).colspan(2).left().padTop(20).padBottom(5).row();

      
        Table lista = new Table();
        lista.top();
        ArrayList<RegistroPartida> historial = estadisticas.getHistorial();
        if (historial.isEmpty()) {
            lista.add(new Label(juego.texto("estad.sinHistorial"), skin)).pad(10);
        }
        for (RegistroPartida registro : historial) {
            agregarRegistro(lista, registro, skin);
        }
        ScrollPane desplazable = new ScrollPane(lista, skin);
        desplazable.setFadeScrollBars(false);
        desplazable.setScrollingDisabled(true, false);   // solo hacia arriba y abajo
        contenido.add(desplazable).colspan(2).width(400).height(260).row();
    }

    private void agregarDato(String titulo, String valor, Skin skin) {
        Label etiqueta = new Label(titulo, skin);
        etiqueta.setColor(GRIS);
        contenido.add(etiqueta).left().width(250).padBottom(8);
        contenido.add(new Label(valor, skin)).right().width(150).padBottom(8).row();
    }

    private void agregarRegistro(Table lista, RegistroPartida registro, Skin skin) {
        String cuando = formatoFecha.format(new Date(registro.getFecha()))
                + "  " + juego.texto("estad.partidaNivel", registro.getNumeroPartida(), registro.getNivel());
        Label textoResultado = new Label(textoResultado(registro), skin);
        if (registro.getResultado() == ResultadoNivel.GANADO) {
            textoResultado.setColor(VERDE);
        } else {
            textoResultado.setColor(ROJO);
        }
        lista.add(new Label(cuando, skin)).left().width(160).pad(4);
        lista.add(textoResultado).left().width(140).pad(4);
        lista.add(new Label(reloj(registro.getSegundos()), skin)).right().width(60).pad(4).row();
    }

    private String textoResultado(RegistroPartida registro) {
        switch (registro.getResultado()) {
            case GANADO:
                return juego.texto("estad.ganado", registro.getPuntaje());
            case TIEMPO:
                return juego.texto("estad.tiempo");
            case FALLOS:
                return juego.texto("estad.fallos");
            default:
                return juego.texto("estad.abandonado");
        }
    }

    //  Pestaña 2 

    private void mostrarRanking() {
        marcarPestana(pestanaRanking, pestanaMias);
        Skin skin = juego.getSkin();
        ListaEnlazada<Usuario> ranking = juego.getGestionUsuarios().obtenerRanking();
        String yo = juego.getGestionUsuarios().getUsuarioActual().getNombreUsuario();

        contenido.clearChildren();
        int miPosicion = 0;
        for (int i = 0; i < ranking.getTamano(); i++) {
            Usuario jugador = ranking.obtener(i);
            boolean esYo = jugador.getNombreUsuario().equals(yo);
            if (esYo) {
                miPosicion = i + 1;
            }
            if (i < TOP) {
                agregarFilaRanking(i + 1, jugador, esYo, skin);
            }
        }
        
        if (miPosicion > TOP) {
            Label texto = new Label(juego.texto("estad.tuPosicion", miPosicion, ranking.getTamano()), skin);
            texto.setColor(GRIS);
            contenido.add(texto).padTop(15).row();
        }
    }

    private void agregarFilaRanking(int posicion, Usuario jugador, boolean esYo, Skin skin) {
        Table fila = new Table();
        if (esYo) {
            fila.setBackground(skin.newDrawable("white", FILA_PROPIA));
        }
        String nombre = jugador.getNombreCompleto();
        if (esYo) {
            nombre = nombre + " (" + juego.texto("estad.tu") + ")";
        }
        fila.add(new Label(String.valueOf(posicion), skin)).width(30).padLeft(8);
        fila.add(new Image(juego.getAvatar(jugador.getAvatar()))).size(28).padRight(10);
        fila.add(new Label(nombre, skin)).left().expandX();
        fila.add(new Label(String.valueOf(jugador.getPuntajeGeneral()), skin)).right().padRight(10);
        contenido.add(fila).width(400).height(36).padBottom(4).row();
    }

  

    private void marcarPestana(TextButton activa, TextButton otra) {
        marcarActivo(activa, true);
        marcarActivo(otra, false);
    }

    
    private String reloj(long segundos) {
        return String.format("%d:%02d", segundos / 60, segundos % 60);
    }

    
    private String tiempoLargo(long segundos) {
        if (segundos >= 3600) {
            return (segundos / 3600) + " h " + ((segundos % 3600) / 60) + " min";
        }
        return (segundos / 60) + " min " + (segundos % 60) + " s";
    }
}
