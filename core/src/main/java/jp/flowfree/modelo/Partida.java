package jp.flowfree.modelo;

import java.io.Serializable;
import jp.flowfree.enums.EstadoNivel;

public class Partida implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final int TOTAL_NIVELES = 5;
    public static final int VIDAS_INICIALES = 3;

    private int numero;                 
    private int vidas;
    private EstadoNivel[] estados;     
    private int[] puntajes;             
    private long tiempoJugado;         
    private long fechaCreacion;
    private int ultimoNivelGanado;     
    private int[] tiempos;            

    public Partida(int numero) {
        this.numero = numero;
        this.tiempoJugado = 0;
        this.fechaCreacion = System.currentTimeMillis();
        reiniciar();
    }

  
    public void reiniciar() {
        vidas = VIDAS_INICIALES;
        estados = new EstadoNivel[TOTAL_NIVELES];
        puntajes = new int[TOTAL_NIVELES];
        tiempos = new int[TOTAL_NIVELES];
        for (int i = 0; i < TOTAL_NIVELES; i++) {
            estados[i] = EstadoNivel.BLOQUEADO;
            puntajes[i] = 0;
        }
        estados[0] = EstadoNivel.DISPONIBLE;
        ultimoNivelGanado = 0;
    }

  
    public void completarNivel(int nivel, int puntaje, int segundos) {
        int i = nivel - 1;
        estados[i] = EstadoNivel.COMPLETADO;
        if (tiempos == null) {
            tiempos = new int[TOTAL_NIVELES];   
        }
        if (puntaje > puntajes[i]) {
            puntajes[i] = puntaje;
            tiempos[i] = segundos;
        }
        if (nivel < TOTAL_NIVELES) {
            if (estados[i + 1] == EstadoNivel.BLOQUEADO) {
                estados[i + 1] = EstadoNivel.DISPONIBLE;
            }
        }
        ultimoNivelGanado = nivel;
    }

   
 
    public boolean estaCompletada() {
        return estados[TOTAL_NIVELES - 1] == EstadoNivel.COMPLETADO;
    }

    public boolean perderVida() {
        if (estaCompletada()) {
            return false;  
        }
        vidas--;
        if (vidas <= 0) {
            reiniciar();
            return true;
        }
        return false;
    }

    public boolean estaBloqueado(int nivel) {
        return estados[nivel - 1] == EstadoNivel.BLOQUEADO;
    }

    public int getPuntajeTotal() {
        int total = 0;
        for (int i = 0; i < TOTAL_NIVELES; i++) {
            total = total + puntajes[i];
        }
        return total;
    }

    public int getNivelesCompletados() {
        int cantidad = 0;
        for (int i = 0; i < TOTAL_NIVELES; i++) {
            if (estados[i] == EstadoNivel.COMPLETADO) {
                cantidad++;
            }
        }
        return cantidad;
    }

 
    public int getNivelAlcanzado() {
        for (int nivel = TOTAL_NIVELES; nivel >= 1; nivel--) {
            if (estaBloqueado(nivel) == false) {
                return nivel;
            }
        }
        return 1;
    }

    public void sumarTiempo(long segundos) {
        tiempoJugado = tiempoJugado + segundos;
    }

       public void limpiarUltimoNivelGanado() {
        ultimoNivelGanado = 0;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public int getNumero() {
        return numero;
    }

    public int getVidas() {
        return vidas;
    }

    public EstadoNivel getEstado(int nivel) {
        return estados[nivel - 1];
    }

    public int getPuntaje(int nivel) {
        return puntajes[nivel - 1];
    }

   
    public int getTiempo(int nivel) {
        if (tiempos == null) {
            return 0;
        }
        return tiempos[nivel - 1];
    }

    public long getTiempoJugado() {
        return tiempoJugado;
    }

    public long getFechaCreacion() {
        return fechaCreacion;
    }

    public int getUltimoNivelGanado() {
        return ultimoNivelGanado;
    }
}
