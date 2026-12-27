package com.crystalheist.servidor.modificadores;

/**
 * Contrato de estadisticas dinamicas de un heroe.
 * Permite apilar modificadores temporales mediante el patron Decorator
 * sin alterar la clase Heroe (principio Abierto/Cerrado).
 */
public interface EstadisticasHeroe {

    double getMultiplicadorVelocidad();

    double getMultiplicadorBrillo();

    double getMultiplicadorEnfriamiento();

    boolean tieneEscudoActivo();

    void actualizar(double dt);

    EstadisticasHeroe desenvolverExpirados();
}
