package jp.flowfree;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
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

    
    private Stack<Pantalla> pila = new Stack<>();
     private GestionUsuarios gestionUsuarios;
    private GestorAudio audio;

    @Override
    public void create() {
        skin = new Skin(Gdx.files.internal("ui/uiskin.json"));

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
        audio.dispose();
        for (Texture avatar : avatares) {
            avatar.dispose();
        }
        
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