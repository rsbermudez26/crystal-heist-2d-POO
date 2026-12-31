package com.crystalheist.servidor.red;

import com.crystalheist.comun.configuracion.ConfiguracionJuego;
import com.crystalheist.comun.excepciones.ExcepcionAccionInvalida;
import com.crystalheist.comun.excepciones.ExcepcionSalaLlena;
import com.crystalheist.comun.modelo.FaseJuego;
import com.crystalheist.comun.modelo.InstantaneaMundo;
import com.crystalheist.comun.protocolo.AdaptadorMensajesSocket;
import com.crystalheist.comun.protocolo.JugadorSala;
import com.crystalheist.comun.protocolo.MensajeBienvenido;
import com.crystalheist.comun.protocolo.MensajeComando;
import com.crystalheist.comun.protocolo.MensajeEvento;
import com.crystalheist.comun.protocolo.MensajeSala;
import com.crystalheist.comun.protocolo.MensajeUnirse;
import com.crystalheist.ia.GestorGuardiasIA;
import com.crystalheist.servidor.entidades.Heroe;
import com.crystalheist.servidor.modos.ModoExtraccion;
import com.crystalheist.servidor.nucleo.ComandoDisparar;
import com.crystalheist.servidor.nucleo.ComandoHabilidadEspecial;
import com.crystalheist.servidor.nucleo.ComandoJugador;
import com.crystalheist.servidor.nucleo.ComandoMover;
import com.crystalheist.servidor.nucleo.MapaLaberinto;
import com.crystalheist.servidor.nucleo.MotorJuego;

import java.util.ArrayList;
import java.util.List;

/**
 * Une a los clientes conectados con la partida que juegan. La usan a la vez el bucle del juego
 * y los hilos de los clientes, por eso todos sus metodos son synchronized.
 */
class SalaJuego {

    private final List<ManejadorCliente> clientes;
    private final AdaptadorMensajesSocket adaptador;
    private MotorJuego motor;

    SalaJuego() {
        this.clientes = new ArrayList<>();
        this.adaptador = new AdaptadorMensajesSocket();
        this.motor = crearMotor();
    }

    synchronized MotorJuego getMotor() {
        return motor;
    }

    /**
     * Guarda a un cliente recien conectado. Todavia no juega: falta que envie UNIRSE.
     */
    synchronized void agregar(ManejadorCliente cliente) {
        clientes.add(cliente);
    }

    /**
     * Mete al cliente en la partida que espera jugadores y avisa a los demas.
     *
     * @throws ExcepcionAccionInvalida si el cliente ya esta en la partida.
     * @throws ExcepcionSalaLlena si no hay cupo o la partida ya comenzo.
     */
    synchronized void unir(ManejadorCliente cliente, MensajeUnirse mensaje)
            throws ExcepcionAccionInvalida, ExcepcionSalaLlena {
        if (cliente.getIdJugador() != null) {
            throw new ExcepcionAccionInvalida("Ya estas en la partida.");
        }
        String id = motor.siguienteId("P");
        motor.registrarJugador(id, mensaje.getNombreJugador(), mensaje.getClaseHeroe());
        cliente.setIdJugador(id);

        MapaLaberinto mapa = motor.getMapa();
        cliente.enviar(adaptador.serializarBienvenido(
                new MensajeBienvenido(id, mapa.getFilas(), mapa.getColumnas(), mapa.serializarCeldas())));
        difundirSala();
        if (motor.getFase() != FaseJuego.SALA_ESPERA) {
            difundirEvento(MensajeEvento.PARTIDA_INICIADA, "Comienza la partida.");
        }
    }

    /**
     * Encola la accion a nombre del jugador de esa conexion, asi nadie puede mover a otro.
     *
     * @throws ExcepcionAccionInvalida si el cliente no esta en una partida.
     */
    synchronized void recibirComando(ManejadorCliente cliente, MensajeComando mensaje) throws ExcepcionAccionInvalida {
        if (cliente.getIdJugador() == null) {
            throw new ExcepcionAccionInvalida("Primero debes unirte a la partida.");
        }
        motor.encolarComando(crearComando(cliente.getIdJugador(), mensaje));
    }

    /**
     * Quita a un cliente que se desconecto. Si era el ultimo jugador, se prepara otra partida.
     */
    synchronized void retirar(ManejadorCliente cliente) {
        clientes.remove(cliente);
        String id = cliente.getIdJugador();
        if (id == null) {
            return;
        }
        cliente.setIdJugador(null);
        String nombre = motor.getHeroe(id).getNombreJugador();
        motor.removerJugador(id);

        if (motor.getHeroes().isEmpty()) {
            motor = crearMotor();
            return;
        }
        if (motor.getFase() == FaseJuego.SALA_ESPERA) {
            difundirSala();
        }
        difundirEvento(MensajeEvento.JUGADOR_SALIO, nombre + " salio de la partida.");
    }

    /**
     * Avanza la partida un tick y envia el resultado a los jugadores.
     *
     * @param dt segundos transcurridos desde el tick anterior.
     */
    synchronized void avanzar(double dt) {
        InstantaneaMundo mundo = motor.avanzarTick(dt);
        if (mundo.getFase() == FaseJuego.SALA_ESPERA) {
            return; // En la sala basta con los mensajes SALA.
        }
        difundir(adaptador.serializarEstado(mundo));
        if (mundo.getFase() == FaseJuego.FINALIZADA) {
            difundir(adaptador.serializarFin(mundo.getResultado()));
            prepararOtraPartida();
        }
    }

    synchronized void desconectarTodos() {
        for (ManejadorCliente cliente : clientes) {
            cliente.cerrar();
        }
    }

    private MotorJuego crearMotor() {
        MapaLaberinto mapa = MapaLaberinto.crearMapaPorDefecto();
        MotorJuego nuevo = new MotorJuego(mapa, new ModoExtraccion());
        nuevo.setControladorGuardias(new GestorGuardiasIA(mapa));
        return nuevo;
    }

    /**
     * Los clientes siguen conectados y pueden enviar UNIRSE otra vez para jugar la siguiente.
     */
    private void prepararOtraPartida() {
        for (ManejadorCliente cliente : clientes) {
            cliente.setIdJugador(null);
        }
        motor = crearMotor();
    }

    private ComandoJugador crearComando(String idJugador, MensajeComando mensaje) {
        switch (mensaje.getAccion()) {
            case DISPARAR:
                return new ComandoDisparar(idJugador, mensaje.getDireccion());
            case ESPECIAL:
                return new ComandoHabilidadEspecial(idJugador, mensaje.getDireccion());
            default:
                return new ComandoMover(idJugador, mensaje.getDireccion());
        }
    }

    private void difundirSala() {
        List<JugadorSala> jugadores = new ArrayList<>();
        for (Heroe heroe : motor.getHeroes()) {
            jugadores.add(new JugadorSala(heroe.getId(), heroe.getNombreJugador(), heroe.getClaseHeroe()));
        }
        int requeridos = ConfiguracionJuego.obtenerInstancia().getJugadoresRequeridos();
        difundir(adaptador.serializarSala(new MensajeSala(requeridos, jugadores)));
    }

    private void difundirEvento(String tipo, String detalle) {
        difundir(adaptador.serializarEvento(new MensajeEvento(tipo, detalle)));
    }

    /**
     * Envia la linea a los que estan en la partida, no a los que aun no se unen.
     */
    private void difundir(String linea) {
        for (ManejadorCliente cliente : clientes) {
            if (cliente.getIdJugador() != null) {
                cliente.enviar(linea);
            }
        }
    }
}
