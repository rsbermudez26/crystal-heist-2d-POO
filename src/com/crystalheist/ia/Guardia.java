package com.crystalheist.ia;

import com.crystalheist.comun.configuracion.ConfiguracionJuego;
import com.crystalheist.comun.modelo.Direccion;
import com.crystalheist.comun.modelo.ModoGuardia;
import com.crystalheist.comun.modelo.PosicionGrilla;
import com.crystalheist.servidor.entidades.EntidadMovil;
import com.crystalheist.servidor.entidades.Heroe;
import com.crystalheist.servidor.nucleo.MapaLaberinto;
import com.crystalheist.servidor.nucleo.MotorJuego;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Guardia de seguridad controlado por el servidor.
 * Lo que hace en cada momento depende de su estado actual (patron State).
 */
public class Guardia extends EntidadMovil {

    private static final double UMBRAL_CAMUFLAJE = 0.01;
    private static final double TOLERANCIA_CELDA = 0.14;

    private final BuscadorRutas buscadorRutas;
    private final List<PosicionGrilla> puntosPatrulla;

    private EstadoGuardia estadoActual;
    private List<PosicionGrilla> rutaActual;
    private int indicePatrulla;
    private String idObjetivo;
    private double enfriamientoAtaque;

    public Guardia(
            String id,
            PosicionGrilla posicionInicial,
            List<PosicionGrilla> puntosPatrulla,
            int indicePatrullaInicial,
            BuscadorRutas buscadorRutas) {
        super(
                id,
                posicionInicial.getColumna() + 0.5,
                posicionInicial.getFila() + 0.5,
                ConfiguracionJuego.obtenerInstancia().getRadioGuardiaCeldas(),
                ConfiguracionJuego.obtenerInstancia().getVelocidadPatrullajeGuardia());
        this.buscadorRutas = (buscadorRutas != null) ? buscadorRutas : new BuscadorRutasBFS();
        this.puntosPatrulla = (puntosPatrulla != null)
                ? new ArrayList<>(puntosPatrulla)
                : new ArrayList<>();
        this.indicePatrulla = this.puntosPatrulla.isEmpty() ? 0 : (indicePatrullaInicial % this.puntosPatrulla.size());
        this.estadoActual = new EstadoPatrullaje();
        this.rutaActual = new ArrayList<>();
        this.idObjetivo = null;
        this.enfriamientoAtaque = 0.0;
    }

    public EstadoGuardia getEstadoActual() {
        return estadoActual;
    }

    public ModoGuardia getModoActual() {
        return estadoActual.getModo();
    }

    public BuscadorRutas getBuscadorRutas() {
        return buscadorRutas;
    }

    public String getIdObjetivo() {
        return idObjetivo;
    }

    public void setIdObjetivo(String idObjetivo) {
        this.idObjetivo = idObjetivo;
    }

    public void cambiarEstado(EstadoGuardia nuevoEstado) {
        if (nuevoEstado != null) {
            this.estadoActual = nuevoEstado;
            this.rutaActual.clear();
        }
    }

    public void actualizarIA(MapaLaberinto mapa, Collection<Heroe> heroes, MotorJuego motor, double dt) {
        if (dt <= 0.0) {
            return;
        }
        enfriamientoAtaque = Math.max(0.0, enfriamientoAtaque - dt);
        estadoActual.actualizar(this, mapa, heroes, motor, dt);
    }

    public boolean puedeAtacar() {
        return enfriamientoAtaque <= 0.0;
    }

    public void reiniciarEnfriamientoAtaque() {
        enfriamientoAtaque = ConfiguracionJuego.obtenerInstancia().getEnfriamientoAtaqueGuardiaSeg();
    }

    /**
     * Entrega los puntos de patrulla en orden y vuelve a empezar al terminar.
     */
    public PosicionGrilla obtenerSiguientePuntoPatrulla() {
        if (puntosPatrulla.isEmpty()) {
            return null;
        }
        PosicionGrilla destino = puntosPatrulla.get(indicePatrulla);
        indicePatrulla = (indicePatrulla + 1) % puntosPatrulla.size();
        return destino;
    }

    public boolean tieneRutaActiva() {
        return !rutaActual.isEmpty();
    }

    public void setRutaActual(List<PosicionGrilla> nuevaRuta) {
        this.rutaActual = new ArrayList<>(nuevaRuta);
    }

    /**
     * Avanza hacia la siguiente celda de la ruta. Si una esquina le corta el paso,
     * primero se centra en su celda y retoma el giro en los ticks siguientes.
     */
    public void seguirRuta(double velocidad, double dt, MapaLaberinto mapa) {
        while (!rutaActual.isEmpty()) {
            PosicionGrilla siguiente = rutaActual.get(0);
            double objetivoX = siguiente.getColumna() + 0.5;
            double objetivoY = siguiente.getFila() + 0.5;
            double dx = objetivoX - getX();
            double dy = objetivoY - getY();

            if (Math.hypot(dx, dy) <= TOLERANCIA_CELDA) {
                rutaActual.remove(0);
                continue;
            }

            Direccion direccion;
            if (Math.abs(dx) >= Math.abs(dy)) {
                direccion = (dx > 0) ? Direccion.DERECHA : Direccion.IZQUIERDA;
            } else {
                direccion = (dy > 0) ? Direccion.ABAJO : Direccion.ARRIBA;
            }
            if (!mover(direccion, velocidad, dt, mapa)) {
                centrarEnCelda(direccion, velocidad, dt, mapa);
            }
            return;
        }
    }

    /**
     * Busca al heroe mas cercano que pueda detectar. Mientras mas brilla, desde mas lejos lo nota.
     *
     * @param margenExtra celdas que se suman al rango de vision.
     * @return el heroe detectado, o null si no hay ninguno.
     */
    public Heroe buscarObjetivoVisible(Collection<Heroe> heroes, double margenExtra) {
        ConfiguracionJuego cfg = ConfiguracionJuego.obtenerInstancia();
        double rangoBase = cfg.getRangoVisionGuardiaCeldas();
        double brilloBase = cfg.getRadioBrilloBaseCeldas();

        Heroe masCercano = null;
        double mejorDistancia = Double.MAX_VALUE;

        for (Heroe heroe : heroes) {
            if (!heroe.estaVivo()) {
                continue;
            }
            double brillo = heroe.getRadioBrillo();
            if (brillo <= UMBRAL_CAMUFLAJE) {
                continue; // Tiene Camuflaje.
            }

            double bonusBrillo = Math.max(0.0, brillo - brilloBase);
            double radioDeteccion = rangoBase + bonusBrillo + margenExtra;
            double distancia = distanciaA(heroe);

            if (distancia <= radioDeteccion && distancia < mejorDistancia) {
                mejorDistancia = distancia;
                masCercano = heroe;
            }
        }
        return masCercano;
    }

    public Heroe buscarHeroePorId(Collection<Heroe> heroes, String id) {
        if (id == null) {
            return null;
        }
        for (Heroe heroe : heroes) {
            if (id.equals(heroe.getId())) {
                return heroe;
            }
        }
        return null;
    }

    /**
     * Acerca al guardia al centro de su celda en el eje contrario al que esta bloqueado.
     */
    private void centrarEnCelda(Direccion bloqueada, double velocidad, double dt, MapaLaberinto mapa) {
        PosicionGrilla celda = getCeldaActual();
        Direccion ajuste;
        double desvio;
        if (bloqueada.getDx() == 0) {
            desvio = celda.getColumna() + 0.5 - getX();
            ajuste = (desvio > 0) ? Direccion.DERECHA : Direccion.IZQUIERDA;
        } else {
            desvio = celda.getFila() + 0.5 - getY();
            ajuste = (desvio > 0) ? Direccion.ABAJO : Direccion.ARRIBA;
        }
        // Se recorta el paso para no pasarse del centro y quedar oscilando.
        double tiempoAjuste = Math.min(dt, Math.abs(desvio) / velocidad);
        mover(ajuste, velocidad, tiempoAjuste, mapa);
    }
}
