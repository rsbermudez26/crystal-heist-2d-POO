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
 * Personaje controlado por un jugador. Reune lo que comparten las tres clases;
 * cada subclase define su propia habilidad especial.
 */
public abstract class Heroe extends EntidadMovil {

    private static final double RADIO_HEROE = 0.34;
    private static final double ENFRIAMIENTO_MINIMO_SUPERCARGA_SEG = 0.25;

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
        this.estadisticas = new EstadisticasBase();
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

    /**
     * Activa un modificador temporal. El decorador debe envolver las estadisticas actuales
     * para que los efectos se acumulen.
     */
    public void aplicarDecorador(DecoradorEstadisticasHeroe decorador) {
        if (decorador != null) {
            this.estadisticas = decorador;
        }
    }

    /**
     * Velocidad real del heroe: baja con cada cristal, hasta un minimo,
     * y cambia con los modificadores activos.
     */
    public double getVelocidadEfectiva() {
        ConfiguracionJuego cfg = ConfiguracionJuego.obtenerInstancia();
        double factorPeso = Math.max(
                cfg.getFactorVelocidadMinimo(),
                1.0 - (cristalesLlevados * cfg.getPenalizacionVelocidadPorCristal()));
        return getVelocidadBase() * factorPeso * estadisticas.getMultiplicadorVelocidad();
    }

    /**
     * Resplandor del heroe en celdas. Crece con los cristales y vale 0 con Camuflaje.
     */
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

    /**
     * Pasa los cristales que lleva a su cuenta de depositados.
     *
     * @return cantidad depositada.
     */
    public int depositarCristales() {
        int cantidad = cristalesLlevados;
        cristalesDepositados += cantidad;
        cristalesLlevados = 0;
        return cantidad;
    }

    /**
     * Vacia el inventario; el motor se encarga de dejar los cristales en el suelo.
     *
     * @return cantidad que llevaba.
     */
    public int derramarCristales() {
        int cantidad = cristalesLlevados;
        cristalesLlevados = 0;
        return cantidad;
    }

    /**
     * Resta HP, salvo que tenga el escudo activo. Al llegar a 0 comienza la espera para reaparecer.
     *
     * @return danio que realmente recibio.
     */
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

    /**
     * Recupera HP sin pasar del maximo.
     */
    public void curar(int cantidad) {
        if (vivo && cantidad > 0) {
            hp = Math.min(hpMaximo, hp + cantidad);
        }
    }

    /**
     * Devuelve al heroe a su punto de inicio con la vida completa y sin modificadores.
     */
    public void reaparecer() {
        this.hp = hpMaximo;
        this.vivo = true;
        this.tiempoReaparicion = 0.0;
        this.enfriamientoPrimario = 0.0;
        this.enfriamientoEspecial = 0.0;
        this.estadisticas = new EstadisticasBase();
        setX(puntoInicio.getColumna() + 0.5);
        setY(puntoInicio.getFila() + 0.5);
    }

    /**
     * Descuenta el tiempo de recargas, modificadores y reaparicion.
     *
     * @param dt segundos transcurridos.
     * @return true si el heroe acaba de reaparecer.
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
            enfriamientoEspecial = Math.min(enfriamientoEspecial, ENFRIAMIENTO_MINIMO_SUPERCARGA_SEG);
        }
        enfriamientoEspecial = Math.max(0.0, enfriamientoEspecial - dt);
        return false;
    }

    /**
     * Dispara en la direccion dada, o hacia donde mira si no se indica ninguna.
     *
     * @throws ExcepcionAccionInvalida si esta incapacitado o el arma sigue en recarga.
     */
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
        String idProyectil = entorno.siguienteId(getId() + "_P_");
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

    /**
     * Usa la habilidad de su clase y deja corriendo la recarga.
     *
     * @throws ExcepcionAccionInvalida si esta incapacitado o la habilidad sigue en recarga.
     */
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

        double multiplicador = estadisticas.getMultiplicadorEnfriamiento();
        if (multiplicador <= 0.0) {
            // Ni con Supercargador se puede usar en cada tick: llenaria el mapa de disparos o trampas.
            enfriamientoEspecial = ENFRIAMIENTO_MINIMO_SUPERCARGA_SEG;
        } else {
            enfriamientoEspecial = claseHeroe.getEnfriamientoEspecialSeg() * multiplicador;
        }
    }

    /**
     * Habilidad propia de cada clase de heroe.
     */
    protected abstract void ejecutarHabilidadEspecial(AccionesEntorno entorno, Direccion direccion);
}
