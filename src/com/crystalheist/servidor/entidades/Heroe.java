package com.crystalheist.servidor.entidades;

import com.crystalheist.comun.configuracion.ConfiguracionJuego;
import com.crystalheist.comun.excepciones.ExcepcionAccionInvalida;
import com.crystalheist.comun.modelo.ClaseHeroe;
import com.crystalheist.comun.modelo.Direccion;
import com.crystalheist.comun.modelo.PosicionGrilla;
import com.crystalheist.servidor.modificadores.DecoradorEstadisticasHeroe;
import com.crystalheist.servidor.modificadores.EstadisticasBase;
import com.crystalheist.servidor.modificadores.EstadisticasHeroe;
import com.crystalheist.servidor.nucleo.AccionesEntorno;

/**
 * Clase abstracta que encapsula el estado y comportamiento comun de los 3 heroes
 * (Tirador, Tanque y Saboteador).
 */
public abstract class Heroe extends EntidadMovil {

    private static final double RADIO_HEROE = 0.34;

    private final String nombreJugador;
    private final int indiceJugador;
    private final ClaseHeroe claseHeroe;
    private final PosicionGrilla puntoInicio;
    private final int hpMaximo;

    private int hp;
    private int cristalesLlevados;
    private int cristalesDepositados;
    private double enfriamientoPrimario;
    private double enfriamientoEspecial;
    private double tiempoReaparicion;
    private boolean vivo;
    private EstadisticasHeroe estadisticas;

    protected Heroe(
            String id,
            String nombreJugador,
            int indiceJugador,
            ClaseHeroe claseHeroe,
            PosicionGrilla puntoInicio) {
        super(id, puntoInicio.getColumna() + 0.5, puntoInicio.getFila() + 0.5, RADIO_HEROE, claseHeroe.getVelocidadBase());
        this.nombreJugador = nombreJugador;
        this.indiceJugador = indiceJugador;
        this.claseHeroe = claseHeroe;
        this.puntoInicio = puntoInicio;
        this.hpMaximo = claseHeroe.getHpMaximo();
        this.hp = hpMaximo;
        this.cristalesLlevados = 0;
        this.cristalesDepositados = 0;
        this.enfriamientoPrimario = 0.0;
        this.enfriamientoEspecial = 0.0;
        this.tiempoReaparicion = 0.0;
        this.vivo = true;
        this.estadisticas = EstadisticasBase.INSTANCIA;
    }

    public String getNombreJugador() {
        return nombreJugador;
    }

    public int getIndiceJugador() {
        return indiceJugador;
    }

    public ClaseHeroe getClaseHeroe() {
        return claseHeroe;
    }

    public PosicionGrilla getPuntoInicio() {
        return puntoInicio;
    }

    public int getHpMaximo() {
        return hpMaximo;
    }

    public int getHp() {
        return hp;
    }

    public int getCristalesLlevados() {
        return cristalesLlevados;
    }

    public int getCristalesDepositados() {
        return cristalesDepositados;
    }

    public double getEnfriamientoEspecial() {
        return enfriamientoEspecial;
    }

    public double getTiempoReaparicion() {
        return tiempoReaparicion;
    }

    public boolean estaVivo() {
        return vivo;
    }

    public EstadisticasHeroe getEstadisticas() {
        return estadisticas;
    }

    public boolean tieneEscudoActivo() {
        return estadisticas.tieneEscudoActivo();
    }

    public void aplicarDecorador(DecoradorEstadisticasHeroe decorador) {
        if (decorador != null) {
            this.estadisticas = decorador;
        }
    }

    public double getVelocidadEfectiva() {
        ConfiguracionJuego cfg = ConfiguracionJuego.obtenerInstancia();
        double factorPeso = Math.max(
                cfg.getFactorVelocidadMinimo(),
                1.0 - (cristalesLlevados * cfg.getPenalizacionVelocidadPorCristal()));
        return getVelocidadBase() * factorPeso * estadisticas.getMultiplicadorVelocidad();
    }

    public double getRadioBrillo() {
        ConfiguracionJuego cfg = ConfiguracionJuego.obtenerInstancia();
        double brilloBase = cfg.getRadioBrilloBaseCeldas() + (cristalesLlevados * cfg.getRadioBrilloPorCristal());
        return brilloBase * estadisticas.getMultiplicadorBrillo();
    }

    public void recogerCristal() {
        if (vivo) {
            cristalesLlevados++;
        }
    }

    public int depositarCristales() {
        int cantidad = cristalesLlevados;
        cristalesDepositados += cantidad;
        cristalesLlevados = 0;
        return cantidad;
    }

    public int derramarCristales() {
        int cantidad = cristalesLlevados;
        cristalesLlevados = 0;
        return cantidad;
    }

    public int recibirDanio(int cantidad) {
        if (!vivo || cantidad <= 0 || estadisticas.tieneEscudoActivo()) {
            return 0;
        }
        int danioReal = Math.min(hp, cantidad);
        hp -= danioReal;
        if (hp <= 0) {
            hp = 0;
            vivo = false;
            tiempoReaparicion = ConfiguracionJuego.obtenerInstancia().getTiempoReaparicionSeg();
        }
        return danioReal;
    }

    public void curar(int cantidad) {
        if (vivo && cantidad > 0) {
            hp = Math.min(hpMaximo, hp + cantidad);
        }
    }

    public void reaparecer() {
        this.hp = hpMaximo;
        this.vivo = true;
        this.tiempoReaparicion = 0.0;
        this.enfriamientoPrimario = 0.0;
        this.enfriamientoEspecial = 0.0;
        this.estadisticas = EstadisticasBase.INSTANCIA;
        setX(puntoInicio.getColumna() + 0.5);
        setY(puntoInicio.getFila() + 0.5);
    }

    /**
     * Actualiza enfriamientos, decoradores y temporizador de reaparicion.
     * @return true si el heroe acaba de reaparecer en este tick.
     */
    public boolean actualizarTemporizadores(double dt) {
        if (dt <= 0.0) {
            return false;
        }
        estadisticas.actualizar(dt);
        estadisticas = estadisticas.desenvolverExpirados();

        if (!vivo) {
            tiempoReaparicion = Math.max(0.0, tiempoReaparicion - dt);
            if (tiempoReaparicion <= 0.0) {
                reaparecer();
                return true;
            }
            return false;
        }

        enfriamientoPrimario = Math.max(0.0, enfriamientoPrimario - dt);
        if (estadisticas.getMultiplicadorEnfriamiento() <= 0.0) {
            enfriamientoEspecial = 0.0;
        } else {
            enfriamientoEspecial = Math.max(0.0, enfriamientoEspecial - dt);
        }
        return false;
    }

    public void intentarDisparoPrimario(AccionesEntorno entorno, Direccion direccion) throws ExcepcionAccionInvalida {
        if (!vivo) {
            throw new ExcepcionAccionInvalida("No puedes disparar mientras estas incapacitado.");
        }
        if (enfriamientoPrimario > 0.0) {
            throw new ExcepcionAccionInvalida("El disparo primario esta en enfriamiento.");
        }
        Direccion dir = (direccion != null && direccion.estaEnMovimiento()) ? direccion : getOrientacion();
        setOrientacion(dir);

        ConfiguracionJuego cfg = ConfiguracionJuego.obtenerInstancia();
        String idProyectil = getId() + "_P_" + System.nanoTime();
        double origenX = getX() + dir.getDx() * (getRadio() + 0.16);
        double origenY = getY() + dir.getDy() * (getRadio() + 0.16);
        entorno.agregarProyectil(new Proyectil(
                idProyectil,
                getId(),
                origenX,
                origenY,
                dir,
                cfg.getVelocidadProyectilPrimario(),
                cfg.getDanioProyectilPrimario(),
                false,
                1));
        enfriamientoPrimario = cfg.getEnfriamientoDisparoPrimarioSeg();
    }

    public void intentarUsarEspecial(AccionesEntorno entorno, Direccion direccion) throws ExcepcionAccionInvalida {
        if (!vivo) {
            throw new ExcepcionAccionInvalida("No puedes usar habilidades mientras estas incapacitado.");
        }
        if (enfriamientoEspecial > 0.0) {
            throw new ExcepcionAccionInvalida(
                    String.format("Habilidad especial en recarga (%.1f s).", enfriamientoEspecial));
        }
        Direccion dir = (direccion != null && direccion.estaEnMovimiento()) ? direccion : getOrientacion();
        setOrientacion(dir);

        ejecutarHabilidadEspecial(entorno, dir);

        double baseCd = claseHeroe.getEnfriamientoEspecialSeg();
        enfriamientoEspecial = baseCd * estadisticas.getMultiplicadorEnfriamiento();
    }

    /**
     * Habilidad Especial Polimorfica definida por cada subclase de heroe.
     */
    protected abstract void ejecutarHabilidadEspecial(AccionesEntorno entorno, Direccion direccion);
}
