package jp.flowfree.juego;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import jp.flowfree.enums.ColorPunto;
import jp.flowfree.enums.TipoCasilla;


public abstract class ElementoTablero {

    protected int fila;
    protected int columna;

    public ElementoTablero(int fila, int columna) {
        this.fila = fila;
        this.columna = columna;
    }

    // Qué tipo de casilla ocupa
    public abstract TipoCasilla getTipo();

   
    public abstract void dibujar(ShapeRenderer pincel, float x, float y, float celda);


    public ColorPunto getColor() {
        return null;
    }

    public int getFila() {
        return fila;
    }

    public int getColumna() {
        return columna;
    }
}
