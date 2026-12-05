
package jp.flowfree.ventanas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Dialog;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import jp.flowfree.Main;
import jp.flowfree.enums.TipoSonido;
import jp.flowfree.modelo.Usuario;


public abstract class Pantalla implements Screen {

    protected static final Color COLOR_PANEL = new Color(0.09f, 0.09f, 0.14f, 0.88f);

    protected Main juego;       
    protected Stage escenario;  
    private boolean construida = false;

    public Pantalla(Main juego) {
        this.juego = juego;
        this.escenario = new Stage(new FitViewport(450, 800));

        // Sonido de clic en cualquier botón de cualquier pantalla
        escenario.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent evento, float x, float y) {
                if (esBoton(evento.getTarget())) {
                    juego.getAudio().sonar(TipoSonido.CLIC);
                }
            }
        });
    }

    // Recursiva
    private boolean esBoton(Actor actor) {
        if (actor == null) {
            return false;
        }
        if (actor instanceof Button) {
            return true;
        }
        return esBoton(actor.getParent());
    }

  
    public abstract void construir();

    
   
    public void show() {
        if (construida == false) {
            construir();
            construida = true;
        }
        Gdx.input.setInputProcessor(escenario);
    }

    
    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.1f, 0.1f, 0.15f, 1);
        escenario.act(delta);
        escenario.draw();
    }

    @Override
    public void resize(int ancho, int alto) {
        if (ancho <= 0 || alto <= 0) {
            return; 
        }
        escenario.getViewport().update(ancho, alto, true);
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

  
    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    
    @Override
    public void dispose() {
        escenario.dispose();
    }

    
    protected void ponerFondo() {
        Image imagen = new Image(juego.getFondo());
        imagen.setFillParent(true);
        imagen.setScaling(Scaling.fill);   
        escenario.addActor(imagen);

        Image capaOscura = new Image(juego.getSkin().newDrawable("white", 0, 0, 0, 0.35f));
        capaOscura.setFillParent(true);
        escenario.addActor(capaOscura);
    }

  
    protected Image crearLogo() {
        Image logo = new Image(juego.getLogo());
        logo.setScaling(Scaling.fit);
        return logo;
    }

    
    protected void marcarPrincipal(TextButton boton) {
        boton.setStyle(juego.getSkin().get("principal", TextButton.TextButtonStyle.class));
    }

   
    protected void marcarActivo(TextButton boton, boolean activo) {
        if (activo) {
            marcarPrincipal(boton);
        } else {
            boton.setStyle(juego.getSkin().get(TextButton.TextButtonStyle.class));
        }
    }

   
    protected void ponerFondoSuave() {
        Image imagen = new Image(juego.getFondoSuave());
        imagen.setFillParent(true);
        imagen.setScaling(Scaling.fill);
        escenario.addActor(imagen);
    }

   
    protected Table crearPanel() {
        Table panel = new Table();
        panel.setBackground(juego.getSkin().newDrawable("redondeado", COLOR_PANEL));
        panel.pad(20);
        return panel;
    }

   
    protected void mostrarPanel(Table panel) {
        Table centro = new Table();
        centro.setFillParent(true);
        centro.add(panel);
        escenario.addActor(centro);
    }

    
    protected void mostrarPanel(Table panel, float ancho, float alto) {
        Table centro = new Table();
        centro.setFillParent(true);
        centro.add(panel).width(ancho).height(alto);
        escenario.addActor(centro);
    }

    protected Image crearAvatar(Usuario usuario) {
        return new Image(juego.getAvatar(usuario.getAvatar()));
    }

   
    protected void confirmar(String titulo, String pregunta, final Runnable alAceptar) {
        Dialog dialogo = new Dialog(titulo, juego.getSkin()) {
            @Override
            protected void result(Object respuesta) {
                if (Boolean.TRUE.equals(respuesta)) {
                    alAceptar.run();
                }
            }
        };
        dialogo.pad(20);
        dialogo.padTop(55);  
        dialogo.getTitleLabel().setAlignment(Align.center);

        Label texto = new Label(pregunta, juego.getSkin());
        texto.setAlignment(Align.center);
        texto.setWrap(true);   
        dialogo.getContentTable().add(texto).width(320);

        dialogo.getButtonTable().defaults().width(120).height(36).padLeft(10).padRight(10).padTop(15);
        TextButton botonSi = new TextButton(juego.texto("comun.si"), juego.getSkin(), "principal");
        dialogo.button(botonSi, true);
        dialogo.button(juego.texto("comun.cancelar"), false);
        dialogo.show(escenario);
    }

    protected void avisar(String titulo, String mensaje, final Runnable alAceptar) {
        Dialog dialogo = new Dialog(titulo, juego.getSkin()) {
            @Override
            protected void result(Object respuesta) {
                alAceptar.run();
            }
        };
        dialogo.pad(20);
        dialogo.padTop(55);
        dialogo.getTitleLabel().setAlignment(Align.center);

        Label texto = new Label(mensaje, juego.getSkin());
        texto.setAlignment(Align.center);
        texto.setWrap(true);  
        dialogo.getContentTable().add(texto).width(320);

        dialogo.getButtonTable().defaults().width(120).height(36).padTop(15);
        TextButton botonAceptar = new TextButton(juego.texto("comun.aceptar"), juego.getSkin(), "principal");
        dialogo.button(botonAceptar, true);
        dialogo.show(escenario);
    }
}
