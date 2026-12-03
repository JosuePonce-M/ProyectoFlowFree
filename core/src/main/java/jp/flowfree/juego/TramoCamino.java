package jp.flowfree.juego;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import jp.flowfree.enums.ColorPunto;
import jp.flowfree.enums.TipoCasilla;

/** El jugador: cada casilla de la línea que va trazando */
public class TramoCamino extends ElementoTablero {

    private ColorPunto color;
    private TramoCamino anterior;   // tramo de donde viene la línea (null si es el primero)

    public TramoCamino(int fila, int columna, ColorPunto color, TramoCamino anterior) {
        super(fila, columna);
        this.color = color;
        this.anterior = anterior;
    }

    @Override
    public TipoCasilla getTipo() {
        return TipoCasilla.CAMINO;
    }

    @Override
    public ColorPunto getColor() {
        return color;
    }

    @Override
    public void dibujar(ShapeRenderer pincel, float x, float y, float celda) {
        Color c = color.getColor();
        // Fondo suave de su color en la casilla, como en el juego original
        pincel.setColor(c.r, c.g, c.b, 0.18f);
        pincel.rect(x, y, celda, celda);

        float grosor = celda * 0.3f;
        float cx = x + celda / 2;
        float cy = y + celda / 2;
        pincel.setColor(c);
        pincel.circle(cx, cy, grosor / 2, 20);
        if (anterior != null) {
            // Une su centro con el del tramo anterior
            float px = cx + (anterior.columna - columna) * celda;
            float py = cy - (anterior.fila - fila) * celda;
            pincel.rectLine(px, py, cx, cy, grosor);
        }
    }
}
