package jp.flowfree.ventanas;

import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Dialog;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import jp.flowfree.Main;
import jp.flowfree.datos.GestionUsuarios;
import jp.flowfree.excepciones.FlowFreeException;
import jp.flowfree.modelo.Usuario;


public class PantallaDatosPersonales extends Pantalla {

    private static final Color VERDE = new Color(0.42f, 0.80f, 0.47f, 1);
    private static final Color ROJO = new Color(1f, 0.42f, 0.42f, 1);
    private static final Color GRIS = new Color(0.6f, 0.6f, 0.6f, 1);

    private SimpleDateFormat formatoFecha = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    private Label nombre;
    private TextField campoNombre;
    private Label mensaje;

    public PantallaDatosPersonales(Main juego) {
        super(juego);
    }

    @Override
    public void construir() {
        Skin skin = juego.getSkin();
        ponerFondoSuave();   
        GestionUsuarios gestion = juego.getGestionUsuarios();
        Usuario usuario = gestion.getUsuarioActual();

        // Arriba a la derecha: nombre y avatar
        Table esquina = new Table();
        esquina.setFillParent(true);
        esquina.top().right().pad(15);
        nombre = new Label(usuario.getNombreCompleto(), skin);
        esquina.add(nombre).padRight(8);
        esquina.add(crearAvatar(usuario)).size(36);
        escenario.addActor(esquina);

        Table tabla = crearPanel();   
        tabla.add(new Label(juego.texto("config.datos"), skin, "titulo")).colspan(2).padBottom(30).row();

        // Solo lectura
        agregarFila(tabla, juego.texto("comun.usuario"), usuario.getNombreUsuario(), skin);
        agregarFila(tabla, juego.texto("datos.registro"), formatoFecha.format(new Date(usuario.getFechaRegistro())), skin);
        agregarFila(tabla, juego.texto("datos.ultimaSesion"), textoSesionAnterior(gestion.getSesionAnterior()), skin);

        // Editable
        tabla.add(new Label(juego.texto("comun.nombreCompleto"), skin)).colspan(2).left().padTop(25).row();
        campoNombre = new TextField(usuario.getNombreCompleto(), skin);
        tabla.add(campoNombre).colspan(2).width(300).height(30).padBottom(10).row();

        TextButton botonGuardarNombre = new TextButton(juego.texto("datos.guardarNombre"), skin);
        TextButton botonContrasena = new TextButton(juego.texto("datos.cambiarContrasena"), skin);
        tabla.add(botonGuardarNombre).colspan(2).width(300).height(40).padBottom(25).row();
        tabla.add(botonContrasena).colspan(2).width(300).height(40).row();

        mensaje = new Label("", skin);
        mensaje.setWrap(true);
        mensaje.setAlignment(Align.center);
        tabla.add(mensaje).colspan(2).width(300).padTop(15).row();
        mostrarPanel(tabla);

        // Abajo: 
        Table abajo = new Table();
        abajo.setFillParent(true);
        abajo.bottom().pad(15);
        TextButton botonEliminar = new TextButton(juego.texto("datos.eliminarCuenta"), skin);
        botonEliminar.getLabel().setColor(ROJO);
        TextButton botonVolver = new TextButton(juego.texto("comun.volver"), skin);
        abajo.add(botonEliminar).width(150).height(40).expandX().left();
        abajo.add(botonVolver).width(110).height(40).expandX().right();
        escenario.addActor(abajo);

        botonGuardarNombre.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                guardarNombre();
            }
        });

        botonContrasena.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                juego.AbrirPantalla(new PantallaCambiarContrasena(juego));
            }
        });

        // Primera confirmación
        botonEliminar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                confirmar(juego.texto("datos.eliminarCuenta"),
                        juego.texto("datos.confirmarEliminar"),
                        new Runnable() {
                    @Override
                    public void run() {
                        pedirContrasenaParaEliminar();
                    }
                });
            }
        });

        botonVolver.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                juego.regresar();
            }
        });
    }

    private void agregarFila(Table tabla, String titulo, String valor, Skin skin) {
        Label etiqueta = new Label(titulo, skin);
        etiqueta.setColor(GRIS);
        tabla.add(etiqueta).left().width(140).padBottom(8);
        tabla.add(new Label(valor, skin)).left().width(160).padBottom(8).row();
    }

    private String textoSesionAnterior(long fecha) {
        if (fecha == 0) {
            return juego.texto("datos.primeraSesion");
        }
        return formatoFecha.format(new Date(fecha));
    }

    private void guardarNombre() {
        try {
            juego.getGestionUsuarios().cambiarNombre(campoNombre.getText());
        } catch (FlowFreeException e) {
            mostrarMensaje(juego.texto(e.getMessage()), ROJO);
            return;
        } catch (IOException e) {
            mostrarMensaje(juego.texto("error.guardarNombre"), ROJO);
            return;
        }
        nombre.setText(juego.getGestionUsuarios().getUsuarioActual().getNombreCompleto());
        mostrarMensaje(juego.texto("datos.nombreGuardado"), VERDE);
    }

    // Segunda confirmación: escribir la contraseña
    private void pedirContrasenaParaEliminar() {
        Skin skin = juego.getSkin();
        final TextField campo = new TextField("", skin);
        campo.setPasswordMode(true);
        campo.setPasswordCharacter('*');

        Dialog dialogo = new Dialog(juego.texto("datos.confirmarEliminacion"), skin) {
            @Override
            protected void result(Object respuesta) {
                if (Boolean.TRUE.equals(respuesta)) {
                    eliminarCuenta(campo.getText());
                }
            }
        };
        dialogo.pad(20);
        dialogo.padTop(55);
        dialogo.getTitleLabel().setAlignment(Align.center);
        dialogo.getContentTable().add(new Label(juego.texto("datos.escribeContrasena"), skin)).row();
        dialogo.getContentTable().add(campo).width(250).height(30).padTop(10);
        dialogo.getButtonTable().defaults().width(120).height(36).padLeft(10).padRight(10).padTop(15);
        dialogo.button(juego.texto("comun.eliminar"), true);
        dialogo.button(juego.texto("comun.cancelar"), false);
        dialogo.show(escenario);
        escenario.setKeyboardFocus(campo);
    }

    private void eliminarCuenta(String contrasena) {
        try {
            juego.getGestionUsuarios().eliminarCuenta(contrasena);
        } catch (FlowFreeException e) {
            mostrarMensaje(juego.texto(e.getMessage()) + " " + juego.texto("datos.noEliminada"), ROJO);
            return;
        }
        juego.getAudio().detenerTodo();
        juego.cambiarIdioma("es");   
        juego.reiniciarPantallas(new PantallaLogin(juego));
    }

    private void mostrarMensaje(String texto, Color color) {
        mensaje.setText(texto);
        mensaje.setColor(color);
    }

   
    @Override
    public void show() {
        super.show();
        mensaje.setText("");
    }
}
