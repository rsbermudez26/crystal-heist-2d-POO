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
    private static final double SEPARACION_MUESTRAS_VISION = 0.10;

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
     * primero se centra en su celda y retoma el giro en los ticks siguientes. Si encuentra
     * un muro nuevo en el camino, descarta la ruta para que su estado calcule otra.
     */
    public void seguirRuta(double velocidad, double dt, MapaLaberinto mapa) {
        while (!rutaActual.isEmpty()) {
            PosicionGrilla siguiente = rutaActual.get(0);
            if (!mapa.esTransitable(siguiente)) {
                rutaActual.clear();
                return;
            }
            double objetivoX = siguiente.getColumna() + 0.5;
            double objetivoY = siguiente.getFila() + 0.5;
            double dx = objetivoX - getX();
            double dy = objetivoY - getY();

            if (Math.hypot(dx, dy) <= TOLERANCIA_CELDA) {
                rutaActual.remove(0);
                continue;
            }

            avanzarHacia(dx, dy, velocidad, dt, mapa);
            return;
        }
    }

    /**
     * Va directo hacia un heroe que ya esta en su misma celda, hasta tocarlo.
     */
    public void acercarseA(Heroe objetivo, double velocidad, double dt, MapaLaberinto mapa) {
        if (!colisionaCon(objetivo)) {
            avanzarHacia(objetivo.getX() - getX(), objetivo.getY() - getY(), velocidad, dt, mapa);
        }
    }

    /**
     * Busca al heroe mas cercano que pueda detectar: lo ve si no hay muros de por medio,
     * o nota el brillo de sus cristales aunque los haya.
     *
     * @param margenExtra celdas que se suman al rango de vision.
     * @return el heroe detectado, o null si no hay ninguno.
     */
    public Heroe buscarObjetivoVisible(MapaLaberinto mapa, Collection<Heroe> heroes, double margenExtra) {
        return buscarObjetivoVisible(mapa, heroes, margenExtra, null);
    }

    /**
     * Igual que la anterior, pero sin tomar en cuenta a un heroe.
     *
     * @param idIgnorado id del heroe que se omite, o null para revisarlos a todos.
     */
    public Heroe buscarObjetivoVisible(
            MapaLaberinto mapa, Collection<Heroe> heroes, double margenExtra, String idIgnorado) {
        ConfiguracionJuego cfg = ConfiguracionJuego.obtenerInstancia();
        double rangoBase = cfg.getRangoVisionGuardiaCeldas();
        double brilloBase = cfg.getRadioBrilloBaseCeldas();

        Heroe masCercano = null;
        double mejorDistancia = Double.MAX_VALUE;

        for (Heroe heroe : heroes) {
            if (!heroe.estaVivo() || heroe.getId().equals(idIgnorado)) {
                continue;
            }
            double brillo = heroe.getRadioBrillo();
            if (brillo <= UMBRAL_CAMUFLAJE) {
                continue; // Tiene Camuflaje.
            }

            double bonusBrillo = Math.max(0.0, brillo - brilloBase);
            double distancia = distanciaA(heroe);
            boolean loVe = distancia <= rangoBase + margenExtra
                    && tieneLineaDeVision(mapa, getX(), getY(), heroe.getX(), heroe.getY());
            boolean loDelataElBrillo = heroe.getCristalesLlevados() > 0
                    && distancia <= rangoBase + bonusBrillo + margenExtra;

            if ((loVe || loDelataElBrillo) && distancia < mejorDistancia) {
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
     * Revisa puntos seguidos entre las dos posiciones; un solo muro o bloque ya tapa la vista.
     */
    private boolean tieneLineaDeVision(MapaLaberinto mapa, double x1, double y1, double x2, double y2) {
        double distancia = Math.hypot(x2 - x1, y2 - y1);
        int muestras = (int) Math.ceil(distancia / SEPARACION_MUESTRAS_VISION);
        for (int i = 1; i < muestras; i++) {
            double avance = (double) i / muestras;
            int fila = (int) Math.floor(y1 + (y2 - y1) * avance);
            int columna = (int) Math.floor(x1 + (x2 - x1) * avance);
            if (!mapa.esTransitable(fila, columna)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Da un paso por el eje donde falta mas distancia. Si no puede, se centra en su celda.
     */
    private void avanzarHacia(double dx, double dy, double velocidad, double dt, MapaLaberinto mapa) {
        Direccion direccion;
        if (Math.abs(dx) >= Math.abs(dy)) {
            direccion = (dx > 0) ? Direccion.DERECHA : Direccion.IZQUIERDA;
        } else {
            direccion = (dy > 0) ? Direccion.ABAJO : Direccion.ARRIBA;
        }
        if (!mover(direccion, velocidad, dt, mapa)) {
            centrarEnCelda(direccion, velocidad, dt, mapa);
        }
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
