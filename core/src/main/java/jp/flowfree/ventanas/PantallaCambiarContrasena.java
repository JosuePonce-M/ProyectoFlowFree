package jp.flowfree.ventanas;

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

/** Cambia la contraseña: pide la actual y la nueva dos veces */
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
        Usuario usuario = juego.getGestionUsuarios().getUsuarioActual();

        Table esquina = new Table();
        esquina.setFillParent(true);
        esquina.top().right().pad(15);
        esquina.add(new Label(usuario.getNombreCompleto(), skin)).padRight(8);
        esquina.add(crearAvatarTemporal(usuario, skin)).size(36);
        escenario.addActor(esquina);

        Table tabla = new Table();
        tabla.setFillParent(true);
        tabla.add(new Label("Cambiar contraseña", skin)).padBottom(30).row();

        campoActual = agregarCampo(tabla, "Contraseña actual", skin);
        campoNueva = agregarCampo(tabla, "Nueva contraseña", skin);

        // Los mismos requisitos del registro
        Label requisitos = new Label("Mínimo 8 caracteres, una mayúscula,\nuna minúscula, un número y un símbolo.", skin);
        requisitos.setColor(GRIS);
        tabla.add(requisitos).left().padBottom(15).row();

        campoConfirmar = agregarCampo(tabla, "Confirmar nueva contraseña", skin);

        TextButton botonGuardar = new TextButton("Guardar", skin);
        tabla.add(botonGuardar).width(300).height(40).padTop(10).row();

        mensaje = new Label("", skin);
        mensaje.setColor(ROJO);
        tabla.add(mensaje).padTop(15).row();
        escenario.addActor(tabla);

        Table abajo = new Table();
        abajo.setFillParent(true);
        abajo.bottom().right().pad(15);
        TextButton botonVolver = new TextButton("Volver", skin);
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
        tabla.add(new Label(titulo, skin)).left().row();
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
            mensaje.setText(e.getMessage());
            return;
        } catch (IOException e) {
            mensaje.setText("No se pudo guardar la contraseña.");
            return;
        }
        avisar("Contraseña cambiada", "Tu contraseña se cambió correctamente.", new Runnable() {
            @Override
            public void run() {
                juego.regresar();
            }
        });
    }
}
