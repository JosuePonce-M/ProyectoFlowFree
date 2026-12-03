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
import jp.flowfree.excepciones.FlowFreeException;
import jp.flowfree.Main;
import jp.flowfree.util.ValidarContrasena;

public class PantallaRegistro extends Pantalla {

    private static final Color VERDE = new Color(0.42f, 0.80f, 0.47f, 1);
    private static final Color GRIS = new Color(0.6f, 0.6f, 0.6f, 1);
    private static final Color ROJO = new Color(1f, 0.42f, 0.42f, 1);

    private TextField campoUsuario;
    private TextField campoNombre;
    private TextField campoContrasena;
    private TextField campoConfirmar;
    private TextButton botonVer;

    // Etiquetas de los 5 requisitos
    private Label reqLongitud;
    private Label reqMayuscula;
    private Label reqMinuscula;
    private Label reqNumero;
    private Label reqSimbolo;

    private Label coincidencia; // dice si las contraseñas coinciden
    private Label mensaje;      // mensajes de error

    private PantallaLogin pantallaLogin; // para avisarle cuando se cree la cuenta

    public PantallaRegistro(Main juego, PantallaLogin pantallaLogin) {
        super(juego);
        this.pantallaLogin = pantallaLogin;
    }

    @Override
    public void construir() {
        Skin skin = juego.getSkin();

     
        ponerFondo();  
        Table tabla = new Table();
        tabla.setFillParent(true);

        // Título
        tabla.add(new Label(juego.texto("login.crearCuenta"), skin, "titulo")).colspan(2).padBottom(20).row();

        // Usuario
        tabla.add(new Label(juego.texto("registro.usuario"), skin)).colspan(2).width(300).left().row();
        campoUsuario = new TextField("", skin);
        campoUsuario.setMaxLength(20);
        tabla.add(campoUsuario).colspan(2).width(300).height(30).padBottom(10).row();

        // Nombre completo
        tabla.add(new Label(juego.texto("comun.nombreCompleto"), skin)).colspan(2).width(300).left().row();
        campoNombre = new TextField("", skin);
        campoNombre.setMaxLength(40);
        tabla.add(campoNombre).colspan(2).width(300).height(30).padBottom(10).row();

        // Contraseña + botón Ver
        tabla.add(new Label(juego.texto("comun.contrasena"), skin)).colspan(2).width(300).left().row();
        campoContrasena = new TextField("", skin);
        campoContrasena.setPasswordMode(true);
        campoContrasena.setPasswordCharacter('*');
        botonVer = new TextButton(juego.texto("comun.ver"), skin);
        Table filaContrasena = new Table();
        filaContrasena.add(campoContrasena).width(220).height(30);
        filaContrasena.add(botonVer).width(80).height(30);
        tabla.add(filaContrasena).colspan(2).width(300).row();

        // Requisitos
        reqLongitud = new Label("", skin);
        reqMayuscula = new Label("", skin);
        reqMinuscula = new Label("", skin);
        reqNumero = new Label("", skin);
        reqSimbolo = new Label("", skin);
        tabla.add(reqLongitud).colspan(2).width(300).left().padTop(5).row();
        tabla.add(reqMayuscula).colspan(2).width(300).left().row();
        tabla.add(reqMinuscula).colspan(2).width(300).left().row();
        tabla.add(reqNumero).colspan(2).width(300).left().row();
        tabla.add(reqSimbolo).colspan(2).width(300).left().padBottom(10).row();

        // Confirmar contraseña
        tabla.add(new Label(juego.texto("registro.confirmar"), skin)).colspan(2).width(300).left().row();
        campoConfirmar = new TextField("", skin);
        campoConfirmar.setPasswordMode(true);
        campoConfirmar.setPasswordCharacter('*');
        tabla.add(campoConfirmar).colspan(2).width(300).height(30).row();

        coincidencia = new Label("", skin);
        tabla.add(coincidencia).colspan(2).width(300).left().padTop(3).row();

        // Mensajes de error
        mensaje = new Label("", skin);
        mensaje.setWrap(true);
        mensaje.setAlignment(Align.center);
        mensaje.setColor(ROJO);
        tabla.add(mensaje).colspan(2).width(300).padTop(10).padBottom(10).row();

        // Botón para registrarse
        TextButton botonRegistrar = new TextButton(juego.texto("registro.registrarme"), skin);
        marcarPrincipal(botonRegistrar);
        tabla.add(botonRegistrar).colspan(2).width(300).height(40).row();

        escenario.addActor(tabla);

        // Botón Volver 
        Table esquina = new Table();
        esquina.setFillParent(true);
        esquina.bottom().right().pad(15);
        TextButton botonVolver = new TextButton(juego.texto("comun.volver"), skin);
        esquina.add(botonVolver).width(90).height(30);
        escenario.addActor(esquina);

       

        // Cada vez que cambia el texto de las contraseñas, se revisan los requisitos
        ChangeListener alEscribir = new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                actualizarRequisitos();
            }
        };
        campoContrasena.addListener(alEscribir);
        campoConfirmar.addListener(alEscribir);

        botonVer.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                if (campoContrasena.isPasswordMode()) {
                    campoContrasena.setPasswordMode(false);
                    campoConfirmar.setPasswordMode(false);
                    botonVer.setText(juego.texto("comun.ocultar"));
                } else {
                    campoContrasena.setPasswordMode(true);
                    campoConfirmar.setPasswordMode(true);
                    botonVer.setText(juego.texto("comun.ver"));
                }
            }
        });

        botonRegistrar.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
               registrar();
            }
        });

        botonVolver.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                juego.regresar();
            }
        });

        actualizarRequisitos(); 
    }

    /** Revisa la contraseña y marca cada requisito en verde [x] o gris [ ]. */
    private void actualizarRequisitos() {
        String contrasena = campoContrasena.getText();

        marcar(reqLongitud, juego.texto("registro.reqLongitud"), ValidarContrasena.tieneLongitud(contrasena));
        marcar(reqMayuscula, juego.texto("registro.reqMayuscula"), ValidarContrasena.tieneMayuscula(contrasena));
        marcar(reqMinuscula, juego.texto("registro.reqMinuscula"), ValidarContrasena.tieneMinuscula(contrasena));
        marcar(reqNumero, juego.texto("registro.reqNumero"), ValidarContrasena.tieneNumero(contrasena));
        marcar(reqSimbolo, juego.texto("registro.reqSimbolo"), ValidarContrasena.tieneSimbolo(contrasena));

        String confirmacion = campoConfirmar.getText();
        if (confirmacion.isEmpty()) {
            coincidencia.setText("");
        } else if (confirmacion.equals(contrasena)) {
            coincidencia.setText(juego.texto("registro.coinciden"));
            coincidencia.setColor(VERDE);
        } else {
            coincidencia.setText(juego.texto("registro.noCoinciden"));
            coincidencia.setColor(ROJO);
        }
    }

    private void marcar(Label etiqueta, String texto, boolean cumple) {
        if (cumple) {
            etiqueta.setText("[x] " + texto);
            etiqueta.setColor(VERDE);
        } else {
            etiqueta.setText("[ ] " + texto);
            etiqueta.setColor(GRIS);
        }
    }
    private void registrar() {
        try {
            juego.getGestionUsuarios().registrar(
                    campoUsuario.getText(),
                    campoNombre.getText(),
                    campoContrasena.getText(),
                    campoConfirmar.getText());
            // Cuenta creada
            final String usuarioCreado = campoUsuario.getText();
            avisar(juego.texto("registro.creada"), juego.texto("registro.creadaTexto"), new Runnable() {
                @Override
                public void run() {
                    pantallaLogin.cuentaCreada(usuarioCreado);
                    juego.regresar();
                }
            });
        } catch (FlowFreeException e) {
            mensaje.setColor(ROJO);
            mensaje.setText(juego.texto(e.getMessage()));
        } catch (IOException e) {
            mensaje.setColor(ROJO);
            mensaje.setText(juego.texto("error.guardarUsuario"));
        }
    }
}
