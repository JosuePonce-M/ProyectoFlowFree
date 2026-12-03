package jp.flowfree.ventanas;

import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import java.io.IOException;
import jp.flowfree.Main;
import jp.flowfree.excepciones.FlowFreeException;
import jp.flowfree.modelo.Usuario;


public class PantallaCambiarContrasena extends Pantalla {

    private static final Color ROJO = new Color(1f, 0.42f, 0.42f, 1);
    private static final Color GRIS = new Color(0.6f, 0.6f, 0.6f, 1);

    private TextField campoActual;
    private TextField campoNueva;
    private TextField campoConfirmar;
    private Label mensaje;

    public PantallaCambiarContrasena(Main juego) {
        super(juego);
    }

    @Override
    public void construir() {
        Skin skin = juego.getSkin();
        ponerFondoSuave();   
        Usuario usuario = juego.getGestionUsuarios().getUsuarioActual();

        Table esquina = new Table();
        esquina.setFillParent(true);
        esquina.top().right().pad(15);
        esquina.add(new Label(usuario.getNombreCompleto(), skin)).padRight(8);
        esquina.add(crearAvatar(usuario)).size(36);
        escenario.addActor(esquina);

        Table tabla = crearPanel();   
        tabla.add(new Label(juego.texto("datos.cambiarContrasena"), skin, "titulo")).padBottom(30).row();

        campoActual = agregarCampo(tabla, juego.texto("contrasena.actual"), skin);
        campoNueva = agregarCampo(tabla, juego.texto("contrasena.nueva"), skin);

     
        Label requisitos = new Label(juego.texto("contrasena.requisitos"), skin);
        requisitos.setColor(GRIS);
        requisitos.setWrap(true);
        tabla.add(requisitos).width(300).left().padBottom(15).row();

        campoConfirmar = agregarCampo(tabla, juego.texto("contrasena.confirmarNueva"), skin);

        TextButton botonGuardar = new TextButton(juego.texto("comun.guardar"), skin);
        marcarPrincipal(botonGuardar);
        tabla.add(botonGuardar).width(300).height(40).padTop(10).row();

        mensaje = new Label("", skin);
        mensaje.setWrap(true);
        mensaje.setAlignment(Align.center);
        mensaje.setColor(ROJO);
        tabla.add(mensaje).width(300).padTop(15).row();
        mostrarPanel(tabla);

        Table abajo = new Table();
        abajo.setFillParent(true);
        abajo.bottom().right().pad(15);
        TextButton botonVolver = new TextButton(juego.texto("comun.volver"), skin);
        abajo.add(botonVolver).width(110).height(40);
        escenario.addActor(abajo);

        botonGuardar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                guardar();
            }
        });

        botonVolver.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                juego.regresar();
            }
        });
    }

    private TextField agregarCampo(Table tabla, String titulo, Skin skin) {
        tabla.add(new Label(titulo, skin)).width(300).left().row();
        TextField campo = new TextField("", skin);
        campo.setPasswordMode(true);
        campo.setPasswordCharacter('*');
        tabla.add(campo).width(300).height(30).padBottom(10).row();
        return campo;
    }

    private void guardar() {
        try {
            juego.getGestionUsuarios().cambiarContrasena(
                    campoActual.getText(), campoNueva.getText(), campoConfirmar.getText());
        } catch (FlowFreeException e) {
            mensaje.setText(juego.texto(e.getMessage()));
            return;
        } catch (IOException e) {
            mensaje.setText(juego.texto("error.guardarContrasena"));
            return;
        }
        avisar(juego.texto("contrasena.cambiada"), juego.texto("contrasena.cambiadaTexto"), new Runnable() {
            @Override
            public void run() {
                juego.regresar();
            }
        });
    }
}
