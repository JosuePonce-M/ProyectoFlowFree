package jp.flowfree.ventanas;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import jp.flowfree.Main;
import jp.flowfree.modelo.Usuario;

// Menú de Configuración
public class PantallaConfiguracion extends Pantalla {

    private Label nombre;
    private Image avatar;
    private Label mensaje;

    public PantallaConfiguracion(Main juego) {
        super(juego);
    }

    @Override
    public void construir() {
        Skin skin = juego.getSkin();
        Usuario usuario = juego.getGestionUsuarios().getUsuarioActual();

        // Arriba a la derecha: nombre y avatar
        Table esquina = new Table();
        esquina.setFillParent(true);
        esquina.top().right().pad(15);
        nombre = new Label(usuario.getNombreCompleto(), skin);
        esquina.add(nombre).padRight(8);
        avatar = crearAvatar(usuario);
        esquina.add(avatar).size(36);
        escenario.addActor(esquina);

        // Centro: título y las 4 secciones
        Table tabla = new Table();
        tabla.setFillParent(true);
        tabla.add(new Label("Configuración", skin)).padBottom(40).row();

        TextButton botonDatos = new TextButton("Datos personales", skin);
        TextButton botonAvatar = new TextButton("Avatar", skin);
        TextButton botonAudio = new TextButton("Audio", skin);
        TextButton botonIdioma = new TextButton("Idioma", skin);
        tabla.add(botonDatos).width(300).height(40).padBottom(15).row();
        tabla.add(botonAvatar).width(300).height(40).padBottom(15).row();
        tabla.add(botonAudio).width(300).height(40).padBottom(15).row();
        tabla.add(botonIdioma).width(300).height(40).row();

        mensaje = new Label("", skin);
        tabla.add(mensaje).padTop(20).row();
        escenario.addActor(tabla);

        // Abajo a la derecha: Volver
        Table abajo = new Table();
        abajo.setFillParent(true);
        abajo.bottom().right().pad(15);
        TextButton botonVolver = new TextButton("Volver", skin);
        abajo.add(botonVolver).width(110).height(40);
        escenario.addActor(abajo);

        botonDatos.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                juego.AbrirPantalla(new PantallaDatosPersonales(juego));
            }
        });

      
        botonAvatar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                juego.AbrirPantalla(new PantallaAvatar(juego));
            }
        });

        ChangeListener proximamente = new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
               
            }
        };
        botonAudio.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                juego.AbrirPantalla(new PantallaAudio(juego));
            }
        });
        botonIdioma.addListener(proximamente);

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
        mensaje.setText("");
        Usuario actual = juego.getGestionUsuarios().getUsuarioActual();
        nombre.setText(actual.getNombreCompleto());
        avatar.setDrawable(new TextureRegionDrawable(juego.getAvatar(actual.getAvatar())));
    }
}
