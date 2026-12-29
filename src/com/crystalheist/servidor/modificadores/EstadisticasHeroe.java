package com.crystalheist.servidor.modificadores;

/**
 * Valores de un heroe que pueden cambiar por un tiempo.
 * Es el componente comun del patron Decorator.
 */
public interface EstadisticasHeroe {

    double getMultiplicadorVelocidad();

    double getMultiplicadorBrillo();

    double getMultiplicadorEnfriamiento();

    boolean tieneEscudoActivo();

    /**
     * Descuenta el tiempo de los modificadores activos.
     *
     * @param dt segundos transcurridos.
     */
    void actualizar(double dt);

    /**
     * @return las estadisticas sin los modificadores que ya vencieron.
     */
    EstadisticasHeroe desenvolverExpirados();
}
