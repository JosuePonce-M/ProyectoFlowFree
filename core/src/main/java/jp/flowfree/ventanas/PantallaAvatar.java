package jp.flowfree.ventanas;

import com.badlogic.gdx.utils.Align;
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


public class PantallaAvatar extends Pantalla {

    private static final Color VERDE = new Color(0.42f, 0.80f, 0.47f, 1);
    private static final Color ROJO = new Color(1f, 0.42f, 0.42f, 1);

    private Image avatarEsquina;
    private Image vistaPrevia;
    private Table[] marcos = new Table[Main.TOTAL_AVATARES];
    private Drawable bordeBlanco;
    private Label mensaje;
    private int seleccionado;   

    public PantallaAvatar(Main juego) {
        super(juego);
    }

    @Override
    public void construir() {
        Skin skin = juego.getSkin();
        ponerFondoSuave();   // primero, para que quede detrás de todo
        Usuario usuario = juego.getGestionUsuarios().getUsuarioActual();
        bordeBlanco = skin.newDrawable("white", Color.WHITE);
        seleccionado = numeroDe(usuario.getAvatar());

        // Arriba a la derecha: nombre y avatar guardado
        Table esquina = new Table();
        esquina.setFillParent(true);
        esquina.top().right().pad(15);
        esquina.add(new Label(usuario.getNombreCompleto(), skin)).padRight(8);
        avatarEsquina = crearAvatar(usuario);
        esquina.add(avatarEsquina).size(36);
        escenario.addActor(esquina);

        Table tabla = crearPanel();  
        tabla.add(new Label(juego.texto("avatar.titulo"), skin, "titulo")).colspan(3).padBottom(15).row();

      
        vistaPrevia = new Image(juego.getAvatar(seleccionado));
        tabla.add(vistaPrevia).colspan(3).size(130).row();
        Label textoVista = new Label(juego.texto("avatar.vistaPrevia"), skin);
        textoVista.setColor(0.6f, 0.6f, 0.6f, 1);
        tabla.add(textoVista).colspan(3).padTop(5).padBottom(10).row();

       
        for (int i = 0; i < Main.TOTAL_AVATARES; i++) {
            final int numero = i + 1;

            
            Table marco = new Table();
            marco.pad(5);
            marco.add(new Image(juego.getAvatar(numero))).size(76);
            marco.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent evento, float x, float y) {
                    seleccionar(numero);
                }
            });
            marcos[i] = marco;

            if (numero == Main.TOTAL_AVATARES) {
                tabla.add(marco).colspan(3).padTop(4);
            } else {
                tabla.add(marco).pad(8);
            }
            if (numero % 3 == 0) {
                tabla.row();
            }
        }
        tabla.row();

        TextButton botonConfirmar = new TextButton(juego.texto("comun.confirmar"), skin);
        marcarPrincipal(botonConfirmar);
        tabla.add(botonConfirmar).colspan(3).width(300).height(40).padTop(18).row();

        mensaje = new Label("", skin);
        mensaje.setWrap(true);
        mensaje.setAlignment(Align.center);
        tabla.add(mensaje).colspan(3).width(300).padTop(12).row();
        mostrarPanel(tabla);

        Table abajo = new Table();
        abajo.setFillParent(true);
        abajo.bottom().right().pad(15);
        TextButton botonVolver = new TextButton(juego.texto("comun.volver"), skin);
        abajo.add(botonVolver).width(110).height(40);
        escenario.addActor(abajo);

        botonConfirmar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                confirmar();
            }
        });

        botonVolver.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                juego.regresar();
            }
        });

        marcarSeleccionado();
    }

   
    private void seleccionar(int numero) {
        seleccionado = numero;
        vistaPrevia.setDrawable(new TextureRegionDrawable(juego.getAvatar(numero)));
        marcarSeleccionado();
        mensaje.setText("");
    }

    // Guarda el seleccionado en el perfil
    private void confirmar() {
        Usuario usuario = juego.getGestionUsuarios().getUsuarioActual();
        usuario.setAvatar("avatar" + seleccionado);
        try {
            juego.getGestionUsuarios().guardarPerfil();
        } catch (IOException e) {
            mensaje.setText(juego.texto("error.guardarAvatar"));
            mensaje.setColor(ROJO);
            return;
        }
        avatarEsquina.setDrawable(new TextureRegionDrawable(juego.getAvatar(seleccionado)));
        mensaje.setText(juego.texto("avatar.guardado"));
        mensaje.setColor(VERDE);
    }

    // Pone el borde blanco solo al seleccionado
    private void marcarSeleccionado() {
        for (int i = 0; i < Main.TOTAL_AVATARES; i++) {
            if (i + 1 == seleccionado) {
                marcos[i].setBackground(bordeBlanco);
            } else {
                marcos[i].setBackground((Drawable) null);
            }
        }
    }

    
    private int numeroDe(String avatar) {
        for (int i = 1; i <= Main.TOTAL_AVATARES; i++) {
            if (avatar.equals("avatar" + i)) {
                return i;
            }
        }
        return 1;
    }
}
