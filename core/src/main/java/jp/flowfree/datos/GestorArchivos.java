package jp.flowfree.datos;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import jp.flowfree.modelo.Usuario;
import jp.flowfree.modelo.Partida;


public class GestorArchivos {

    public static final String Perfil = "perfil.dat";
    public static final String Preferencias = "preferencias.dat";
    public static final String Estadisticas = "estadisticas.dat";
    public static final String Partidas = "partidas";

    private File carpetaUsuarios;

    public GestorArchivos() {
        // carpeta personal de la persona
        File carpetaGeneral = new File(System.getProperty("user.home"), "FlowFreeDatos");
        carpetaUsuarios = new File(carpetaGeneral, "usuarios");

        
        if (carpetaUsuarios.exists() == false) {
            carpetaUsuarios.mkdirs();
        }
    }

    // Devuelve la carpeta de un usuario  
    public File carpetaDe(String nombreUsuario) {
        return new File(carpetaUsuarios, nombreUsuario);
    }

    public ArrayList<Usuario> leerTodosLosUsuarios() {
        ArrayList<Usuario> usuarios = new ArrayList<>();
        File[] carpetas = carpetaUsuarios.listFiles();
        if (carpetas == null) {
            return usuarios;
        }
        for (File carpeta : carpetas) {
            File perfil = new File(carpeta, Perfil);
            if (perfil.exists() == false) {
                continue;
            }
            try {
                usuarios.add((Usuario) leer(perfil));
            } catch (IOException e) {
                
            }
        }
        return usuarios;
    }

    
    public boolean existeUsuario(String nombreUsuario) {
        File[] carpetas = carpetaUsuarios.listFiles();
        if (carpetas == null) {
            return false;
        }
        for (File carpeta : carpetas) {
            if (carpeta.isDirectory() && carpeta.getName().equalsIgnoreCase(nombreUsuario)) {
                return true;
            }
        }
        return false;
    }

    /** Crea la carpeta del usuario con su subcarpeta de partidas. */
    public void crearCarpetaUsuario(String nombreUsuario) throws IOException {
        File partidas = new File(carpetaDe(nombreUsuario), Partidas);
        partidas.mkdirs();
        if (partidas.exists() == false) {
            throw new IOException("No se pudo crear la carpeta del usuario.");
        }
    }

    
    public void guardar(File archivo, Serializable objeto) throws IOException {
        File carpeta = archivo.getParentFile();
        if (carpeta.exists() == false) {
            carpeta.mkdirs();
        }
        ObjectOutputStream salida = new ObjectOutputStream(new FileOutputStream(archivo));
        salida.writeObject(objeto);
        salida.close();
    }

     public Object leer(File archivo) throws IOException {
        ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(archivo));
        try {
            return entrada.readObject();
        } catch (ClassNotFoundException e) {
            throw new IOException("El archivo " + archivo.getName() + " está dañado.");
        } finally {
            entrada.close();
        }
    }

    
    
    private File archivoPartida(String nombreUsuario, int numero) {
        File carpetaPartidas = new File(carpetaDe(nombreUsuario), Partidas);
        return new File(carpetaPartidas, "partida" + numero + ".dat");
    }

  
    public boolean existePartida(String nombreUsuario, int numero) {
        return archivoPartida(nombreUsuario, numero).exists();
    }

   
    public void guardarPartida(String nombreUsuario, Partida partida) throws IOException {
        guardar(archivoPartida(nombreUsuario, partida.getNumero()), partida);
    }

  
    public Partida leerPartida(String nombreUsuario, int numero) throws IOException {
        File archivo = archivoPartida(nombreUsuario, numero);
        if (archivo.exists() == false) {
            return null;
        }
        return (Partida) leer(archivo);
    }

  
    public void borrarPartida(String nombreUsuario, int numero) {
        archivoPartida(nombreUsuario, numero).delete();
    }

     //FUNCIÓN RECU
     // Borra un archivo o una carpeta completa con todo lo que tiene adentro.
     
    public void borrarRecursivo(File archivo) {
        if (archivo.isDirectory()) {
            File[] contenido = archivo.listFiles();
            if (contenido == null) {
                contenido = new File[0];
            }
            for (File hijo : contenido) {
                borrarRecursivo(hijo);
            }
        }
        archivo.delete();
    }
}