package com.crystalheist.servidor.modos;

import com.crystalheist.comun.configuracion.ConfiguracionJuego;
import com.crystalheist.comun.modelo.ResultadoPartida;
import com.crystalheist.comun.modelo.TipoModoJuego;
import com.crystalheist.servidor.entidades.Heroe;

import java.util.Collection;

/**
 * Modo competitivo: gana quien deposita los cristales de la meta
 * y mantiene la ventaja durante la cuenta regresiva.
 */
public class ModoExtraccion implements ModoJuego {

    private final int metaCristales;
    private final double duracionCuentaRegresivaSeg;

    private String idLiderCuentaRegresiva;
    private double tiempoCuentaRegresivaSeg;

    public ModoExtraccion() {
        this(ConfiguracionJuego.obtenerInstancia().getMetaCristalesExtraccion(),
                ConfiguracionJuego.obtenerInstancia().getCuentaRegresivaFinalSeg());
    }

    public ModoExtraccion(int metaCristales, double duracionCuentaRegresivaSeg) {
        this.metaCristales = Math.max(1, metaCristales);
        this.duracionCuentaRegresivaSeg = Math.max(0.0, duracionCuentaRegresivaSeg);
        this.idLiderCuentaRegresiva = null;
        this.tiempoCuentaRegresivaSeg = 0.0;
    }

    public int getMetaCristales() {
        return metaCristales;
    }

    @Override
    public TipoModoJuego getTipo() {
        return TipoModoJuego.EXTRACCION;
    }

    @Override
    public String getIdLiderCuentaRegresiva() {
        return idLiderCuentaRegresiva;
    }

    @Override
    public double getTiempoCuentaRegresivaSeg() {
        return tiempoCuentaRegresivaSeg;
    }

    @Override
    public ResultadoPartida evaluar(Collection<Heroe> heroes, double dt) {
        Heroe lider = buscarLiderMeta(heroes);

        if (lider == null) {
            idLiderCuentaRegresiva = null;
            tiempoCuentaRegresivaSeg = 0.0;
            return ResultadoPartida.enProgreso();
        }

        if (!lider.getId().equals(idLiderCuentaRegresiva)) {
            idLiderCuentaRegresiva = lider.getId();
            tiempoCuentaRegresivaSeg = duracionCuentaRegresivaSeg;
        } else {
            tiempoCuentaRegresivaSeg = Math.max(0.0, tiempoCuentaRegresivaSeg - Math.max(0.0, dt));
        }

        if (tiempoCuentaRegresivaSeg <= 0.0) {
            String motivo = String.format(
                    "%s extrajo %d cristales y completo la cuenta regresiva.",
                    lider.getNombreJugador(),
                    lider.getCristalesDepositados());
            return ResultadoPartida.victoria(lider.getId(), lider.getNombreJugador(), motivo);
        }

        return ResultadoPartida.enProgreso();
    }

    /**
     * Busca al heroe con mas cristales entre los que llegaron a la meta. Si hay empate,
     * conserva el liderato quien ya tenia la cuenta regresiva.
     *
     * @return el lider, o null si nadie ha llegado.
     */
    private Heroe buscarLiderMeta(Collection<Heroe> heroes) {
        Heroe lider = null;
        for (Heroe heroe : heroes) {
            if (heroe.getId().equals(idLiderCuentaRegresiva) && heroe.getCristalesDepositados() >= metaCristales) {
                lider = heroe;
            }
        }
        for (Heroe heroe : heroes) {
            if (heroe.getCristalesDepositados() < metaCristales) {
                continue;
            }
            if (lider == null || heroe.getCristalesDepositados() > lider.getCristalesDepositados()) {
                lider = heroe;
            }
        }
        return lider;
    }
}
