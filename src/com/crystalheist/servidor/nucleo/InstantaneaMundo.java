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
 * Estado de la partida en un tick. Es lo que se envia a los clientes,
 * sin darles acceso a las entidades del servidor.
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

    /**
     * Datos visibles de un heroe.
     */
    public static final class InfoHeroe {
        private final String id;
        private final String nombre;
        private final int indiceJugador;
        private final ClaseHeroe clase;
        private final double x;
        private final double y;
        private final Direccion orientacion;
        private final int hp;
        private final int hpMaximo;
        private final int cristalesLlevados;
        private final int cristalesDepositados;
        private final double radioBrillo;
        private final double enfriamientoEspecial;
        private final double enfriamientoEspecialMaximo;
        private final double tiempoReaparicion;
        private final boolean vivo;
        private final boolean escudoActivo;
        private final boolean velocidadAumentada;
        private final boolean supercargaActiva;
        private final boolean camuflajeActivo;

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
                double enfriamientoEspecialMaximo,
                double tiempoReaparicion,
                boolean vivo,
                boolean escudoActivo,
                boolean velocidadAumentada,
                boolean supercargaActiva,
                boolean camuflajeActivo) {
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
            this.enfriamientoEspecialMaximo = enfriamientoEspecialMaximo;
            this.tiempoReaparicion = tiempoReaparicion;
            this.vivo = vivo;
            this.escudoActivo = escudoActivo;
            this.velocidadAumentada = velocidadAumentada;
            this.supercargaActiva = supercargaActiva;
            this.camuflajeActivo = camuflajeActivo;
        }

        public String getId() {
            return id;
        }

        public String getNombre() {
            return nombre;
        }

        public int getIndiceJugador() {
            return indiceJugador;
        }

        public ClaseHeroe getClase() {
            return clase;
        }

        public double getX() {
            return x;
        }

        public double getY() {
            return y;
        }

        public Direccion getOrientacion() {
            return orientacion;
        }

        public int getHp() {
            return hp;
        }

        public int getHpMaximo() {
            return hpMaximo;
        }

        public int getCristalesLlevados() {
            return cristalesLlevados;
        }

        public int getCristalesDepositados() {
            return cristalesDepositados;
        }

        public double getRadioBrillo() {
            return radioBrillo;
        }

        public double getEnfriamientoEspecial() {
            return enfriamientoEspecial;
        }

        /**
         * @return recarga completa de su clase, para dibujar la barra en proporcion.
         */
        public double getEnfriamientoEspecialMaximo() {
            return enfriamientoEspecialMaximo;
        }

        public double getTiempoReaparicion() {
            return tiempoReaparicion;
        }

        public boolean estaVivo() {
            return vivo;
        }

        public boolean tieneEscudoActivo() {
            return escudoActivo;
        }

        public boolean tieneVelocidadAumentada() {
            return velocidadAumentada;
        }

        public boolean tieneSupercargaActiva() {
            return supercargaActiva;
        }

        public boolean tieneCamuflajeActivo() {
            return camuflajeActivo;
        }
    }

    /**
     * Posicion y estado de un guardia.
     */
    public static final class InfoGuardia {
        private final String id;
        private final double x;
        private final double y;
        private final ModoGuardia modo;

        public InfoGuardia(String id, double x, double y, ModoGuardia modo) {
            this.id = id;
            this.x = x;
            this.y = y;
            this.modo = modo;
        }

        public String getId() {
            return id;
        }

        public double getX() {
            return x;
        }

        public double getY() {
            return y;
        }

        public ModoGuardia getModo() {
            return modo;
        }
    }

    /**
     * Cristal que esta en el suelo.
     */
    public static final class InfoCristal {
        private final String id;
        private final double x;
        private final double y;

        public InfoCristal(String id, double x, double y) {
            this.id = id;
            this.x = x;
            this.y = y;
        }

        public String getId() {
            return id;
        }

        public double getX() {
            return x;
        }

        public double getY() {
            return y;
        }
    }

    /**
     * Proyectil en vuelo.
     */
    public static final class InfoProyectil {
        private final String id;
        private final String idPropietario;
        private final double x;
        private final double y;
        private final boolean perforante;

        public InfoProyectil(String id, String idPropietario, double x, double y, boolean perforante) {
            this.id = id;
            this.idPropietario = idPropietario;
            this.x = x;
            this.y = y;
            this.perforante = perforante;
        }

        public String getId() {
            return id;
        }

        public String getIdPropietario() {
            return idPropietario;
        }

        public double getX() {
            return x;
        }

        public double getY() {
            return y;
        }

        public boolean esPerforante() {
            return perforante;
        }
    }

    /**
     * Trampa colocada por un Saboteador.
     */
    public static final class InfoTrampa {
        private final String id;
        private final String idPropietario;
        private final double x;
        private final double y;

        public InfoTrampa(String id, String idPropietario, double x, double y) {
            this.id = id;
            this.idPropietario = idPropietario;
            this.x = x;
            this.y = y;
        }

        public String getId() {
            return id;
        }

        public String getIdPropietario() {
            return idPropietario;
        }

        public double getX() {
            return x;
        }

        public double getY() {
            return y;
        }
    }

    /**
     * Consumible que esta en el suelo.
     */
    public static final class InfoConsumible {
        private final String id;
        private final TipoConsumible tipo;
        private final double x;
        private final double y;

        public InfoConsumible(String id, TipoConsumible tipo, double x, double y) {
            this.id = id;
            this.tipo = tipo;
            this.x = x;
            this.y = y;
        }

        public String getId() {
            return id;
        }

        public TipoConsumible getTipo() {
            return tipo;
        }

        public double getX() {
            return x;
        }

        public double getY() {
            return y;
        }
    }
}
