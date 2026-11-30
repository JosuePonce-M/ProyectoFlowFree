package jp.flowfree.modelo;

import java.io.Serializable;
import jp.flowfree.enums.ResultadoNivel;


public class RegistroPartida implements Serializable {

    private static final long serialVersionUID = 1L;

    private long fecha;
    private int numeroPartida;
    private int nivel;
    private ResultadoNivel resultado;
    private int puntaje;      
    private int segundos;

    public RegistroPartida(int numeroPartida, int nivel, ResultadoNivel resultado, int puntaje, int segundos) {
        this.fecha = System.currentTimeMillis();
        this.numeroPartida = numeroPartida;
        this.nivel = nivel;
        this.resultado = resultado;
        this.puntaje = puntaje;
        this.segundos = segundos;
    }

    public long getFecha() {
        return fecha;
    }

    public int getNumeroPartida() {
        return numeroPartida;
    }

    public int getNivel() {
        return nivel;
    }

    public ResultadoNivel getResultado() {
        return resultado;
    }

    public int getPuntaje() {
        return puntaje;
    }

    public int getSegundos() {
        return segundos;
    }
}
