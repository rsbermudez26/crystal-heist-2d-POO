package com.crystalheist.comun.configuracion;

/**
 * Valores de balance y de red del juego reunidos en un solo lugar.
 * Es un Singleton: todas las clases consultan la misma instancia.
 */
public final class ConfiguracionJuego {

    private static ConfiguracionJuego instancia;

    // Red y bucle principal
    private final int puertoServidor = 5050;
    private final int jugadoresRequeridos = 3;
    private final int frecuenciaTicksHz = 30;
    private final long duracionTickMs = 1000L / frecuenciaTicksHz;
    private final int silencioMaximoMs = 15000;

    // Dimensiones del mapa (en celdas)
    private final int columnasMapa = 21;
    private final int filasMapa = 15;
    private final int tamanoCeldaPx = 48;

    // Parametros de heroes
    private final int hpMaximoTirador = 90;
    private final int hpMaximoTanque = 150;
    private final int hpMaximoSaboteador = 105;

    private final double velocidadBaseTirador = 3.8;
    private final double velocidadBaseTanque = 3.1;
    private final double velocidadBaseSaboteador = 3.6;

    private final double enfriamientoEspecialTiradorSeg = 5.0;
    private final double enfriamientoEspecialTanqueSeg = 7.0;
    private final double enfriamientoEspecialSaboteadorSeg = 6.0;

    private final double enfriamientoDisparoPrimarioSeg = 0.45;
    private final int danioProyectilPrimario = 20;
    private final int danioProyectilPerforante = 35;
    private final double velocidadProyectilPrimario = 9.0;
    private final double velocidadProyectilPerforante = 13.5;

    private final double tiempoReaparicionSeg = 5.0;
    private final double duracionEscudoTanqueSeg = 4.0;
    private final double duracionTrampaSeg = 10.0;
    private final int danioTrampa = 30;

    // Fisica y visibilidad de cristales
    private final double penalizacionVelocidadPorCristal = 0.06;
    private final double factorVelocidadMinimo = 0.45;
    private final double radioBrilloBaseCeldas = 1.1;
    private final double radioBrilloPorCristal = 0.65;
    private final double intervaloGeneracionCristalSeg = 6.0;
    private final int maximoCristalesActivosNucleo = 14;

    // Condiciones de victoria (Modo Extraccion obligatorio)
    private final int metaCristalesExtraccion = 10;
    private final double cuentaRegresivaFinalSeg = 8.0;

    // Consumibles y modificadores
    private final double probabilidadConsumible = 0.40;
    private final double fraccionCuracionPocion = 0.40;
    private final double multiplicadorVelocidadPropulsor = 1.45;
    private final double duracionPropulsorSeg = 6.0;
    private final double duracionSupercargadorSeg = 5.0;
    private final double duracionCamuflajeSeg = 5.0;

    // Guardias de Seguridad (IA)
    private final double radioGuardiaCeldas = 0.34;
    private final double velocidadPatrullajeGuardia = 2.1;
    private final double velocidadPersecucionGuardia = 3.2;
    private final double rangoVisionGuardiaCeldas = 4.2;
    private final int danioContactoGuardia = 25;
    private final double enfriamientoAtaqueGuardiaSeg = 1.1;

    private ConfiguracionJuego() {
    }

    /**
     * Devuelve la unica configuracion del juego y la crea la primera vez que se pide.
     * Es synchronized porque el servidor la consulta desde varios hilos.
     */
    public static synchronized ConfiguracionJuego obtenerInstancia() {
        if (instancia == null) {
            instancia = new ConfiguracionJuego();
        }
        return instancia;
    }

    public int getPuertoServidor() {
        return puertoServidor;
    }

    public int getJugadoresRequeridos() {
        return jugadoresRequeridos;
    }

    public int getFrecuenciaTicksHz() {
        return frecuenciaTicksHz;
    }

    public long getDuracionTickMs() {
        return duracionTickMs;
    }

    /**
     * @return tiempo que el servidor espera sin recibir nada de un cliente antes de desconectarlo.
     */
    public int getSilencioMaximoMs() {
        return silencioMaximoMs;
    }

    public int getColumnasMapa() {
        return columnasMapa;
    }

    public int getFilasMapa() {
        return filasMapa;
    }

    public int getTamanoCeldaPx() {
        return tamanoCeldaPx;
    }

    public int getHpMaximoTirador() {
        return hpMaximoTirador;
    }

    public int getHpMaximoTanque() {
        return hpMaximoTanque;
    }

    public int getHpMaximoSaboteador() {
        return hpMaximoSaboteador;
    }

    public double getVelocidadBaseTirador() {
        return velocidadBaseTirador;
    }

    public double getVelocidadBaseTanque() {
        return velocidadBaseTanque;
    }

    public double getVelocidadBaseSaboteador() {
        return velocidadBaseSaboteador;
    }

    public double getEnfriamientoEspecialTiradorSeg() {
        return enfriamientoEspecialTiradorSeg;
    }

    public double getEnfriamientoEspecialTanqueSeg() {
        return enfriamientoEspecialTanqueSeg;
    }

    public double getEnfriamientoEspecialSaboteadorSeg() {
        return enfriamientoEspecialSaboteadorSeg;
    }

    public double getEnfriamientoDisparoPrimarioSeg() {
        return enfriamientoDisparoPrimarioSeg;
    }

    public int getDanioProyectilPrimario() {
        return danioProyectilPrimario;
    }

    public int getDanioProyectilPerforante() {
        return danioProyectilPerforante;
    }

    public double getVelocidadProyectilPrimario() {
        return velocidadProyectilPrimario;
    }

    public double getVelocidadProyectilPerforante() {
        return velocidadProyectilPerforante;
    }

    public double getTiempoReaparicionSeg() {
        return tiempoReaparicionSeg;
    }

    public double getDuracionEscudoTanqueSeg() {
        return duracionEscudoTanqueSeg;
    }

    public double getDuracionTrampaSeg() {
        return duracionTrampaSeg;
    }

    public int getDanioTrampa() {
        return danioTrampa;
    }

    public double getPenalizacionVelocidadPorCristal() {
        return penalizacionVelocidadPorCristal;
    }

    public double getFactorVelocidadMinimo() {
        return factorVelocidadMinimo;
    }

    public double getRadioBrilloBaseCeldas() {
        return radioBrilloBaseCeldas;
    }

    public double getRadioBrilloPorCristal() {
        return radioBrilloPorCristal;
    }

    public double getIntervaloGeneracionCristalSeg() {
        return intervaloGeneracionCristalSeg;
    }

    public int getMaximoCristalesActivosNucleo() {
        return maximoCristalesActivosNucleo;
    }

    public int getMetaCristalesExtraccion() {
        return metaCristalesExtraccion;
    }

    public double getCuentaRegresivaFinalSeg() {
        return cuentaRegresivaFinalSeg;
    }

    public double getProbabilidadConsumible() {
        return probabilidadConsumible;
    }

    public double getFraccionCuracionPocion() {
        return fraccionCuracionPocion;
    }

    public double getMultiplicadorVelocidadPropulsor() {
        return multiplicadorVelocidadPropulsor;
    }

    public double getDuracionPropulsorSeg() {
        return duracionPropulsorSeg;
    }

    public double getDuracionSupercargadorSeg() {
        return duracionSupercargadorSeg;
    }

    public double getDuracionCamuflajeSeg() {
        return duracionCamuflajeSeg;
    }

    public double getRadioGuardiaCeldas() {
        return radioGuardiaCeldas;
    }

    public double getVelocidadPatrullajeGuardia() {
        return velocidadPatrullajeGuardia;
    }

    public double getVelocidadPersecucionGuardia() {
        return velocidadPersecucionGuardia;
    }

    public double getRangoVisionGuardiaCeldas() {
        return rangoVisionGuardiaCeldas;
    }

    public int getDanioContactoGuardia() {
        return danioContactoGuardia;
    }

    public double getEnfriamientoAtaqueGuardiaSeg() {
        return enfriamientoAtaqueGuardiaSeg;
    }
}
