package jp.flowfree;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.scenes.scene2d.ui.CheckBox;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.Window;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.utils.I18NBundle;
import java.util.Locale;
import java.util.Stack;
import jp.flowfree.ventanas.Pantalla;
import jp.flowfree.ventanas.PantallaLogin;
import java.io.IOException;
import jp.flowfree.datos.GestionUsuarios ;
import jp.flowfree.audio.GestorAudio;

public class Main extends Game {

    private Skin skin; 

    // Idiomas
    private I18NBundle textos;
    private String idioma;

    // Los 7 avatares se cargan una sola vez y los usan todas las pantallas
    public static final int TOTAL_AVATARES = 7;
    private Texture[] avatares = new Texture[TOTAL_AVATARES];

   
    private Texture fondo;
    private Texture logo;
    private Texture fondoSuave;
    private Texture fondoMapa;
    private Texture redondeado;

    
    private Stack<Pantalla> pila = new Stack<>();
     private GestionUsuarios gestionUsuarios;
    private GestorAudio audio;

    @Override
    public void create() {
        skin = new Skin(Gdx.files.internal("ui/uiskin.json"));
        cambiarLetra();

        I18NBundle.setSimpleFormatter(true);           
        I18NBundle.setExceptionOnMissingKey(false);    
        idioma = "es";   
        cargarTextos();
         gestionUsuarios = new GestionUsuarios();
        audio = new GestorAudio();   

        for (int i = 0; i < TOTAL_AVATARES; i++) {
            avatares[i] = new Texture(Gdx.files.internal("avatares/avatar" + (i + 1) + ".png"));
            avatares[i].setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);   
        }
        fondo = cargarImagen("imagenes/fondo.jpg");
        logo = cargarImagen("imagenes/logo.png");
        fondoSuave = cargarImagen("imagenes/fondo_manchas.jpg");
        fondoMapa = cargarImagen("imagenes/fondo_mapa.jpg");
        redondeado = cargarImagen("imagenes/redondeado.png");
        crearEstilos();
        
        TextField.TextFieldStyle estiloCaja = skin.get(TextField.TextFieldStyle.class);
        estiloCaja.background.setLeftWidth(10);
        estiloCaja.background.setRightWidth(10);
        estiloCaja.focusedBackground.setLeftWidth(10);
        estiloCaja.focusedBackground.setRightWidth(10);
        estiloCaja.disabledBackground.setLeftWidth(10);
        estiloCaja.disabledBackground.setRightWidth(10);
        
        AbrirPantalla(new PantallaLogin(this));
    }

    //Avanza a una pantalla nueva
    public void AbrirPantalla(Pantalla nueva) {
        pila.push(nueva);
        setScreen(nueva);
    }

    // Regresa a la pantalla anterior
    public void regresar() {
        if (pila.size() <= 1) {
            return; 
        }
        final Pantalla actual = pila.pop();
        setScreen(pila.peek());
        
        Gdx.app.postRunnable(new Runnable() {
            @Override
            public void run() {
                actual.dispose();
            }
        });
    }
     public void reiniciarPantallas(Pantalla nueva) {
        setScreen(nueva);
        while (pila.isEmpty() == false) {
            final Pantalla vieja = pila.pop();
            Gdx.app.postRunnable(new Runnable() {
                @Override
                public void run() {
                    vieja.dispose();
                }
            });
        }
        pila.push(nueva);
    }
    public Skin getSkin() {
        return skin;
    }
    
    @Override
    public void render() {
        audio.actualizar(Gdx.graphics.getDeltaTime());  
        super.render();
    }

    @Override
    public void dispose() {
         try {
            gestionUsuarios.cerrarSesion();
        } catch (IOException e) {
            Gdx.app.error("FlowFree", "No se pudo guardar al salir", e);
        }
        while (pila.isEmpty() == false) {
            pila.pop().dispose();
        }
        skin.dispose();   
        fondo.dispose();
        logo.dispose();
        fondoSuave.dispose();
        fondoMapa.dispose();
        redondeado.dispose();
        audio.dispose();
        for (Texture avatar : avatares) {
            avatar.dispose();
        }
        
    }
 
    // Decoración 

   
    private void cambiarLetra() {
        BitmapFont letra = cargarLetra("ui/poppins.fnt");
        BitmapFont letraTitulo = cargarLetra("ui/poppins-titulo.fnt");
        skin.add("poppins", letra, BitmapFont.class);
        skin.add("poppins-titulo", letraTitulo, BitmapFont.class);

        skin.get(Label.LabelStyle.class).font = letra;
        skin.get(TextButton.TextButtonStyle.class).font = letra;
        skin.get(TextField.TextFieldStyle.class).font = letra;
        skin.get(TextField.TextFieldStyle.class).messageFont = letra;
        skin.get(CheckBox.CheckBoxStyle.class).font = letra;
        skin.get(Window.WindowStyle.class).titleFont = letra;

       
        skin.add("titulo", new Label.LabelStyle(letraTitulo, Color.WHITE));
    }

    private BitmapFont cargarLetra(String archivo) {
        BitmapFont letra = new BitmapFont(Gdx.files.internal(archivo));
        letra.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        return letra;
    }

    private Texture cargarImagen(String archivo) {
        Texture imagen = new Texture(Gdx.files.internal(archivo));
        imagen.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        return imagen;
    }

    public Texture getFondo() {
        return fondo;
    }

    
    private void crearEstilos() {
        skin.add("redondeado", new NinePatch(redondeado, 16, 16, 16, 16));

        TextButton.TextButtonStyle principal = new TextButton.TextButtonStyle(skin.get(TextButton.TextButtonStyle.class));
        principal.up = skin.newDrawable("white", Color.valueOf("378ADD"));
        principal.over = skin.newDrawable("white", Color.valueOf("4F9BE6"));
        principal.down = skin.newDrawable("white", Color.valueOf("2A6CB0"));
        skin.add("principal", principal);

       
        TextField.TextFieldStyle estiloCaja = skin.get(TextField.TextFieldStyle.class);
        estiloCaja.background = skin.newDrawable("white", Color.valueOf("2C2F42"));
        estiloCaja.focusedBackground = skin.newDrawable("white", Color.valueOf("40455E"));

        // Botones grises 
        TextButton.TextButtonStyle estiloBoton = skin.get(TextButton.TextButtonStyle.class);
        estiloBoton.up = skin.newDrawable("white", Color.valueOf("2E3247"));
        estiloBoton.over = skin.newDrawable("white", Color.valueOf("3A3F58"));
        estiloBoton.down = skin.newDrawable("white", Color.valueOf("24273A"));

        // Diálogos (confirmar / avisar) 
        Window.WindowStyle estiloVentana = skin.get(Window.WindowStyle.class);
        estiloVentana.background = skin.newDrawable("redondeado", new Color(0.16f, 0.16f, 0.21f, 1f));
        estiloVentana.stageBackground = skin.newDrawable("white", new Color(0, 0, 0, 0.55f));
        estiloVentana.titleFontColor = Color.WHITE;

       
        Texture texCasilla = cargarImagen("imagenes/casilla.png");
        Texture texCasillaMarcada = cargarImagen("imagenes/casilla_marcada.png");
        Texture texBarra = cargarImagen("imagenes/barra.png");
        Texture texPerilla = cargarImagen("imagenes/perilla.png");
        skin.add("casilla", texCasilla);
        skin.add("casilla_marcada", texCasillaMarcada);
        skin.add("barra", texBarra);
        skin.add("perilla", texPerilla);

        CheckBox.CheckBoxStyle estiloCasilla = skin.get(CheckBox.CheckBoxStyle.class);
        estiloCasilla.checkboxOff = new TextureRegionDrawable(texCasilla);
        estiloCasilla.checkboxOn = new TextureRegionDrawable(texCasillaMarcada);
        estiloCasilla.checkboxOver = null;

        NinePatchDrawable fondoBarra = new NinePatchDrawable(new NinePatch(texBarra, 4, 4, 0, 0));
        TextureRegionDrawable perilla = new TextureRegionDrawable(texPerilla);
        Slider.SliderStyle estiloBarra = skin.get("default-horizontal", Slider.SliderStyle.class);
        estiloBarra.background = fondoBarra.tint(new Color(0.35f, 0.35f, 0.42f, 1f));
        estiloBarra.knobBefore = fondoBarra.tint(Color.valueOf("378ADD"));
        estiloBarra.knob = perilla;
        estiloBarra.knobOver = perilla;
        estiloBarra.knobDown = perilla;
    }

    public Texture getFondoMapa() {
        return fondoMapa;
    }

    public Texture getFondoSuave() {
        return fondoSuave;
    }

    public Texture getLogo() {
        return logo;
    }

    public Texture getAvatar(String nombre) {
        for (int i = 0; i < TOTAL_AVATARES; i++) {
            if (nombre.equals("avatar" + (i + 1))) {
                return avatares[i];
            }
        }
        return avatares[0];  
    }

    public Texture getAvatar(int numero) {
        return avatares[numero - 1];
    }

    // Idioma 

 
    public void cambiarIdioma(String codigo) {
        idioma = codigo;
        cargarTextos();
    }

    private void cargarTextos() {
        textos = I18NBundle.createBundle(Gdx.files.internal("diccionario/textos"), Locale.forLanguageTag(idioma), "UTF-8");
    }

       public String texto(String clave) {
        return textos.get(clave);
    }

  
    public String texto(String clave, Object... datos) {
        return textos.format(clave, datos);
    }

    public String getIdioma() {
        return idioma;
    }

    public GestorAudio getAudio() {
        return audio;
    }

    public GestionUsuarios getGestionUsuarios() {
        return gestionUsuarios;
    }
}