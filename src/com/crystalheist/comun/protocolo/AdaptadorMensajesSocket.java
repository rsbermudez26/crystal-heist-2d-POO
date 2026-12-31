package com.crystalheist.comun.protocolo;

import com.crystalheist.comun.excepciones.ExcepcionMensajeProtocolo;
import com.crystalheist.comun.modelo.ClaseHeroe;
import com.crystalheist.comun.modelo.Direccion;
import com.crystalheist.comun.modelo.InstantaneaMundo;
import com.crystalheist.comun.modelo.ResultadoPartida;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapta las lineas de texto que viajan por el socket a los objetos que usa el juego, y al reves
 * (patron Adapter). Las lineas se devuelven sin el salto final, que lo agrega quien las envia.
 */
public class AdaptadorMensajesSocket {

    private static final int DATOS_JUGADOR_SALA = 3;

    private final TraductorInstantanea traductorInstantanea;

    public AdaptadorMensajesSocket() {
        this.traductorInstantanea = new TraductorInstantanea();
    }

    /**
     * Averigua que mensaje es, para saber con que metodo interpretarlo.
     *
     * @throws ExcepcionMensajeProtocolo si la linea esta vacia o el tipo no existe.
     */
    public TipoMensaje interpretarTipo(String linea) throws ExcepcionMensajeProtocolo {
        return FormatoMensaje.leerTipo(linea);
    }

    public String serializarUnirse(MensajeUnirse mensaje) {
        return unirCampos(TipoMensaje.UNIRSE,
                FormatoMensaje.limpiarTexto(mensaje.getNombreJugador()),
                mensaje.getClaseHeroe().name());
    }

    public MensajeUnirse interpretarUnirse(String linea) throws ExcepcionMensajeProtocolo {
        String[] campos = FormatoMensaje.separarCampos(linea, TipoMensaje.UNIRSE, 3);
        // Se limpia otra vez: un nombre como ";;" quedaria vacio al reenviarlo a los demas jugadores.
        String nombre = FormatoMensaje.limpiarTexto(campos[1]);
        return new MensajeUnirse(
                FormatoMensaje.leerObligatorio(nombre, "nombre del jugador"),
                FormatoMensaje.leerEnum(ClaseHeroe.class, campos[2], "clase de heroe"));
    }

    public String serializarComando(MensajeComando mensaje) {
        return unirCampos(TipoMensaje.CMD, mensaje.getAccion().name(), mensaje.getDireccion().name());
    }

    /**
     * @throws ExcepcionMensajeProtocolo si la accion no existe o no admite esa direccion.
     */
    public MensajeComando interpretarComando(String linea) throws ExcepcionMensajeProtocolo {
        String[] campos = FormatoMensaje.separarCampos(linea, TipoMensaje.CMD, 3);
        TipoAccionRed accion = FormatoMensaje.leerEnum(TipoAccionRed.class, campos[1], "accion");
        Direccion direccion = FormatoMensaje.leerEnum(Direccion.class, campos[2], "direccion");
        if (!accion.admiteDireccion(direccion)) {
            throw new ExcepcionMensajeProtocolo(accion + " necesita una direccion, no " + direccion + ".");
        }
        return new MensajeComando(accion, direccion);
    }

    public String serializarPing(long marcaTiempo) {
        return unirCampos(TipoMensaje.PING, String.valueOf(marcaTiempo));
    }

    public long interpretarPing(String linea) throws ExcepcionMensajeProtocolo {
        return leerMarcaTiempo(linea, TipoMensaje.PING);
    }

    /**
     * @param marcaTiempo la misma que llego en el PING, para que el cliente calcule la demora.
     */
    public String serializarPong(long marcaTiempo) {
        return unirCampos(TipoMensaje.PONG, String.valueOf(marcaTiempo));
    }

    public long interpretarPong(String linea) throws ExcepcionMensajeProtocolo {
        return leerMarcaTiempo(linea, TipoMensaje.PONG);
    }

    public String serializarBienvenido(MensajeBienvenido mensaje) {
        return unirCampos(TipoMensaje.BIENVENIDO,
                FormatoMensaje.limpiarTexto(mensaje.getIdJugador()),
                String.valueOf(mensaje.getFilas()),
                String.valueOf(mensaje.getColumnas()),
                mensaje.getCeldasSerializadas());
    }

    public MensajeBienvenido interpretarBienvenido(String linea) throws ExcepcionMensajeProtocolo {
        String[] campos = FormatoMensaje.separarCampos(linea, TipoMensaje.BIENVENIDO, 5);
        int filas = FormatoMensaje.leerEntero(campos[2], "filas");
        int columnas = FormatoMensaje.leerEntero(campos[3], "columnas");
        return new MensajeBienvenido(
                FormatoMensaje.leerObligatorio(campos[1], "id del jugador"),
                filas,
                columnas,
                FormatoMensaje.leerCeldas(campos[4], filas, columnas));
    }

    public String serializarSala(MensajeSala mensaje) {
        List<String> jugadores = new ArrayList<>();
        for (JugadorSala jugador : mensaje.getJugadores()) {
            jugadores.add(String.join(FormatoMensaje.SEPARADOR_DATOS,
                    FormatoMensaje.limpiarTexto(jugador.getId()),
                    FormatoMensaje.limpiarTexto(jugador.getNombre()),
                    jugador.getClase().name()));
        }
        return unirCampos(TipoMensaje.SALA,
                String.valueOf(mensaje.getConectados()),
                String.valueOf(mensaje.getRequeridos()),
                String.join(FormatoMensaje.SEPARADOR_ELEMENTOS, jugadores));
    }

    /**
     * @throws ExcepcionMensajeProtocolo si faltan datos o la cantidad de conectados no coincide con la lista.
     */
    public MensajeSala interpretarSala(String linea) throws ExcepcionMensajeProtocolo {
        String[] campos = FormatoMensaje.separarCampos(linea, TipoMensaje.SALA, 4);
        int conectados = FormatoMensaje.leerEntero(campos[1], "conectados");
        int requeridos = FormatoMensaje.leerEntero(campos[2], "requeridos");
        List<JugadorSala> jugadores = new ArrayList<>();
        for (String elemento : FormatoMensaje.separarElementos(campos[3])) {
            String[] datos = FormatoMensaje.separarDatos(elemento, DATOS_JUGADOR_SALA, "jugador");
            jugadores.add(new JugadorSala(
                    FormatoMensaje.leerObligatorio(datos[0], "id del jugador"),
                    FormatoMensaje.leerObligatorio(datos[1], "nombre del jugador"),
                    FormatoMensaje.leerEnum(ClaseHeroe.class, datos[2], "clase de heroe")));
        }
        if (conectados != jugadores.size()) {
            throw new ExcepcionMensajeProtocolo(
                    "SALA anuncia " + conectados + " jugadores y trae " + jugadores.size() + ".");
        }
        return new MensajeSala(requeridos, jugadores);
    }

    public String serializarEstado(InstantaneaMundo mundo) {
        return traductorInstantanea.serializar(mundo);
    }

    public InstantaneaMundo interpretarEstado(String linea) throws ExcepcionMensajeProtocolo {
        return traductorInstantanea.interpretar(linea);
    }

    public String serializarEvento(MensajeEvento mensaje) {
        return unirCampos(TipoMensaje.EVENTO,
                FormatoMensaje.limpiarTexto(mensaje.getTipo()),
                FormatoMensaje.limpiarTexto(mensaje.getDetalle()));
    }

    public MensajeEvento interpretarEvento(String linea) throws ExcepcionMensajeProtocolo {
        String[] campos = FormatoMensaje.separarCampos(linea, TipoMensaje.EVENTO, 3);
        return new MensajeEvento(FormatoMensaje.leerObligatorio(campos[1], "tipo de evento"), campos[2]);
    }

    public String serializarError(MensajeError mensaje) {
        return unirCampos(TipoMensaje.ERROR,
                FormatoMensaje.limpiarTexto(mensaje.getCodigo()),
                FormatoMensaje.limpiarTexto(mensaje.getMensaje()));
    }

    public MensajeError interpretarError(String linea) throws ExcepcionMensajeProtocolo {
        String[] campos = FormatoMensaje.separarCampos(linea, TipoMensaje.ERROR, 3);
        return new MensajeError(FormatoMensaje.leerObligatorio(campos[1], "codigo de error"), campos[2]);
    }

    /**
     * @param resultado el de una partida que ya termino.
     */
    public String serializarFin(ResultadoPartida resultado) {
        return unirCampos(TipoMensaje.FIN,
                FormatoMensaje.limpiarTexto(resultado.getIdGanador()),
                FormatoMensaje.limpiarTexto(resultado.getNombreGanador()),
                FormatoMensaje.limpiarTexto(resultado.getMotivo()));
    }

    public ResultadoPartida interpretarFin(String linea) throws ExcepcionMensajeProtocolo {
        String[] campos = FormatoMensaje.separarCampos(linea, TipoMensaje.FIN, 4);
        return ResultadoPartida.victoria(
                FormatoMensaje.leerOpcional(campos[1]),
                FormatoMensaje.leerOpcional(campos[2]),
                FormatoMensaje.leerOpcional(campos[3]));
    }

    private String unirCampos(TipoMensaje tipo, String... campos) {
        return tipo.name() + FormatoMensaje.SEPARADOR_CAMPOS + String.join(FormatoMensaje.SEPARADOR_CAMPOS, campos);
    }

    private long leerMarcaTiempo(String linea, TipoMensaje tipo) throws ExcepcionMensajeProtocolo {
        String[] campos = FormatoMensaje.separarCampos(linea, tipo, 2);
        return FormatoMensaje.leerLargo(campos[1], "marca de tiempo");
    }
}
