package jp.flowfree.ventanas;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import java.io.IOException;
import jp.flowfree.Main;
import jp.flowfree.modelo.Usuario;


public class PantallaIdioma extends Pantalla {

    private static final Color AZUL = new Color(0.22f, 0.54f, 0.87f, 1);

    public PantallaIdioma(Main juego) {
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
        tabla.add(new Label(juego.texto("idioma.titulo"), skin, "titulo")).padBottom(40).row();

        TextButton botonEspanol = new TextButton("Español", skin);
        TextButton botonIngles = new TextButton("English", skin);
        tabla.add(botonEspanol).width(300).height(40).padBottom(15).row();
        tabla.add(botonIngles).width(300).height(40).row();
        mostrarPanel(tabla);

      
        if (juego.getIdioma().equals("en")) {
            marcarActivo(botonIngles, true);
        } else {
            marcarActivo(botonEspanol, true);
        }

        Table abajo = new Table();
        abajo.setFillParent(true);
        abajo.bottom().right().pad(15);
        TextButton botonVolver = new TextButton(juego.texto("comun.volver"), skin);
        abajo.add(botonVolver).width(110).height(40);
        escenario.addActor(abajo);

        botonEspanol.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                elegir("es");
            }
        });

        botonIngles.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                elegir("en");
            }
        });

        botonVolver.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                juego.regresar();
            }
        });
    }

    private void elegir(String codigo) {
        if (codigo.equals(juego.getIdioma())) {
            return;   // ya está en ese idioma
        }
      
        juego.getGestionUsuarios().getPreferencias().setIdioma(codigo);
        try {
            juego.getGestionUsuarios().guardarPreferencias();
        } catch (IOException e) {
           
        }
       
        juego.cambiarIdioma(codigo);

        
        juego.reiniciarPantallas(new MenuPrincipal(juego));
        juego.AbrirPantalla(new PantallaConfiguracion(juego));
        juego.AbrirPantalla(new PantallaIdioma(juego));
    }
}
