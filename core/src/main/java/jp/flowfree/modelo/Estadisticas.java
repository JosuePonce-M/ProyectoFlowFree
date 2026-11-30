package jp.flowfree.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import jp.flowfree.enums.ResultadoNivel;

public class Estadisticas implements Serializable {

    private static final long serialVersionUID = 1L;

    private int partidasJugadas;      
    private int nivelesCompletados;    
    private long tiempoTotalJugado;    
    private ArrayList<RegistroPartida> historial;
    private int[] mejorPorNivel;      

    public Estadisticas() {
        this.partidasJugadas = 0;
        this.nivelesCompletados = 0;
        this.tiempoTotalJugado = 0;
        this.historial = new ArrayList<>();
        this.mejorPorNivel = new int[Partida.TOTAL_NIVELES];
    }

    // Suma un nivel jugado
    public void registrarNivel(RegistroPartida registro) {
        partidasJugadas++;
        tiempoTotalJugado = tiempoTotalJugado + registro.getSegundos();
        if (registro.getResultado() == ResultadoNivel.GANADO) {
            nivelesCompletados++;
        }
        historial.add(0, registro);
    }

 
    public int mejorarPuntaje(int nivel, int puntaje) {
        if (mejorPorNivel == null) {
            mejorPorNivel = new int[Partida.TOTAL_NIVELES];   // archivos viejos no lo tenían
        }
        int anterior = mejorPorNivel[nivel - 1];
        if (puntaje <= anterior) {
            return 0;
        }
        mejorPorNivel[nivel - 1] = puntaje;
        return puntaje - anterior;
    }

   
    public long getTiempoPromedio() {
        if (partidasJugadas == 0) {
            return 0;
        }
        return tiempoTotalJugado / partidasJugadas;
    }

    public int getPartidasJugadas() {
        return partidasJugadas;
    }

    public int getNivelesCompletados() {
        return nivelesCompletados;
    }

    public long getTiempoTotalJugado() {
        return tiempoTotalJugado;
    }

    public ArrayList<RegistroPartida> getHistorial() {
        return historial;
    }
}
