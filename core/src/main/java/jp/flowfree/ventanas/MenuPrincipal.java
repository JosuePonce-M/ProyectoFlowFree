package jp.flowfree.ventanas;

import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import java.io.IOException;
import jp.flowfree.Main;
import jp.flowfree.modelo.Usuario;

public class MenuPrincipal extends Pantalla {

    private Label mensaje;
    private Label nombre;
    private Image avatar;

    public MenuPrincipal(Main juego) {
        super(juego);
    }

    @Override
    public void construir() {
        Skin skin = juego.getSkin();
        Usuario usuario = juego.getGestionUsuarios().getUsuarioActual();

       
        ponerFondo();  

        Table esquina = new Table();
        esquina.setFillParent(true);
        esquina.top().right().pad(15);

        nombre = new Label(usuario.getNombreCompleto(), skin);
        esquina.add(nombre).padRight(8);
        avatar = crearAvatar(usuario);
        esquina.add(avatar).size(36);
        escenario.addActor(esquina);

        //  Botones 
        Table tabla = new Table();
        tabla.setFillParent(true);

        tabla.add(crearLogo()).width(340).height(107).padBottom(40).row();

        TextButton botonJugar = new TextButton(juego.texto("menu.jugar"), skin);
        marcarPrincipal(botonJugar);
        TextButton botonConfiguracion = new TextButton(juego.texto("menu.configuracion"), skin);
        TextButton botonEstadisticas = new TextButton(juego.texto("menu.estadisticas"), skin);
        TextButton botonCerrarSesion = new TextButton(juego.texto("menu.cerrarSesion"), skin);
        TextButton botonSalir = new TextButton(juego.texto("comun.salir"), skin);

        tabla.add(botonJugar).width(300).height(40).padBottom(15).row();
        tabla.add(botonConfiguracion).width(300).height(40).padBottom(15).row();
        tabla.add(botonEstadisticas).width(300).height(40).padBottom(15).row();
        tabla.add(botonCerrarSesion).width(300).height(40).padBottom(35).row();
        tabla.add(botonSalir).width(150).height(35).row();

        mensaje = new Label("", skin);
        mensaje.setWrap(true);
        mensaje.setAlignment(Align.center);
        tabla.add(mensaje).width(300).padTop(20).row();

        escenario.addActor(tabla);

       
        if (juego.getGestionUsuarios().tomarArchivosRecuperados()) {
            avisar(juego.texto("aviso.recuperados"), juego.texto("aviso.recuperadosTexto"), new Runnable() {
                @Override
                public void run() {
                }
            });
        }

     
       
        botonJugar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                juego.AbrirPantalla(new PantallaPartidas(juego));
            }
        });
        botonConfiguracion.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                juego.AbrirPantalla(new PantallaConfiguracion(juego));
            }
        });
        botonEstadisticas.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                juego.AbrirPantalla(new PantallaEstadisticas(juego));
            }
        });

        botonCerrarSesion.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                confirmar(juego.texto("menu.cerrarSesion"), juego.texto("menu.confirmarCerrarSesion"), new Runnable() {
                    @Override
                    public void run() {
                        cerrarSesion();
                    }
                });
            }
        });

        botonSalir.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                confirmar(juego.texto("comun.salir"), juego.texto("comun.confirmarSalir"), new Runnable() {
                    @Override
                    public void run() {
                        Gdx.app.exit();
                    }
                });
            }
        });
    }


    
    @Override
    public void show() {
        super.show();
        Usuario actual = juego.getGestionUsuarios().getUsuarioActual();
        nombre.setText(actual.getNombreCompleto());
        avatar.setDrawable(new TextureRegionDrawable(juego.getAvatar(actual.getAvatar())));
    }

  
    private void cerrarSesion() {
        juego.getAudio().detenerTodo();
        juego.cambiarIdioma("es");  
        try {
            juego.getGestionUsuarios().cerrarSesion();
        } catch (IOException e) {
            Gdx.app.error("FlowFree", "No se pudo guardar al cerrar sesión", e);
        }
        juego.reiniciarPantallas(new PantallaLogin(juego));
    }

}
