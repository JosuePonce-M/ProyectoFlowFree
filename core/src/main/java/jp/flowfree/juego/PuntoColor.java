package jp.flowfree.juego;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import jp.flowfree.enums.ColorPunto;
import jp.flowfree.enums.TipoCasilla;


public class PuntoColor extends ElementoTablero {

    private ColorPunto color;

    public PuntoColor(int fila, int columna, ColorPunto color) {
        super(fila, columna);
        this.color = color;
    }

    @Override
    public TipoCasilla getTipo() {
        return TipoCasilla.PUNTO;
    }

    @Override
    public ColorPunto getColor() {
        return color;
    }

    @Override
    public void dibujar(ShapeRenderer pincel, float x, float y, float celda) {
        pincel.setColor(color.getColor());
        pincel.circle(x + celda / 2, y + celda / 2, celda * 0.34f, 40);
    }
}
