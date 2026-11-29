package jp.flowfree.ventanas;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import java.io.IOException;
import jp.flowfree.Main;
import jp.flowfree.modelo.Usuario;

/** Cuadrícula con los 7 avatares. Al tocar uno se guarda en el perfil */
public class PantallaAvatar extends Pantalla {

    private static final Color VERDE = new Color(0.42f, 0.80f, 0.47f, 1);
    private static final Color ROJO = new Color(1f, 0.42f, 0.42f, 1);

    private Image avatarEsquina;
    private Table[] marcos = new Table[Main.TOTAL_AVATARES];
    private Drawable bordeBlanco;
    private Label mensaje;

    public PantallaAvatar(Main juego) {
        super(juego);
    }

    @Override
    public void construir() {
        Skin skin = juego.getSkin();
        Usuario usuario = juego.getGestionUsuarios().getUsuarioActual();
        bordeBlanco = skin.newDrawable("white", Color.WHITE);

        // Arriba a la derecha: nombre y avatar
        Table esquina = new Table();
        esquina.setFillParent(true);
        esquina.top().right().pad(15);
        esquina.add(new Label(usuario.getNombreCompleto(), skin)).padRight(8);
        avatarEsquina = crearAvatar(usuario);
        esquina.add(avatarEsquina).size(36);
        escenario.addActor(esquina);

        Table tabla = new Table();
        tabla.setFillParent(true);
        tabla.add(new Label("Elige tu avatar", skin)).colspan(3).padBottom(30).row();

        // 3 por fila: 3 + 3 + 1 (el último centrado)
        for (int i = 0; i < Main.TOTAL_AVATARES; i++) {
            final int numero = i + 1;

            // El marco es una tabla con relleno: cuando tiene fondo blanco se ve como borde
            Table marco = new Table();
            marco.pad(5);
            marco.add(new Image(juego.getAvatar(numero))).size(100);
            marco.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent evento, float x, float y) {
                    elegir(numero);
                }
            });
            marcos[i] = marco;

            if (numero == Main.TOTAL_AVATARES) {
                tabla.add(marco).colspan(3).padTop(10);
            } else {
                tabla.add(marco).pad(10);
            }
            if (numero % 3 == 0) {
                tabla.row();
            }
        }
        tabla.row();

        mensaje = new Label("", skin);
        tabla.add(mensaje).colspan(3).padTop(25).row();
        escenario.addActor(tabla);

        Table abajo = new Table();
        abajo.setFillParent(true);
        abajo.bottom().right().pad(15);
        TextButton botonVolver = new TextButton("Volver", skin);
        abajo.add(botonVolver).width(110).height(40);
        escenario.addActor(abajo);

        botonVolver.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                juego.regresar();
            }
        });

        marcarElegido();
    }

    private void elegir(int numero) {
        Usuario usuario = juego.getGestionUsuarios().getUsuarioActual();
        usuario.setAvatar("avatar" + numero);
        try {
            juego.getGestionUsuarios().guardarPerfil();
        } catch (IOException e) {
            mensaje.setText("No se pudo guardar el avatar.");
            mensaje.setColor(ROJO);
            return;
        }
        marcarElegido();
        avatarEsquina.setDrawable(new TextureRegionDrawable(juego.getAvatar(numero)));
        mensaje.setText("Avatar guardado.");
        mensaje.setColor(VERDE);
    }

    // Pone el borde blanco solo al avatar que tiene el usuario
    private void marcarElegido() {
        String elegido = juego.getGestionUsuarios().getUsuarioActual().getAvatar();
        for (int i = 0; i < Main.TOTAL_AVATARES; i++) {
            if (elegido.equals("avatar" + (i + 1))) {
                marcos[i].setBackground(bordeBlanco);
            } else {
                marcos[i].setBackground((Drawable) null);
            }
        }
    }
}
