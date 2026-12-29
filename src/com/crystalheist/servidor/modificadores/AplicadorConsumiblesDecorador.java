package com.crystalheist.servidor.modificadores;

import com.crystalheist.comun.configuracion.ConfiguracionJuego;
import com.crystalheist.comun.modelo.TipoConsumible;
import com.crystalheist.servidor.entidades.Heroe;
import com.crystalheist.servidor.nucleo.AplicadorConsumibles;

/**
 * Aplica cada consumible al heroe: la pocion cura al instante
 * y los demas lo envuelven con su decorador.
 */
public class AplicadorConsumiblesDecorador implements AplicadorConsumibles {

    @Override
    public void aplicar(Heroe heroe, TipoConsumible tipo) {
        if (heroe == null || tipo == null) {
            return;
        }
        ConfiguracionJuego cfg = ConfiguracionJuego.obtenerInstancia();
        switch (tipo) {
            case POCION_SALUD:
                int curacion = (int) Math.round(heroe.getHpMaximo() * cfg.getFraccionCuracionPocion());
                heroe.curar(curacion);
                break;
            case PROPULSOR_VELOCIDAD:
                heroe.aplicarDecorador(new DecoradorVelocidad(
                        heroe.getEstadisticas(),
                        cfg.getMultiplicadorVelocidadPropulsor(),
                        cfg.getDuracionPropulsorSeg()));
                break;
            case SUPERCARGADOR:
                heroe.aplicarDecorador(new DecoradorSupercarga(
                        heroe.getEstadisticas(),
                        cfg.getDuracionSupercargadorSeg()));
                break;
            case CAMUFLAJE:
                heroe.aplicarDecorador(new DecoradorCamuflaje(
                        heroe.getEstadisticas(),
                        cfg.getDuracionCamuflajeSeg()));
                break;
            default:
                break;
        }
    }
}
