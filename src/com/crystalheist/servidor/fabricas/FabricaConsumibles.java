package com.crystalheist.servidor.fabricas;

import com.crystalheist.comun.modelo.PosicionGrilla;
import com.crystalheist.comun.modelo.TipoConsumible;
import com.crystalheist.servidor.entidades.Consumible;

import java.util.Random;

/**
 * Fabrica concreta de consumibles y modificadores (patron Factory).
 */
public final class FabricaConsumibles {

    private static final TipoConsumible[] TIPOS = TipoConsumible.values();
    private static final Random ALEATORIO = new Random();

    private FabricaConsumibles() {
        // Clase utilitaria no instanciable.
    }

    public static Consumible crear(String id, TipoConsumible tipo, PosicionGrilla celda) {
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de consumible no puede ser nulo.");
        }
        return new Consumible(id, tipo, celda);
    }

    public static Consumible crearAleatorio(String id, PosicionGrilla celda) {
        TipoConsumible elegido = TIPOS[ALEATORIO.nextInt(TIPOS.length)];
        return new Consumible(id, elegido, celda);
    }
}
