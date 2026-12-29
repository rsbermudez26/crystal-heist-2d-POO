package com.crystalheist.comun.protocolo;

import com.crystalheist.comun.excepciones.ExcepcionMensajeProtocolo;
import com.crystalheist.comun.modelo.ClaseHeroe;
import com.crystalheist.comun.modelo.Direccion;
import com.crystalheist.comun.modelo.FaseJuego;
import com.crystalheist.comun.modelo.InstantaneaMundo;
import com.crystalheist.comun.modelo.ModoGuardia;
import com.crystalheist.comun.modelo.ResultadoPartida;
import com.crystalheist.comun.modelo.TipoConsumible;
import com.crystalheist.comun.modelo.TipoModoJuego;

import java.util.ArrayList;
import java.util.List;

/**
 * Traduce el mensaje ESTADO, que lleva la partida completa en cada tick.
 * Esta aparte del adaptador porque es, por mucho, el mensaje mas largo.
 */
class TraductorInstantanea {

    private static final int CAMPOS_ESTADO = 16;
    private static final int DATOS_RESULTADO = 4;
    private static final int DATOS_HEROE = 20;
    private static final int DATOS_GUARDIA = 4;
    private static final int DATOS_CRISTAL = 3;
    private static final int DATOS_PROYECTIL = 5;
    private static final int DATOS_TRAMPA = 4;
    private static final int DATOS_CONSUMIBLE = 4;

    String serializar(InstantaneaMundo mundo) {
        return String.join(FormatoMensaje.SEPARADOR_CAMPOS,
                TipoMensaje.ESTADO.name(),
                String.valueOf(mundo.getTick()),
                mundo.getTipoModo().name(),
                mundo.getFase().name(),
                FormatoMensaje.escribirDecimal(mundo.getCuentaRegresivaSeg()),
                FormatoMensaje.limpiarTexto(mundo.getIdLiderCuenta()),
                escribirResultado(mundo.getResultado()),
                String.valueOf(mundo.getFilas()),
                String.valueOf(mundo.getColumnas()),
                mundo.getCeldasSerializadas(),
                escribirHeroes(mundo.getHeroes()),
                escribirGuardias(mundo.getGuardias()),
                escribirCristales(mundo.getCristales()),
                escribirProyectiles(mundo.getProyectiles()),
                escribirTrampas(mundo.getTrampas()),
                escribirConsumibles(mundo.getConsumibles()));
    }

    InstantaneaMundo interpretar(String linea) throws ExcepcionMensajeProtocolo {
        String[] campos = FormatoMensaje.separarCampos(linea, TipoMensaje.ESTADO, CAMPOS_ESTADO);
        int filas = FormatoMensaje.leerEntero(campos[7], "filas");
        int columnas = FormatoMensaje.leerEntero(campos[8], "columnas");
        return new InstantaneaMundo(
                FormatoMensaje.leerLargo(campos[1], "tick"),
                FormatoMensaje.leerEnum(TipoModoJuego.class, campos[2], "modo de juego"),
                FormatoMensaje.leerEnum(FaseJuego.class, campos[3], "fase"),
                FormatoMensaje.leerDecimal(campos[4], "cuenta regresiva"),
                FormatoMensaje.leerOpcional(campos[5]),
                leerResultado(campos[6]),
                filas,
                columnas,
                FormatoMensaje.leerCeldas(campos[9], filas, columnas),
                leerHeroes(campos[10]),
                leerGuardias(campos[11]),
                leerCristales(campos[12]),
                leerProyectiles(campos[13]),
                leerTrampas(campos[14]),
                leerConsumibles(campos[15]));
    }

    private String unirDatos(String... datos) {
        return String.join(FormatoMensaje.SEPARADOR_DATOS, datos);
    }

    private String unirElementos(List<String> elementos) {
        return String.join(FormatoMensaje.SEPARADOR_ELEMENTOS, elementos);
    }

    private String escribirResultado(ResultadoPartida resultado) {
        return unirDatos(
                FormatoMensaje.escribirBooleano(resultado.estaFinalizada()),
                FormatoMensaje.limpiarTexto(resultado.getIdGanador()),
                FormatoMensaje.limpiarTexto(resultado.getNombreGanador()),
                FormatoMensaje.limpiarTexto(resultado.getMotivo()));
    }

    private ResultadoPartida leerResultado(String campo) throws ExcepcionMensajeProtocolo {
        String[] datos = FormatoMensaje.separarDatos(campo, DATOS_RESULTADO, "resultado");
        if (!FormatoMensaje.leerBooleano(datos[0], "partida finalizada")) {
            return ResultadoPartida.enProgreso();
        }
        return ResultadoPartida.victoria(
                FormatoMensaje.leerOpcional(datos[1]),
                FormatoMensaje.leerOpcional(datos[2]),
                FormatoMensaje.leerOpcional(datos[3]));
    }

    private String escribirHeroes(List<InstantaneaMundo.InfoHeroe> heroes) {
        List<String> elementos = new ArrayList<>();
        for (InstantaneaMundo.InfoHeroe heroe : heroes) {
            elementos.add(unirDatos(
                    FormatoMensaje.limpiarTexto(heroe.getId()),
                    FormatoMensaje.limpiarTexto(heroe.getNombre()),
                    String.valueOf(heroe.getIndiceJugador()),
                    heroe.getClase().name(),
                    FormatoMensaje.escribirDecimal(heroe.getX()),
                    FormatoMensaje.escribirDecimal(heroe.getY()),
                    heroe.getOrientacion().name(),
                    String.valueOf(heroe.getHp()),
                    String.valueOf(heroe.getHpMaximo()),
                    String.valueOf(heroe.getCristalesLlevados()),
                    String.valueOf(heroe.getCristalesDepositados()),
                    FormatoMensaje.escribirDecimal(heroe.getRadioBrillo()),
                    FormatoMensaje.escribirDecimal(heroe.getEnfriamientoEspecial()),
                    FormatoMensaje.escribirDecimal(heroe.getEnfriamientoEspecialMaximo()),
                    FormatoMensaje.escribirDecimal(heroe.getTiempoReaparicion()),
                    FormatoMensaje.escribirBooleano(heroe.estaVivo()),
                    FormatoMensaje.escribirBooleano(heroe.tieneEscudoActivo()),
                    FormatoMensaje.escribirBooleano(heroe.tieneVelocidadAumentada()),
                    FormatoMensaje.escribirBooleano(heroe.tieneSupercargaActiva()),
                    FormatoMensaje.escribirBooleano(heroe.tieneCamuflajeActivo())));
        }
        return unirElementos(elementos);
    }

    private List<InstantaneaMundo.InfoHeroe> leerHeroes(String campo) throws ExcepcionMensajeProtocolo {
        List<InstantaneaMundo.InfoHeroe> heroes = new ArrayList<>();
        for (String elemento : FormatoMensaje.separarElementos(campo)) {
            String[] datos = FormatoMensaje.separarDatos(elemento, DATOS_HEROE, "heroe");
            heroes.add(new InstantaneaMundo.InfoHeroe(
                    FormatoMensaje.leerObligatorio(datos[0], "id del heroe"),
                    datos[1],
                    FormatoMensaje.leerEntero(datos[2], "indice del jugador"),
                    FormatoMensaje.leerEnum(ClaseHeroe.class, datos[3], "clase de heroe"),
                    FormatoMensaje.leerDecimal(datos[4], "x del heroe"),
                    FormatoMensaje.leerDecimal(datos[5], "y del heroe"),
                    FormatoMensaje.leerEnum(Direccion.class, datos[6], "orientacion"),
                    FormatoMensaje.leerEntero(datos[7], "HP"),
                    FormatoMensaje.leerEntero(datos[8], "HP maximo"),
                    FormatoMensaje.leerEntero(datos[9], "cristales llevados"),
                    FormatoMensaje.leerEntero(datos[10], "cristales depositados"),
                    FormatoMensaje.leerDecimal(datos[11], "radio de brillo"),
                    FormatoMensaje.leerDecimal(datos[12], "recarga especial"),
                    FormatoMensaje.leerDecimal(datos[13], "recarga especial maxima"),
                    FormatoMensaje.leerDecimal(datos[14], "tiempo de reaparicion"),
                    FormatoMensaje.leerBooleano(datos[15], "heroe vivo"),
                    FormatoMensaje.leerBooleano(datos[16], "escudo"),
                    FormatoMensaje.leerBooleano(datos[17], "velocidad aumentada"),
                    FormatoMensaje.leerBooleano(datos[18], "supercarga"),
                    FormatoMensaje.leerBooleano(datos[19], "camuflaje")));
        }
        return heroes;
    }

    private String escribirGuardias(List<InstantaneaMundo.InfoGuardia> guardias) {
        List<String> elementos = new ArrayList<>();
        for (InstantaneaMundo.InfoGuardia guardia : guardias) {
            elementos.add(unirDatos(
                    FormatoMensaje.limpiarTexto(guardia.getId()),
                    FormatoMensaje.escribirDecimal(guardia.getX()),
                    FormatoMensaje.escribirDecimal(guardia.getY()),
                    guardia.getModo().name()));
        }
        return unirElementos(elementos);
    }

    private List<InstantaneaMundo.InfoGuardia> leerGuardias(String campo) throws ExcepcionMensajeProtocolo {
        List<InstantaneaMundo.InfoGuardia> guardias = new ArrayList<>();
        for (String elemento : FormatoMensaje.separarElementos(campo)) {
            String[] datos = FormatoMensaje.separarDatos(elemento, DATOS_GUARDIA, "guardia");
            guardias.add(new InstantaneaMundo.InfoGuardia(
                    FormatoMensaje.leerObligatorio(datos[0], "id del guardia"),
                    FormatoMensaje.leerDecimal(datos[1], "x del guardia"),
                    FormatoMensaje.leerDecimal(datos[2], "y del guardia"),
                    FormatoMensaje.leerEnum(ModoGuardia.class, datos[3], "modo del guardia")));
        }
        return guardias;
    }

    private String escribirCristales(List<InstantaneaMundo.InfoCristal> cristales) {
        List<String> elementos = new ArrayList<>();
        for (InstantaneaMundo.InfoCristal cristal : cristales) {
            elementos.add(unirDatos(
                    FormatoMensaje.limpiarTexto(cristal.getId()),
                    FormatoMensaje.escribirDecimal(cristal.getX()),
                    FormatoMensaje.escribirDecimal(cristal.getY())));
        }
        return unirElementos(elementos);
    }

    private List<InstantaneaMundo.InfoCristal> leerCristales(String campo) throws ExcepcionMensajeProtocolo {
        List<InstantaneaMundo.InfoCristal> cristales = new ArrayList<>();
        for (String elemento : FormatoMensaje.separarElementos(campo)) {
            String[] datos = FormatoMensaje.separarDatos(elemento, DATOS_CRISTAL, "cristal");
            cristales.add(new InstantaneaMundo.InfoCristal(
                    FormatoMensaje.leerObligatorio(datos[0], "id del cristal"),
                    FormatoMensaje.leerDecimal(datos[1], "x del cristal"),
                    FormatoMensaje.leerDecimal(datos[2], "y del cristal")));
        }
        return cristales;
    }

    private String escribirProyectiles(List<InstantaneaMundo.InfoProyectil> proyectiles) {
        List<String> elementos = new ArrayList<>();
        for (InstantaneaMundo.InfoProyectil proyectil : proyectiles) {
            elementos.add(unirDatos(
                    FormatoMensaje.limpiarTexto(proyectil.getId()),
                    FormatoMensaje.limpiarTexto(proyectil.getIdPropietario()),
                    FormatoMensaje.escribirDecimal(proyectil.getX()),
                    FormatoMensaje.escribirDecimal(proyectil.getY()),
                    FormatoMensaje.escribirBooleano(proyectil.esPerforante())));
        }
        return unirElementos(elementos);
    }

    private List<InstantaneaMundo.InfoProyectil> leerProyectiles(String campo) throws ExcepcionMensajeProtocolo {
        List<InstantaneaMundo.InfoProyectil> proyectiles = new ArrayList<>();
        for (String elemento : FormatoMensaje.separarElementos(campo)) {
            String[] datos = FormatoMensaje.separarDatos(elemento, DATOS_PROYECTIL, "proyectil");
            proyectiles.add(new InstantaneaMundo.InfoProyectil(
                    FormatoMensaje.leerObligatorio(datos[0], "id del proyectil"),
                    FormatoMensaje.leerObligatorio(datos[1], "dueno del proyectil"),
                    FormatoMensaje.leerDecimal(datos[2], "x del proyectil"),
                    FormatoMensaje.leerDecimal(datos[3], "y del proyectil"),
                    FormatoMensaje.leerBooleano(datos[4], "proyectil perforante")));
        }
        return proyectiles;
    }

    private String escribirTrampas(List<InstantaneaMundo.InfoTrampa> trampas) {
        List<String> elementos = new ArrayList<>();
        for (InstantaneaMundo.InfoTrampa trampa : trampas) {
            elementos.add(unirDatos(
                    FormatoMensaje.limpiarTexto(trampa.getId()),
                    FormatoMensaje.limpiarTexto(trampa.getIdPropietario()),
                    FormatoMensaje.escribirDecimal(trampa.getX()),
                    FormatoMensaje.escribirDecimal(trampa.getY())));
        }
        return unirElementos(elementos);
    }

    private List<InstantaneaMundo.InfoTrampa> leerTrampas(String campo) throws ExcepcionMensajeProtocolo {
        List<InstantaneaMundo.InfoTrampa> trampas = new ArrayList<>();
        for (String elemento : FormatoMensaje.separarElementos(campo)) {
            String[] datos = FormatoMensaje.separarDatos(elemento, DATOS_TRAMPA, "trampa");
            trampas.add(new InstantaneaMundo.InfoTrampa(
                    FormatoMensaje.leerObligatorio(datos[0], "id de la trampa"),
                    FormatoMensaje.leerObligatorio(datos[1], "dueno de la trampa"),
                    FormatoMensaje.leerDecimal(datos[2], "x de la trampa"),
                    FormatoMensaje.leerDecimal(datos[3], "y de la trampa")));
        }
        return trampas;
    }

    private String escribirConsumibles(List<InstantaneaMundo.InfoConsumible> consumibles) {
        List<String> elementos = new ArrayList<>();
        for (InstantaneaMundo.InfoConsumible consumible : consumibles) {
            elementos.add(unirDatos(
                    FormatoMensaje.limpiarTexto(consumible.getId()),
                    consumible.getTipo().name(),
                    FormatoMensaje.escribirDecimal(consumible.getX()),
                    FormatoMensaje.escribirDecimal(consumible.getY())));
        }
        return unirElementos(elementos);
    }

    private List<InstantaneaMundo.InfoConsumible> leerConsumibles(String campo) throws ExcepcionMensajeProtocolo {
        List<InstantaneaMundo.InfoConsumible> consumibles = new ArrayList<>();
        for (String elemento : FormatoMensaje.separarElementos(campo)) {
            String[] datos = FormatoMensaje.separarDatos(elemento, DATOS_CONSUMIBLE, "consumible");
            consumibles.add(new InstantaneaMundo.InfoConsumible(
                    FormatoMensaje.leerObligatorio(datos[0], "id del consumible"),
                    FormatoMensaje.leerEnum(TipoConsumible.class, datos[1], "tipo de consumible"),
                    FormatoMensaje.leerDecimal(datos[2], "x del consumible"),
                    FormatoMensaje.leerDecimal(datos[3], "y del consumible")));
        }
        return consumibles;
    }
}
