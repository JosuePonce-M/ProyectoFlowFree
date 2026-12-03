package jp.flowfree.ventanas;

import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import jp.flowfree.Main;
import jp.flowfree.modelo.Partida;


public class PantallaListaPartidas extends Pantalla {

    private boolean modoContinuar;
    private Table lista;
    private Label mensaje;
    private SimpleDateFormat formatoFecha = new SimpleDateFormat("dd/MM/yyyy");

    public PantallaListaPartidas(Main juego, boolean modoContinuar) {
        super(juego);
        this.modoContinuar = modoContinuar;
    }

    @Override
    public void construir() {
        Skin skin = juego.getSkin();
        ponerFondoSuave(); 

        String textoTitulo = juego.texto("partidas.eliminar");
        if (modoContinuar) {
            textoTitulo = juego.texto("partidas.continuar");
        }

        Table tabla = crearPanel();  
        Label titulo = new Label(textoTitulo, skin, "titulo");
        tabla.add(titulo).padBottom(30).row();

        lista = new Table();
        tabla.add(lista).row();

        mensaje = new Label("", skin);
        mensaje.setWrap(true);
        mensaje.setAlignment(Align.center);
        mensaje.setColor(Color.RED);
        tabla.add(mensaje).width(360).padTop(15).row();
        mostrarPanel(tabla);

        // Abajo a la derecha: Volver
        Table abajo = new Table();
        abajo.setFillParent(true);
        abajo.bottom().right().pad(15);
        TextButton botonVolver = new TextButton(juego.texto("comun.volver"), skin);
        abajo.add(botonVolver).width(110).height(40);
        escenario.addActor(abajo);

        botonVolver.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                juego.regresar();
            }
        });
    }

   
    @Override
    public void show() {
        super.show();
        llenarLista();
    }

    private void llenarLista() {
        lista.clear();
        mensaje.setText("");
        for (int numero = 1; numero <= PantallaPartidas.MAX_PARTIDAS; numero++) {
            try {
                Partida partida = juego.getGestionUsuarios().leerPartida(numero);
                if (partida == null) {
                    lista.add(crearEspacioLibre(numero)).width(360).height(100).padBottom(15).row();
                } else {
                    lista.add(crearTarjeta(partida)).width(360).height(100).padBottom(15).row();
                }
            } catch (IOException e) {
                mensaje.setText(juego.texto("partidas.noSeLeyo", numero));
            }
        }
    }

    private Button crearTarjeta(final Partida partida) {
        Skin skin = juego.getSkin();
        Button tarjeta = new Button(skin);
        tarjeta.pad(10, 15, 10, 15);

        String fecha = formatoFecha.format(new Date(partida.getFechaCreacion()));
        long minutos = partida.getTiempoJugado() / 60;

        tarjeta.add(new Label(juego.texto("partidas.partida", partida.getNumero()), skin)).expandX().left();
        Label etiquetaFecha = new Label(fecha, skin);
        etiquetaFecha.setColor(Color.LIGHT_GRAY);
        tarjeta.add(etiquetaFecha).right().row();
        tarjeta.add(new Label(juego.texto("partidas.nivelAlcanzado", partida.getNivelAlcanzado()), skin)).left().padTop(6);
        tarjeta.add(new Label(juego.texto("partidas.puntaje", partida.getPuntajeTotal()), skin)).right().padTop(6).row();
        tarjeta.add(new Label(juego.texto("partidas.tiempoJugado", minutos), skin)).left().padTop(4).colspan(2);

        tarjeta.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                tocarPartida(partida);
            }
        });
        return tarjeta;
    }

   
    private Table crearEspacioLibre(int numero) {
        Table espacio = new Table();
        Label texto = new Label(juego.texto("partidas.libre", numero), juego.getSkin());
        texto.setColor(Color.GRAY);
        espacio.add(texto);
        return espacio;
    }

    private void tocarPartida(final Partida partida) {
        if (modoContinuar) {
            juego.AbrirPantalla(new PantallaMapaNiveles(juego, partida));
            return;
        }
        confirmar(juego.texto("partidas.eliminar"),
                juego.texto("partidas.confirmarEliminar", partida.getNumero()), new Runnable() {
            @Override
            public void run() {
                try {
                    juego.getGestionUsuarios().borrarPartida(partida.getNumero());
                } catch (IOException e) {
                    llenarLista();
                    mensaje.setText(juego.texto("error.eliminarPartida"));
                    return;
                }
                llenarLista();
            }
        });
    }
}
