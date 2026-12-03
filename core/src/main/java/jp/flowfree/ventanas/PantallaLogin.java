
package jp.flowfree.ventanas;

import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import java.io.IOException;
import jp.flowfree.excepciones.FlowFreeException;

import jp.flowfree.Main;

public class PantallaLogin extends Pantalla {

    private TextField campoUsuario;
    private TextField campoContrasena;
    private TextButton botonVer;
    private Label mensaje;

    public PantallaLogin(Main juego) {
        super(juego);
    }

    @Override
    public void construir() {
        Skin skin = juego.getSkin();

       
        ponerFondo();  

        Table tabla = new Table();
        tabla.setFillParent(true);

        // Título
        tabla.add(crearLogo()).colspan(2).width(340).height(107).padBottom(30).row();

        // Usuario
        tabla.add(new Label(juego.texto("comun.usuario"), skin)).colspan(2).width(300).left().row();
        campoUsuario = new TextField("", skin);
        campoUsuario.setMaxLength(20);
        tabla.add(campoUsuario).colspan(2).width(300).height(40).padBottom(15).row();

        // Contraseña + botón Ver
        tabla.add(new Label(juego.texto("comun.contrasena"), skin)).colspan(2).width(300).left().row();
        campoContrasena = new TextField("", skin);
        campoContrasena.setPasswordMode(true);
        campoContrasena.setPasswordCharacter('*');
        botonVer = new TextButton(juego.texto("comun.ver"), skin);
        Table filaContrasena = new Table();
        filaContrasena.add(campoContrasena).width(220).height(40);
        filaContrasena.add(botonVer).width(80).height(40);
        tabla.add(filaContrasena).colspan(2).width(300).row();

        //  mensajes de error
        mensaje = new Label("", skin);
        mensaje.setWrap(true);
        mensaje.setAlignment(Align.center);
        tabla.add(mensaje).colspan(2).width(300).padTop(10).padBottom(10).row();

        // Botones
        TextButton botonIngresar = new TextButton(juego.texto("login.ingresar"), skin);
        marcarPrincipal(botonIngresar);
        TextButton botonCrearCuenta = new TextButton(juego.texto("login.crearCuenta"), skin);
        TextButton botonSalir = new TextButton(juego.texto("comun.salir"), skin);
        tabla.add(botonIngresar).colspan(2).width(300).height(45).padBottom(10).row();
        tabla.add(botonCrearCuenta).colspan(2).width(300).height(45).padBottom(30).row();
        tabla.add(botonSalir).colspan(2).width(150).height(40).row();

        
        botonVer.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                if (campoContrasena.isPasswordMode()) {
                    campoContrasena.setPasswordMode(false);
                    botonVer.setText(juego.texto("comun.ocultar"));
                } else {
                    campoContrasena.setPasswordMode(true);
                    botonVer.setText(juego.texto("comun.ver"));
                }
            }
        });

        botonIngresar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
               ingresar();
            }
        });

        botonCrearCuenta.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
              juego.AbrirPantalla(new PantallaRegistro(juego, PantallaLogin.this));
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

        
        campoUsuario.setTextFieldListener(new TextField.TextFieldListener() {
            @Override
            public void keyTyped(TextField campo, char tecla) {
                if (tecla == '\r' || tecla == '\n') {
                    escenario.setKeyboardFocus(campoContrasena);
                }
            }
        });
        campoContrasena.setTextFieldListener(new TextField.TextFieldListener() {
            @Override
            public void keyTyped(TextField campo, char tecla) {
                if (tecla == '\r' || tecla == '\n') {
                    ingresar();
                }
            }
        });

        escenario.addActor(tabla);
        
    }
    private void ingresar() {
        try {
             juego.getGestionUsuarios().iniciarSesion(campoUsuario.getText(), campoContrasena.getText());
            juego.getAudio().aplicarPreferencias(juego.getGestionUsuarios().getPreferencias());
            juego.cambiarIdioma(juego.getGestionUsuarios().getPreferencias().getIdioma());   
            
            juego.reiniciarPantallas(new MenuPrincipal(juego));
        } catch (FlowFreeException e) {
            mensaje.setColor(1f, 0.42f, 0.42f, 1);
            mensaje.setText(juego.texto(e.getMessage()));
        } catch (IOException e) {
            mensaje.setColor(1f, 0.42f, 0.42f, 1);
            mensaje.setText(juego.texto("error.leerUsuario"));
        }
    }
    

  
    public void cuentaCreada(String nombreUsuario) {
        campoUsuario.setText(nombreUsuario);
        campoContrasena.setText("");
        mensaje.setText("");
        escenario.setKeyboardFocus(campoContrasena);
    }
}
