package jp.flowfree.juego;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import jp.flowfree.enums.TipoCasilla;


public class Pared extends ElementoTablero {

    private static final Color COLOR_PARED = new Color(0.37f, 0.37f, 0.35f, 1);

    public Pared(int fila, int columna) {
        super(fila, columna);
    }

    @Override
    public TipoCasilla getTipo() {
        return TipoCasilla.PARED;
    }

    @Override
    public void dibujar(ShapeRenderer pincel, float x, float y, float celda) {
        pincel.setColor(COLOR_PARED);
        pincel.rect(x, y, celda, celda);
    }
}
