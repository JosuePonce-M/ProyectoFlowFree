package jp.flowfree.ventanas;

import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.CheckBox;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import java.io.IOException;
import jp.flowfree.Main;
import jp.flowfree.audio.GestorAudio;
import jp.flowfree.enums.TipoSonido;
import jp.flowfree.modelo.Preferencias;
import jp.flowfree.modelo.Usuario;


public class PantallaAudio extends Pantalla {

    private static final Color AZUL = new Color(0.22f, 0.54f, 0.87f, 1);
    private static final Color GRIS = new Color(0.6f, 0.6f, 0.6f, 1);
    private static final Color ROJO = new Color(1f, 0.42f, 0.42f, 1);

    private TextButton[] botonesPista = new TextButton[GestorAudio.TOTAL_PISTAS];
    private TextButton[] botonesEscuchar = new TextButton[GestorAudio.TOTAL_PISTAS];
    private Label textoVolumenMusica;
    private Label textoVolumenEfectos;
    private Label mensaje;
    private boolean desdeJuego;

    public PantallaAudio(Main juego) {
        this(juego, false);
    }

    
    public PantallaAudio(Main juego, boolean desdeJuego) {
        super(juego);
        this.desdeJuego = desdeJuego;
    }

    @Override
    public void construir() {
        Skin skin = juego.getSkin();
        ponerFondoSuave();   // primero, para que quede detrás de todo
        Usuario usuario = juego.getGestionUsuarios().getUsuarioActual();
        Preferencias preferencias = juego.getGestionUsuarios().getPreferencias();
        final GestorAudio audio = juego.getAudio();

        Table esquina = new Table();
        esquina.setFillParent(true);
        esquina.top().right().pad(15);
        esquina.add(new Label(usuario.getNombreCompleto(), skin)).padRight(8);
        esquina.add(crearAvatar(usuario)).size(36);
        escenario.addActor(esquina);

        Table tabla = crearPanel();  
        tabla.add(new Label(juego.texto("config.audio"), skin, "titulo")).colspan(2).padBottom(15).row();

        // La lista de canciones solo tiene sentido fuera del juego
        if (desdeJuego == false) {
            agregarListaPistas(tabla, skin, audio);
        }

        // Música y silencio
        final CheckBox casillaMusica = new CheckBox(" " + juego.texto("audio.musicaActivada"), skin);
        casillaMusica.setChecked(preferencias.isMusicaActiva());
        final CheckBox casillaSilencio = new CheckBox(" " + juego.texto("audio.silenciar"), skin);
        casillaSilencio.setChecked(preferencias.isSilencio());
        tabla.add(casillaMusica).colspan(2).left().padTop(12).row();
        tabla.add(casillaSilencio).colspan(2).left().padTop(6).row();

        // Volúmenes por separado
        textoVolumenMusica = new Label("", skin);
        textoVolumenMusica.setColor(GRIS);
        final Slider barraMusica = new Slider(0, 1, 0.05f, false, skin);
        barraMusica.setValue(preferencias.getVolumenMusica());
        tabla.add(textoVolumenMusica).colspan(2).left().padTop(15).row();
        tabla.add(barraMusica).colspan(2).width(350).row();

        textoVolumenEfectos = new Label("", skin);
        textoVolumenEfectos.setColor(GRIS);
        final Slider barraEfectos = new Slider(0, 1, 0.05f, false, skin);
        barraEfectos.setValue(preferencias.getVolumenEfectos());
        tabla.add(textoVolumenEfectos).colspan(2).left().padTop(10).row();
        tabla.add(barraEfectos).colspan(2).width(350).row();

        mensaje = new Label("", skin);
        mensaje.setWrap(true);
        mensaje.setAlignment(Align.center);
        mensaje.setColor(ROJO);
        tabla.add(mensaje).colspan(2).width(350).padTop(12).row();
        mostrarPanel(tabla);

        Table abajo = new Table();
        abajo.setFillParent(true);
        abajo.bottom().right().pad(15);
        TextButton botonVolver = new TextButton(juego.texto("comun.volver"), skin);
        abajo.add(botonVolver).width(110).height(40);
        escenario.addActor(abajo);

        casillaMusica.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                audio.setMusicaActiva(casillaMusica.isChecked());
                guardar();
            }
        });

        casillaSilencio.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                audio.setSilencio(casillaSilencio.isChecked());
                guardar();
            }
        });

      
        barraMusica.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                audio.setVolumenMusica(barraMusica.getValue());
                actualizarTextosVolumen(barraMusica.getValue(), barraEfectos.getValue());
                if (barraMusica.isDragging() == false) {
                    guardar();
                }
            }
        });

        barraEfectos.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                audio.setVolumenEfectos(barraEfectos.getValue());
                actualizarTextosVolumen(barraMusica.getValue(), barraEfectos.getValue());
                if (barraEfectos.isDragging() == false) {
                    audio.sonar(TipoSonido.CLIC);   
                    guardar();
                }
            }
        });

        botonVolver.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent evento, Actor actor) {
                juego.regresar();
            }
        });

        actualizarPistas();
        actualizarTextosVolumen(barraMusica.getValue(), barraEfectos.getValue());
    }

    private boolean revisarArchivo(int numero) {
        if (juego.getAudio().existePista(numero)) {
            mensaje.setText("");
            return true;
        }
        mensaje.setText(juego.texto("audio.faltaArchivo"));
        return false;
    }

    
    private void agregarListaPistas(Table tabla, Skin skin, final GestorAudio audio) {
        Label textoPistas = new Label(juego.texto("audio.musicaMenuMapa"), skin);
        textoPistas.setColor(GRIS);
        tabla.add(textoPistas).colspan(2).left().padBottom(5).row();

      
        for (int i = 0; i < GestorAudio.TOTAL_PISTAS; i++) {
            final int numero = i + 1;
            String nombre = GestorAudio.NOMBRES_PISTAS[i];
            if (audio.existePista(numero) == false) {
                nombre = nombre + " (" + juego.texto("audio.sinArchivo") + ")";
            }
            TextButton botonPista = new TextButton(nombre, skin);
            TextButton botonEscuchar = new TextButton(juego.texto("audio.escuchar"), skin);
            tabla.add(botonPista).width(250).height(34).padBottom(5).padRight(5);
            tabla.add(botonEscuchar).width(95).height(34).padBottom(5).row();
            botonesPista[i] = botonPista;
            botonesEscuchar[i] = botonEscuchar;

            botonPista.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent evento, Actor actor) {
                    if (revisarArchivo(numero) == false) {
                        return;
                    }
                    audio.elegirPista(numero);
                    guardar();
                    actualizarPistas();
                }
            });

            botonEscuchar.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent evento, Actor actor) {
                    if (revisarArchivo(numero) == false) {
                        return;
                    }
                    if (audio.getVistaPrevia() == numero) {
                        audio.detenerVistaPrevia();
                    } else {
                        audio.escucharVistaPrevia(numero);
                    }
                    actualizarPistas();
                }
            });
        }
    }

    private void actualizarPistas() {
        if (desdeJuego) {
            return;   
        }
        int elegida = juego.getGestionUsuarios().getPreferencias().getPistaMenu();
        int vista = juego.getAudio().getVistaPrevia();
        for (int i = 0; i < GestorAudio.TOTAL_PISTAS; i++) {
            if (i + 1 == elegida) {
                marcarActivo(botonesPista[i], true);
            } else {
                marcarActivo(botonesPista[i], false);
            }
            if (i + 1 == vista) {
                botonesEscuchar[i].setText(juego.texto("audio.detener"));
            } else {
                botonesEscuchar[i].setText(juego.texto("audio.escuchar"));
            }
        }
    }

    private void actualizarTextosVolumen(float musica, float efectos) {
        textoVolumenMusica.setText(juego.texto("audio.volumenMusica", Math.round(musica * 100)));
        textoVolumenEfectos.setText(juego.texto("audio.volumenEfectos", Math.round(efectos * 100)));
    }

    private void guardar() {
        try {
            juego.getGestionUsuarios().guardarPreferencias();
        } catch (IOException e) {
            mensaje.setText(juego.texto("error.guardarConfiguracion"));
        }
    }

    
    @Override
    public void hide() {
        super.hide();
        juego.getAudio().detenerVistaPrevia();
        guardar();
    }
}
