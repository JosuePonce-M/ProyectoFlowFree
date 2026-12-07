package jp.flowfree.util;

import java.util.Comparator;

public class ListaEnlazada<T> {

    private class Nodo {
        T dato;
        Nodo siguiente;

        Nodo(T dato) {
            this.dato = dato;
        }
    }

    private Nodo cabeza;
    private int tamano;

    public void insertarOrdenado(T dato, Comparator<T> criterio) {
        Nodo nuevo = new Nodo(dato);
        if (cabeza == null || criterio.compare(dato, cabeza.dato) < 0) {
            nuevo.siguiente = cabeza;
            cabeza = nuevo;
        } else {
            Nodo actual = cabeza;
            boolean buscando = true;
            while (buscando) {
                if (actual.siguiente == null) {
                    buscando = false;
                } else if (criterio.compare(dato, actual.siguiente.dato) < 0) {
                    buscando = false;
                } else {
                    actual = actual.siguiente;
                }
            }
            nuevo.siguiente = actual.siguiente;
            actual.siguiente = nuevo;
        }
        tamano++;
    }

    public T obtener(int indice) {
        Nodo actual = cabeza;
        for (int i = 0; i < indice; i++) {
            actual = actual.siguiente;
        }
        return actual.dato;
    }

    public int getTamano() {
        return tamano;
    }
}
