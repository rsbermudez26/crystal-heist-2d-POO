package com.crystalheist.servidor.nucleo;

import com.crystalheist.comun.modelo.ClaseHeroe;
import com.crystalheist.comun.modelo.Direccion;
import com.crystalheist.comun.modelo.FaseJuego;
import com.crystalheist.comun.modelo.ModoGuardia;
import com.crystalheist.comun.modelo.TipoConsumible;
import com.crystalheist.comun.modelo.TipoModoJuego;
import com.crystalheist.servidor.modos.ResultadoPartida;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Snapshot inmutable del estado global del mundo (Ley de Demeter).
 * Se usa para serializar mensajes de red y renderizar el cliente sin exponer
 * las entidades mutables internas del servidor.
 */
public final class InstantaneaMundo {

    private final long tick;
    private final TipoModoJuego tipoModo;
    private final FaseJuego fase;
    private final double cuentaRegresivaSeg;
    private final String idLiderCuenta;
    private final ResultadoPartida resultado;
    private final int filas;
    private final int columnas;
    private final String celdasSerializadas;
    private final List<InfoHeroe> heroes;
    private final List<InfoGuardia> guardias;
    private final List<InfoCristal> cristales;
    private final List<InfoProyectil> proyectiles;
    private final List<InfoTrampa> trampas;
    private final List<InfoConsumible> consumibles;

    public InstantaneaMundo(
            long tick,
            TipoModoJuego tipoModo,
            FaseJuego fase,
            double cuentaRegresivaSeg,
            String idLiderCuenta,
            ResultadoPartida resultado,
            int filas,
            int columnas,
            String celdasSerializadas,
            List<InfoHeroe> heroes,
            List<InfoGuardia> guardias,
            List<InfoCristal> cristales,
            List<InfoProyectil> proyectiles,
            List<InfoTrampa> trampas,
            List<InfoConsumible> consumibles) {
        this.tick = tick;
        this.tipoModo = tipoModo;
        this.fase = fase;
        this.cuentaRegresivaSeg = cuentaRegresivaSeg;
        this.idLiderCuenta = idLiderCuenta;
        this.resultado = resultado;
        this.filas = filas;
        this.columnas = columnas;
        this.celdasSerializadas = celdasSerializadas;
        this.heroes = Collections.unmodifiableList(new ArrayList<>(heroes));
        this.guardias = Collections.unmodifiableList(new ArrayList<>(guardias));
        this.cristales = Collections.unmodifiableList(new ArrayList<>(cristales));
        this.proyectiles = Collections.unmodifiableList(new ArrayList<>(proyectiles));
        this.trampas = Collections.unmodifiableList(new ArrayList<>(trampas));
        this.consumibles = Collections.unmodifiableList(new ArrayList<>(consumibles));
    }

    public long getTick() {
        return tick;
    }

    public TipoModoJuego getTipoModo() {
        return tipoModo;
    }

    public FaseJuego getFase() {
        return fase;
    }

    public double getCuentaRegresivaSeg() {
        return cuentaRegresivaSeg;
    }

    public String getIdLiderCuenta() {
        return idLiderCuenta;
    }

    public ResultadoPartida getResultado() {
        return resultado;
    }

    public int getFilas() {
        return filas;
    }

    public int getColumnas() {
        return columnas;
    }

    public String getCeldasSerializadas() {
        return celdasSerializadas;
    }

    public List<InfoHeroe> getHeroes() {
        return heroes;
    }

    public List<InfoGuardia> getGuardias() {
        return guardias;
    }

    public List<InfoCristal> getCristales() {
        return cristales;
    }

    public List<InfoProyectil> getProyectiles() {
        return proyectiles;
    }

    public List<InfoTrampa> getTrampas() {
        return trampas;
    }

    public List<InfoConsumible> getConsumibles() {
        return consumibles;
    }

    public static final class InfoHeroe {
        public final String id;
        public final String nombre;
        public final int indiceJugador;
        public final ClaseHeroe clase;
        public final double x;
        public final double y;
        public final Direccion orientacion;
        public final int hp;
        public final int hpMaximo;
        public final int cristalesLlevados;
        public final int cristalesDepositados;
        public final double radioBrillo;
        public final double enfriamientoEspecial;
        public final double tiempoReaparicion;
        public final boolean vivo;
        public final boolean escudoActivo;

        public InfoHeroe(
                String id,
                String nombre,
                int indiceJugador,
                ClaseHeroe clase,
                double x,
                double y,
                Direccion orientacion,
                int hp,
                int hpMaximo,
                int cristalesLlevados,
                int cristalesDepositados,
                double radioBrillo,
                double enfriamientoEspecial,
                double tiempoReaparicion,
                boolean vivo,
                boolean escudoActivo) {
            this.id = id;
            this.nombre = nombre;
            this.indiceJugador = indiceJugador;
            this.clase = clase;
            this.x = x;
            this.y = y;
            this.orientacion = orientacion;
            this.hp = hp;
            this.hpMaximo = hpMaximo;
            this.cristalesLlevados = cristalesLlevados;
            this.cristalesDepositados = cristalesDepositados;
            this.radioBrillo = radioBrillo;
            this.enfriamientoEspecial = enfriamientoEspecial;
            this.tiempoReaparicion = tiempoReaparicion;
            this.vivo = vivo;
            this.escudoActivo = escudoActivo;
        }
    }

    public static final class InfoGuardia {
        public final String id;
        public final double x;
        public final double y;
        public final ModoGuardia modo;

        public InfoGuardia(String id, double x, double y, ModoGuardia modo) {
            this.id = id;
            this.x = x;
            this.y = y;
            this.modo = modo;
        }
    }

    public static final class InfoCristal {
        public final String id;
        public final double x;
        public final double y;

        public InfoCristal(String id, double x, double y) {
            this.id = id;
            this.x = x;
            this.y = y;
        }
    }

    public static final class InfoProyectil {
        public final String id;
        public final String idPropietario;
        public final double x;
        public final double y;
        public final boolean perforante;

        public InfoProyectil(String id, String idPropietario, double x, double y, boolean perforante) {
            this.id = id;
            this.idPropietario = idPropietario;
            this.x = x;
            this.y = y;
            this.perforante = perforante;
        }
    }

    public static final class InfoTrampa {
        public final String id;
        public final String idPropietario;
        public final double x;
        public final double y;

        public InfoTrampa(String id, String idPropietario, double x, double y) {
            this.id = id;
            this.idPropietario = idPropietario;
            this.x = x;
            this.y = y;
        }
    }

    public static final class InfoConsumible {
        public final String id;
        public final TipoConsumible tipo;
        public final double x;
        public final double y;

        public InfoConsumible(String id, TipoConsumible tipo, double x, double y) {
            this.id = id;
            this.tipo = tipo;
            this.x = x;
            this.y = y;
        }
    }
}
