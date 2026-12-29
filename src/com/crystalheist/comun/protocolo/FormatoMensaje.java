package com.crystalheist.comun.protocolo;

import com.crystalheist.comun.excepciones.ExcepcionMensajeProtocolo;
import com.crystalheist.comun.modelo.TipoCelda;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Reglas comunes para escribir y leer los campos de una linea:
 * | separa los campos, ; los elementos de una lista y , los datos de cada elemento.
 */
final class FormatoMensaje {

    static final String SEPARADOR_CAMPOS = "|";
    static final String SEPARADOR_ELEMENTOS = ";";
    static final String SEPARADOR_DATOS = ",";

    private static final int MAXIMO_DECIMALES = 340;

    private FormatoMensaje() {
    }

    /**
     * Quita del texto los caracteres que romperian el mensaje. Un null queda como texto vacio.
     */
    static String limpiarTexto(String texto) {
        if (texto == null) {
            return "";
        }
        // La coma pasa a punto para que un "5,0 s" se siga leyendo bien.
        return texto.replace('\n', ' ')
                .replace('\r', ' ')
                .replace('|', ' ')
                .replace(';', ' ')
                .replace(',', '.')
                .trim();
    }

    /**
     * Escribe el numero con todos sus decimales, sin redondear.
     */
    static String escribirDecimal(double valor) {
        // Con Locale.US el punto decimal es el mismo aunque cada PC este en otro idioma.
        DecimalFormat formato = new DecimalFormat("0.0", DecimalFormatSymbols.getInstance(Locale.US));
        formato.setMaximumFractionDigits(MAXIMO_DECIMALES);
        return formato.format(valor);
    }

    static String escribirBooleano(boolean valor) {
        return valor ? "1" : "0";
    }

    /**
     * @throws ExcepcionMensajeProtocolo si la linea esta vacia, tiene saltos de linea o su tipo no existe.
     */
    static TipoMensaje leerTipo(String linea) throws ExcepcionMensajeProtocolo {
        if (linea == null || linea.trim().isEmpty()) {
            throw new ExcepcionMensajeProtocolo("Se recibio una linea vacia.");
        }
        if (linea.indexOf('\n') >= 0 || linea.indexOf('\r') >= 0) {
            throw new ExcepcionMensajeProtocolo("El mensaje debe venir en una sola linea.");
        }
        return leerEnum(TipoMensaje.class, linea.split("\\|", -1)[0], "tipo de mensaje");
    }

    /**
     * Separa la linea en campos, con el tipo en la posicion 0.
     *
     * @throws ExcepcionMensajeProtocolo si el mensaje es de otro tipo o no trae los campos esperados.
     */
    static String[] separarCampos(String linea, TipoMensaje esperado, int cantidad) throws ExcepcionMensajeProtocolo {
        TipoMensaje tipo = leerTipo(linea);
        if (tipo != esperado) {
            throw new ExcepcionMensajeProtocolo("Se esperaba " + esperado + " y llego " + tipo + ".");
        }
        // El -1 conserva los campos vacios del final, como una lista sin elementos.
        String[] campos = linea.split("\\|", -1);
        if (campos.length != cantidad) {
            throw new ExcepcionMensajeProtocolo(
                    esperado + " debe traer " + cantidad + " campos y trae " + campos.length + ".");
        }
        return campos;
    }

    static String[] separarElementos(String lista) {
        if (lista.isEmpty()) {
            return new String[0];
        }
        return lista.split(SEPARADOR_ELEMENTOS, -1);
    }

    static String[] separarDatos(String elemento, int cantidad, String nombre) throws ExcepcionMensajeProtocolo {
        String[] datos = elemento.split(SEPARADOR_DATOS, -1);
        if (datos.length != cantidad) {
            throw new ExcepcionMensajeProtocolo(
                    "Cada " + nombre + " debe traer " + cantidad + " datos y trae " + datos.length + ".");
        }
        return datos;
    }

    static String leerObligatorio(String texto, String campo) throws ExcepcionMensajeProtocolo {
        if (texto.trim().isEmpty()) {
            throw new ExcepcionMensajeProtocolo("Falta el campo " + campo + ".");
        }
        return texto;
    }

    /**
     * @return el texto, o null si el campo vino vacio.
     */
    static String leerOpcional(String texto) {
        return texto.isEmpty() ? null : texto;
    }

    static int leerEntero(String texto, String campo) throws ExcepcionMensajeProtocolo {
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new ExcepcionMensajeProtocolo("Numero invalido en " + campo + ": '" + texto + "'.", e);
        }
    }

    static long leerLargo(String texto, String campo) throws ExcepcionMensajeProtocolo {
        try {
            return Long.parseLong(texto);
        } catch (NumberFormatException e) {
            throw new ExcepcionMensajeProtocolo("Numero invalido en " + campo + ": '" + texto + "'.", e);
        }
    }

    static double leerDecimal(String texto, String campo) throws ExcepcionMensajeProtocolo {
        // parseDouble tambien acepta cosas como "NaN" o "1d", que aqui serian un mensaje corrupto.
        if (!texto.matches("-?[0-9]+(\\.[0-9]+)?")) {
            throw new ExcepcionMensajeProtocolo("Numero invalido en " + campo + ": '" + texto + "'.");
        }
        double valor = Double.parseDouble(texto);
        if (Double.isInfinite(valor)) {
            throw new ExcepcionMensajeProtocolo("Numero demasiado grande en " + campo + ".");
        }
        return valor;
    }

    static boolean leerBooleano(String texto, String campo) throws ExcepcionMensajeProtocolo {
        if (texto.equals("1")) {
            return true;
        }
        if (texto.equals("0")) {
            return false;
        }
        throw new ExcepcionMensajeProtocolo("Se esperaba 1 o 0 en " + campo + ": '" + texto + "'.");
    }

    static <T extends Enum<T>> T leerEnum(Class<T> tipo, String texto, String campo) throws ExcepcionMensajeProtocolo {
        try {
            return Enum.valueOf(tipo, texto);
        } catch (IllegalArgumentException e) {
            throw new ExcepcionMensajeProtocolo("Valor desconocido en " + campo + ": '" + texto + "'.", e);
        }
    }

    /**
     * Revisa que el mapa traiga una letra conocida por cada celda.
     */
    static String leerCeldas(String celdas, int filas, int columnas) throws ExcepcionMensajeProtocolo {
        if (filas <= 0 || columnas <= 0 || celdas.length() != (long) filas * columnas) {
            throw new ExcepcionMensajeProtocolo(
                    "El mapa trae " + celdas.length() + " celdas y deberia ser de " + filas + "x" + columnas + ".");
        }
        for (int i = 0; i < celdas.length(); i++) {
            if (!TipoCelda.esCodigoValido(celdas.charAt(i))) {
                throw new ExcepcionMensajeProtocolo("Celda desconocida en el mapa: '" + celdas.charAt(i) + "'.");
            }
        }
        return celdas;
    }
}
