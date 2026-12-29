package com.crystalheist.servidor.nucleo;

import com.crystalheist.comun.configuracion.ConfiguracionJuego;
import com.crystalheist.comun.configuracion.RegistroJuego;
import com.crystalheist.comun.excepciones.ExcepcionAccionInvalida;
import com.crystalheist.comun.excepciones.ExcepcionSalaLlena;
import com.crystalheist.comun.modelo.ClaseHeroe;
import com.crystalheist.comun.modelo.Direccion;
import com.crystalheist.comun.modelo.FaseJuego;
import com.crystalheist.comun.modelo.InstantaneaMundo;
import com.crystalheist.comun.modelo.PosicionGrilla;
import com.crystalheist.comun.modelo.ResultadoPartida;
import com.crystalheist.comun.modelo.TipoCelda;
import com.crystalheist.servidor.entidades.Consumible;
import com.crystalheist.servidor.entidades.Cristal;
import com.crystalheist.servidor.entidades.Heroe;
import com.crystalheist.servidor.entidades.Proyectil;
import com.crystalheist.servidor.entidades.Trampa;
import com.crystalheist.servidor.fabricas.FabricaConsumibles;
import com.crystalheist.servidor.fabricas.FabricaHeroes;
import com.crystalheist.servidor.modificadores.AplicadorConsumiblesDecorador;
import com.crystalheist.servidor.modificadores.EstadisticasHeroe;
import com.crystalheist.servidor.modos.ModoExtraccion;
import com.crystalheist.servidor.modos.ModoJuego;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Simula la partida en el servidor. En cada tick ejecuta los comandos recibidos,
 * mueve las entidades, resuelve los choques y revisa si alguien gano.
 */
public class MotorJuego implements AccionesEntorno {

    private static final String ORIGEN_LOG = "MotorJuego";
    private static final double DT_MAXIMO_SEG = 0.05;
    private static final double ALCANCE_EMBESTIDA = 0.14;

    private final MapaLaberinto mapa;
    private final ModoJuego modoJuego;
    private final ConfiguracionJuego cfg;
    private final RegistroJuego log;
    private final Random aleatorio;

    private final Map<String, Heroe> heroes;
    private final Map<String, Direccion> direccionesMovimiento;
    private final List<Proyectil> proyectiles;
    private final List<Trampa> trampas;
    private final List<Cristal> cristales;
    private final List<Consumible> consumibles;
    private final BlockingQueue<ComandoJugador> colaComandos;

    private ControladorGuardias controladorGuardias;
    private AplicadorConsumibles aplicadorConsumibles;
    private FaseJuego fase;
    private ResultadoPartida resultado;
    private long tickActual;
    private long contadorIds;
    private double temporizadorCristal;
    private List<InstantaneaMundo.InfoGuardia> ultimosGuardias;

    public MotorJuego() {
        this(MapaLaberinto.crearMapaPorDefecto(), new ModoExtraccion());
    }

    public MotorJuego(MapaLaberinto mapa, ModoJuego modoJuego) {
        this.mapa = mapa;
        this.modoJuego = modoJuego;
        this.cfg = ConfiguracionJuego.obtenerInstancia();
        this.log = RegistroJuego.obtenerInstancia();
        this.aleatorio = new Random();

        this.heroes = new LinkedHashMap<>();
        this.direccionesMovimiento = new HashMap<>();
        this.proyectiles = new ArrayList<>();
        this.trampas = new ArrayList<>();
        this.cristales = new ArrayList<>();
        this.consumibles = new ArrayList<>();
        this.colaComandos = new LinkedBlockingQueue<>();

        this.controladorGuardias = new ControladorSinGuardias();
        this.aplicadorConsumibles = new AplicadorConsumiblesDecorador();
        this.fase = FaseJuego.SALA_ESPERA;
        this.resultado = ResultadoPartida.enProgreso();
        this.tickActual = 0L;
        this.contadorIds = 0L;
        this.temporizadorCristal = 0.0;
        this.ultimosGuardias = new ArrayList<>();
    }

    public void setControladorGuardias(ControladorGuardias controladorGuardias) {
        if (controladorGuardias != null) {
            this.controladorGuardias = controladorGuardias;
        }
    }

    public void setAplicadorConsumibles(AplicadorConsumibles aplicadorConsumibles) {
        if (aplicadorConsumibles != null) {
            this.aplicadorConsumibles = aplicadorConsumibles;
        }
    }

    public MapaLaberinto getMapa() {
        return mapa;
    }

    public FaseJuego getFase() {
        return fase;
    }

    public ResultadoPartida getResultado() {
        return resultado;
    }

    public Collection<Heroe> getHeroes() {
        return Collections.unmodifiableCollection(heroes.values());
    }

    public Heroe getHeroe(String idJugador) {
        return heroes.get(idJugador);
    }

    /**
     * Registra un jugador en la sala y le asigna el primer puesto libre
     * (spawn y Zona de Escape). La partida arranca al completarse la sala.
     *
     * @return el heroe creado para el jugador.
     * @throws ExcepcionSalaLlena si no hay cupo, la partida ya comenzo o el id ya esta en uso.
     * @throws IllegalArgumentException si el id o el nombre vienen vacios.
     */
    public synchronized Heroe registrarJugador(String idJugador, String nombreJugador, ClaseHeroe claseHeroe)
            throws ExcepcionSalaLlena {
        if (estaVacio(idJugador)) {
            throw new IllegalArgumentException("El id del jugador no puede estar vacio.");
        }
        if (estaVacio(nombreJugador)) {
            throw new IllegalArgumentException("El nombre del jugador no puede estar vacio.");
        }
        if (heroes.size() >= cfg.getJugadoresRequeridos()) {
            throw new ExcepcionSalaLlena("La sala ya esta llena (maximo 3 jugadores).");
        }
        if (fase != FaseJuego.SALA_ESPERA) {
            throw new ExcepcionSalaLlena("La partida ya comenzo, no se admiten mas jugadores.");
        }
        if (heroes.containsKey(idJugador)) {
            throw new ExcepcionSalaLlena("El jugador " + idJugador + " ya esta en la sala.");
        }
        int indice = buscarPrimerIndiceLibre();
        PosicionGrilla puntoInicio = mapa.getPuntoInicio(indice);
        FabricaHeroes fabrica = FabricaHeroes.obtenerFabrica(claseHeroe);
        Heroe heroe = fabrica.crearHeroe(idJugador, nombreJugador, indice, puntoInicio);
        heroes.put(idJugador, heroe);
        direccionesMovimiento.put(idJugador, Direccion.NINGUNA);

        log.info(ORIGEN_LOG, String.format("Jugador registrado: %s (%s) como %s en %s",
                nombreJugador, idJugador, claseHeroe.getNombreVisible(), puntoInicio));

        if (heroes.size() == cfg.getJugadoresRequeridos() && fase == FaseJuego.SALA_ESPERA) {
            iniciarPartida();
        }
        return heroe;
    }

    /**
     * Saca a un jugador de la partida y deja en el suelo los cristales que llevaba.
     */
    public synchronized void removerJugador(String idJugador) {
        Heroe eliminado = heroes.remove(idJugador);
        direccionesMovimiento.remove(idJugador);
        if (eliminado != null) {
            int derramados = eliminado.derramarCristales();
            derramarCristalesEnMapa(eliminado.getCeldaActual(), derramados);
            log.info(ORIGEN_LOG, "Jugador desconectado: " + idJugador);
        }
    }

    public synchronized void iniciarPartida() {
        fase = FaseJuego.EN_CURSO;
        temporizadorCristal = 0.5;
        generarCristalCercaDelNucleo();
        generarCristalCercaDelNucleo();
        log.info(ORIGEN_LOG, "Partida iniciada en modo " + modoJuego.getTipo());
    }

    /**
     * Guarda el comando para el proximo tick. Lo pueden llamar varios hilos a la vez.
     */
    public void encolarComando(ComandoJugador comando) {
        if (comando != null) {
            colaComandos.offer(comando);
        }
    }

    void actualizarDireccionMovimiento(String idJugador, Direccion direccion) throws ExcepcionAccionInvalida {
        Heroe heroe = exigirHeroe(idJugador);
        if (!heroe.estaVivo()) {
            throw new ExcepcionAccionInvalida("No puedes moverte mientras estas incapacitado.");
        }
        direccionesMovimiento.put(idJugador, direccion);
    }

    void ejecutarDisparoPrimario(String idJugador, Direccion direccion) throws ExcepcionAccionInvalida {
        Heroe heroe = exigirHeroe(idJugador);
        heroe.intentarDisparoPrimario(this, direccion);
    }

    void ejecutarHabilidadEspecial(String idJugador, Direccion direccion) throws ExcepcionAccionInvalida {
        Heroe heroe = exigirHeroe(idJugador);
        heroe.intentarUsarEspecial(this, direccion);
    }

    private boolean estaVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    private int buscarPrimerIndiceLibre() {
        boolean[] ocupados = new boolean[cfg.getJugadoresRequeridos()];
        for (Heroe heroe : heroes.values()) {
            ocupados[heroe.getIndiceJugador()] = true;
        }
        int indice = 0;
        while (ocupados[indice]) {
            indice++;
        }
        return indice;
    }

    private Heroe exigirHeroe(String idJugador) throws ExcepcionAccionInvalida {
        Heroe heroe = heroes.get(idJugador);
        if (heroe == null) {
            throw new ExcepcionAccionInvalida("Jugador no encontrado: " + idJugador);
        }
        return heroe;
    }

    @Override
    public void agregarProyectil(Proyectil proyectil) {
        if (proyectil != null) {
            proyectiles.add(proyectil);
        }
    }

    @Override
    public void agregarTrampa(Trampa trampa) {
        if (trampa != null) {
            trampas.add(trampa);
        }
    }

    @Override
    public boolean colocarMuroArtificial(PosicionGrilla celda) {
        return mapa.colocarMuroArtificial(celda);
    }

    /**
     * Indica si se puede levantar un muro en la celda sin tapar un punto de inicio,
     * un objeto del suelo ni dejar atrapado a un heroe o guardia.
     */
    @Override
    public boolean esCeldaLibreParaConstruir(PosicionGrilla celda) {
        if (celda == null || !mapa.esTransitable(celda)) {
            return false;
        }
        if (celda.equals(mapa.getPosicionNucleo())) {
            return false;
        }
        TipoCelda tipo = mapa.getCelda(celda.getFila(), celda.getColumna());
        return tipo == TipoCelda.PASILLO
                && !esPuntoInicio(celda)
                && !hayObjetoEnCelda(celda)
                && !hayPersonajeEnCelda(celda);
    }

    @Override
    public synchronized String siguienteId(String prefijo) {
        contadorIds++;
        return prefijo + contadorIds;
    }

    /**
     * Aplica danio que no viene de proyectiles ni trampas, como el golpe de un guardia.
     */
    public synchronized void aplicarDanioExterno(String idJugador, int cantidad) {
        Heroe heroe = heroes.get(idJugador);
        if (heroe != null) {
            aplicarDanioAHeroe(heroe, cantidad);
        }
    }

    /**
     * Avanza la partida un paso. Si el servidor se retrasa, el tiempo del paso se recorta
     * para que nada de un salto brusco; con un tiempo nulo o negativo la partida no avanza.
     *
     * @param dt segundos transcurridos desde el tick anterior.
     * @return el estado resultante, listo para enviarse a los clientes.
     */
    public synchronized InstantaneaMundo avanzarTick(double dt) {
        if (dt <= 0.0) {
            return construirInstantanea();
        }
        double dtTick = Math.min(dt, DT_MAXIMO_SEG);
        tickActual++;
        procesarColaComandos();

        if (fase == FaseJuego.EN_CURSO || fase == FaseJuego.CUENTA_REGRESIVA) {
            actualizarHeroes(dtTick);
            actualizarProyectiles(dtTick);
            actualizarTrampas(dtTick);
            actualizarNucleoEnergia(dtTick);
            ultimosGuardias = controladorGuardias.actualizar(mapa, heroes.values(), this, dtTick);
            evaluarCondicionVictoria(dtTick);
        }

        return construirInstantanea();
    }

    private void procesarColaComandos() {
        ComandoJugador comando;
        while ((comando = colaComandos.poll()) != null) {
            if (fase != FaseJuego.EN_CURSO && fase != FaseJuego.CUENTA_REGRESIVA) {
                continue;
            }
            try {
                comando.ejecutar(this);
            } catch (ExcepcionAccionInvalida e) {
                log.depurar(ORIGEN_LOG, "Comando rechazado (" + comando.getIdJugador() + "): " + e.getMessage());
            }
        }
    }

    private void actualizarHeroes(double dt) {
        for (Heroe heroe : heroes.values()) {
            boolean reaparecio = heroe.actualizarTemporizadores(dt);
            if (reaparecio) {
                direccionesMovimiento.put(heroe.getId(), Direccion.NINGUNA);
                log.info(ORIGEN_LOG, heroe.getNombreJugador() + " ha reaparecido en " + heroe.getPuntoInicio());
                continue;
            }
            if (!heroe.estaVivo()) {
                continue;
            }

            Direccion dir = direccionesMovimiento.getOrDefault(heroe.getId(), Direccion.NINGUNA);
            if (heroe.tieneEscudoActivo() && dir.estaEnMovimiento()) {
                romperBloquePorEmbestida(heroe, dir);
            }
            heroe.mover(dir, heroe.getVelocidadEfectiva(), dt, mapa);

            recolectarCristales(heroe);
            recolectarConsumibles(heroe);
            verificarDepositoEnZonaEscape(heroe);
        }
    }

    /**
     * Adelanta la caja del heroe en la direccion de avance y rompe todo lo destructible que toque,
     * tambien con las esquinas.
     */
    private void romperBloquePorEmbestida(Heroe heroe, Direccion dir) {
        double r = heroe.getRadio();
        double cajaX = heroe.getX() + dir.getDx() * ALCANCE_EMBESTIDA;
        double cajaY = heroe.getY() + dir.getDy() * ALCANCE_EMBESTIDA;
        int filaMin = (int) Math.floor(cajaY - r);
        int filaMax = (int) Math.floor(cajaY + r);
        int colMin = (int) Math.floor(cajaX - r);
        int colMax = (int) Math.floor(cajaX + r);

        for (int f = filaMin; f <= filaMax; f++) {
            for (int c = colMin; c <= colMax; c++) {
                if (destruirCeldaYGenerarBonus(f, c)) {
                    log.depurar(ORIGEN_LOG, heroe.getNombreJugador() + " embistio bloque en (" + f + "," + c + ")");
                }
            }
        }
    }

    /**
     * Rompe la celda y, si era un bloque del mapa, puede soltar un consumible.
     * Los muros del Saboteador no sueltan nada: podria levantarlos y romperlos sin fin.
     *
     * @return true si habia algo que romper.
     */
    private boolean destruirCeldaYGenerarBonus(int fila, int col) {
        TipoCelda original = mapa.getCelda(fila, col);
        if (!mapa.destruirBloque(fila, col)) {
            return false;
        }
        if (original == TipoCelda.BLOQUE_DESTRUCTIBLE) {
            intentarGenerarConsumible(new PosicionGrilla(fila, col));
        }
        return true;
    }

    private void recolectarCristales(Heroe heroe) {
        Iterator<Cristal> it = cristales.iterator();
        while (it.hasNext()) {
            Cristal cristal = it.next();
            if (heroe.colisionaCon(cristal)) {
                heroe.recogerCristal();
                cristal.setActiva(false);
                it.remove();
            }
        }
    }

    private void recolectarConsumibles(Heroe heroe) {
        Iterator<Consumible> it = consumibles.iterator();
        while (it.hasNext()) {
            Consumible consumible = it.next();
            if (heroe.colisionaCon(consumible)) {
                aplicadorConsumibles.aplicar(heroe, consumible.getTipo());
                consumible.setActiva(false);
                it.remove();
                log.info(ORIGEN_LOG, heroe.getNombreJugador() + " recogio " + consumible.getTipo().getNombreVisible());
            }
        }
    }

    private void verificarDepositoEnZonaEscape(Heroe heroe) {
        if (heroe.getCristalesLlevados() <= 0) {
            return;
        }
        PosicionGrilla zonaPropia = mapa.getZonaEscape(heroe.getIndiceJugador());
        if (heroe.getCeldaActual().equals(zonaPropia)) {
            int depositados = heroe.depositarCristales();
            log.info(ORIGEN_LOG, String.format("%s deposito %d cristales (total: %d/%d).",
                    heroe.getNombreJugador(),
                    depositados,
                    heroe.getCristalesDepositados(),
                    cfg.getMetaCristalesExtraccion()));
        }
    }

    /**
     * Mueve los proyectiles en tramos cortos para que los rapidos no atraviesen
     * una pared entre un tick y otro.
     */
    private void actualizarProyectiles(double dt) {
        Iterator<Proyectil> it = proyectiles.iterator();
        while (it.hasNext()) {
            Proyectil proyectil = it.next();
            double distanciaTotal = proyectil.getVelocidad() * Math.max(0.0, dt);
            int subpasos = Math.max(1, (int) Math.ceil(distanciaTotal / 0.20));
            double subDt = dt / subpasos;

            for (int s = 0; s < subpasos && proyectil.estaActiva(); s++) {
                proyectil.actualizar(subDt);
                resolverColisionProyectil(proyectil);
            }

            if (!proyectil.estaActiva()) {
                it.remove();
            }
        }
    }

    private void resolverColisionProyectil(Proyectil proyectil) {
        int fila = (int) Math.floor(proyectil.getY());
        int col = (int) Math.floor(proyectil.getX());
        TipoCelda celda = mapa.getCelda(fila, col);

        if (celda == TipoCelda.MURO_INDESTRUCTIBLE) {
            proyectil.setActiva(false);
            return;
        }
        if (celda.esDestructible()) {
            destruirCeldaYGenerarBonus(fila, col);
            proyectil.registrarBloqueDestruido();
            return;
        }

        for (Heroe heroe : heroes.values()) {
            if (!heroe.estaVivo() || heroe.getId().equals(proyectil.getIdPropietario())) {
                continue;
            }
            if (proyectil.colisionaCon(heroe)) {
                aplicarDanioAHeroe(heroe, proyectil.getDanio());
                proyectil.setActiva(false);
                return;
            }
        }
    }

    private void actualizarTrampas(double dt) {
        Iterator<Trampa> it = trampas.iterator();
        while (it.hasNext()) {
            Trampa trampa = it.next();
            trampa.actualizar(dt);
            if (!trampa.estaActiva()) {
                it.remove();
                continue;
            }

            for (Heroe heroe : heroes.values()) {
                if (!heroe.estaVivo() || heroe.getId().equals(trampa.getIdPropietario())) {
                    continue;
                }
                if (trampa.colisionaCon(heroe)) {
                    aplicarDanioAHeroe(heroe, trampa.getDanio());
                    trampa.setActiva(false);
                    it.remove();
                    break;
                }
            }
        }
    }

    private void aplicarDanioAHeroe(Heroe heroe, int cantidad) {
        boolean estabaVivo = heroe.estaVivo();
        int aplicado = heroe.recibirDanio(cantidad);
        if (estabaVivo && !heroe.estaVivo()) {
            int derramados = heroe.derramarCristales();
            derramarCristalesEnMapa(heroe.getCeldaActual(), derramados);
            direccionesMovimiento.put(heroe.getId(), Direccion.NINGUNA);
            log.info(ORIGEN_LOG, String.format("%s fue eliminado (derramo %d cristales, reaparece en %.1f s).",
                    heroe.getNombreJugador(), derramados, cfg.getTiempoReaparicionSeg()));
        } else if (aplicado > 0) {
            log.depurar(ORIGEN_LOG, heroe.getNombreJugador() + " recibio " + aplicado + " de danio (HP: " + heroe.getHp() + ").");
        }
    }

    private void actualizarNucleoEnergia(double dt) {
        int cristalesNucleo = 0;
        for (Cristal cristal : cristales) {
            if (cristal.esDesdeNucleo()) {
                cristalesNucleo++;
            }
        }
        if (cristalesNucleo >= cfg.getMaximoCristalesActivosNucleo()) {
            return;
        }
        temporizadorCristal -= dt;
        if (temporizadorCristal <= 0.0) {
            generarCristalCercaDelNucleo();
            temporizadorCristal = cfg.getIntervaloGeneracionCristalSeg();
        }
    }

    private void generarCristalCercaDelNucleo() {
        List<PosicionGrilla> candidatas = new ArrayList<>();
        for (PosicionGrilla vecina : mapa.obtenerCeldasAdyacentesLibres(mapa.getPosicionNucleo())) {
            if (esCeldaValidaParaCristal(vecina)) {
                candidatas.add(vecina);
            }
        }
        // Si no queda sitio junto al Nucleo se usa la celda libre mas cercana.
        if (candidatas.isEmpty()) {
            candidatas = buscarCeldasLibresCercanas(mapa.getPosicionNucleo(), 1);
        }
        if (!candidatas.isEmpty()) {
            PosicionGrilla elegida = candidatas.get(aleatorio.nextInt(candidatas.size()));
            cristales.add(new Cristal(siguienteId("C_"), elegida, true));
        }
    }

    private void derramarCristalesEnMapa(PosicionGrilla origen, int cantidad) {
        if (cantidad <= 0) {
            return;
        }
        List<PosicionGrilla> celdas = buscarCeldasLibresCercanas(origen, cantidad);
        for (int i = 0; i < cantidad; i++) {
            PosicionGrilla celda = celdas.isEmpty()
                    ? buscarPasilloMasCercano(origen)
                    : celdas.get(i % celdas.size());
            cristales.add(new Cristal(siguienteId("C_"), celda, false));
        }
    }

    /**
     * Recorre el mapa en anchura desde el origen y junta las primeras celdas donde cabe un cristal.
     */
    private List<PosicionGrilla> buscarCeldasLibresCercanas(PosicionGrilla origen, int limite) {
        List<PosicionGrilla> resultadoCeldas = new ArrayList<>();
        Queue<PosicionGrilla> cola = new ArrayDeque<>();
        Set<PosicionGrilla> visitadas = new HashSet<>();
        cola.offer(origen);
        visitadas.add(origen);

        while (!cola.isEmpty() && resultadoCeldas.size() < limite) {
            PosicionGrilla actual = cola.poll();
            if (esCeldaValidaParaCristal(actual)) {
                resultadoCeldas.add(actual);
            }
            for (PosicionGrilla vecina : mapa.obtenerCeldasAdyacentesLibres(actual)) {
                if (visitadas.add(vecina)) {
                    cola.offer(vecina);
                }
            }
        }
        return resultadoCeldas;
    }

    /**
     * Ultimo recurso cuando el heroe cae encerrado y no queda sitio a su alcance:
     * usa el pasillo mas cercano aunque ya tenga cristales o este al otro lado de un muro.
     */
    private PosicionGrilla buscarPasilloMasCercano(PosicionGrilla origen) {
        PosicionGrilla masCercano = origen;
        int menorDistancia = Integer.MAX_VALUE;
        for (int f = 0; f < mapa.getFilas(); f++) {
            for (int c = 0; c < mapa.getColumnas(); c++) {
                PosicionGrilla celda = new PosicionGrilla(f, c);
                int distancia = origen.distanciaManhattan(celda);
                if (mapa.getCelda(f, c) == TipoCelda.PASILLO && distancia < menorDistancia) {
                    menorDistancia = distancia;
                    masCercano = celda;
                }
            }
        }
        return masCercano;
    }

    // En una Zona de Escape su dueno los depositaria con solo pisarlos, y el Nucleo debe quedar despejado.
    private boolean esCeldaValidaParaCristal(PosicionGrilla celda) {
        return mapa.getCelda(celda.getFila(), celda.getColumna()) == TipoCelda.PASILLO
                && !hayCristalEnCelda(celda);
    }

    private boolean hayCristalEnCelda(PosicionGrilla celda) {
        for (Cristal cristal : cristales) {
            if (cristal.estaActiva() && cristal.getCelda().equals(celda)) {
                return true;
            }
        }
        return false;
    }

    private boolean hayObjetoEnCelda(PosicionGrilla celda) {
        for (Consumible consumible : consumibles) {
            if (consumible.estaActiva() && consumible.getCelda().equals(celda)) {
                return true;
            }
        }
        return hayCristalEnCelda(celda);
    }

    private boolean esPuntoInicio(PosicionGrilla celda) {
        for (int i = 0; i < cfg.getJugadoresRequeridos(); i++) {
            if (mapa.getPuntoInicio(i).equals(celda)) {
                return true;
            }
        }
        return false;
    }

    private boolean hayPersonajeEnCelda(PosicionGrilla celda) {
        for (Heroe heroe : heroes.values()) {
            if (heroe.estaVivo() && ocupaCelda(heroe.getX(), heroe.getY(), heroe.getRadio(), celda)) {
                return true;
            }
        }
        for (InstantaneaMundo.InfoGuardia guardia : ultimosGuardias) {
            if (ocupaCelda(guardia.getX(), guardia.getY(), cfg.getRadioGuardiaCeldas(), celda)) {
                return true;
            }
        }
        return false;
    }

    // Mismo criterio que EntidadMovil: basta con que el borde toque la celda para quedar atrapado.
    private boolean ocupaCelda(double x, double y, double radio, PosicionGrilla celda) {
        return celda.getColumna() >= (int) Math.floor(x - radio)
                && celda.getColumna() <= (int) Math.floor(x + radio)
                && celda.getFila() >= (int) Math.floor(y - radio)
                && celda.getFila() <= (int) Math.floor(y + radio);
    }

    private void intentarGenerarConsumible(PosicionGrilla celda) {
        if (aleatorio.nextDouble() < cfg.getProbabilidadConsumible()) {
            consumibles.add(FabricaConsumibles.crearAleatorio(siguienteId("B_"), celda));
        }
    }

    private void evaluarCondicionVictoria(double dt) {
        resultado = modoJuego.evaluar(heroes.values(), dt);
        if (resultado.estaFinalizada()) {
            fase = FaseJuego.FINALIZADA;
            log.info(ORIGEN_LOG, "PARTIDA FINALIZADA -> " + resultado.getMotivo());
        } else if (modoJuego.getIdLiderCuentaRegresiva() != null) {
            fase = FaseJuego.CUENTA_REGRESIVA;
        } else {
            fase = FaseJuego.EN_CURSO;
        }
    }

    public synchronized InstantaneaMundo construirInstantanea() {
        List<InstantaneaMundo.InfoHeroe> infoHeroes = new ArrayList<>();
        for (Heroe h : heroes.values()) {
            EstadisticasHeroe estadisticas = h.getEstadisticas();
            infoHeroes.add(new InstantaneaMundo.InfoHeroe(
                    h.getId(),
                    h.getNombreJugador(),
                    h.getIndiceJugador(),
                    h.getClaseHeroe(),
                    h.getX(),
                    h.getY(),
                    h.getOrientacion(),
                    h.getHp(),
                    h.getHpMaximo(),
                    h.getCristalesLlevados(),
                    h.getCristalesDepositados(),
                    h.getRadioBrillo(),
                    h.getEnfriamientoEspecial(),
                    h.getClaseHeroe().getEnfriamientoEspecialSeg(),
                    h.getTiempoReaparicion(),
                    h.estaVivo(),
                    h.tieneEscudoActivo(),
                    estadisticas.getMultiplicadorVelocidad() > 1.0,
                    estadisticas.getMultiplicadorEnfriamiento() <= 0.0,
                    estadisticas.getMultiplicadorBrillo() <= 0.0));
        }

        List<InstantaneaMundo.InfoCristal> infoCristales = new ArrayList<>();
        for (Cristal c : cristales) {
            infoCristales.add(new InstantaneaMundo.InfoCristal(c.getId(), c.getX(), c.getY()));
        }

        List<InstantaneaMundo.InfoProyectil> infoProyectiles = new ArrayList<>();
        for (Proyectil p : proyectiles) {
            infoProyectiles.add(new InstantaneaMundo.InfoProyectil(
                    p.getId(), p.getIdPropietario(), p.getX(), p.getY(), p.esPerforante()));
        }

        List<InstantaneaMundo.InfoTrampa> infoTrampas = new ArrayList<>();
        for (Trampa t : trampas) {
            infoTrampas.add(new InstantaneaMundo.InfoTrampa(t.getId(), t.getIdPropietario(), t.getX(), t.getY()));
        }

        List<InstantaneaMundo.InfoConsumible> infoConsumibles = new ArrayList<>();
        for (Consumible b : consumibles) {
            infoConsumibles.add(new InstantaneaMundo.InfoConsumible(b.getId(), b.getTipo(), b.getX(), b.getY()));
        }

        return new InstantaneaMundo(
                tickActual,
                modoJuego.getTipo(),
                fase,
                modoJuego.getTiempoCuentaRegresivaSeg(),
                modoJuego.getIdLiderCuentaRegresiva(),
                resultado,
                mapa.getFilas(),
                mapa.getColumnas(),
                mapa.serializarCeldas(),
                infoHeroes,
                ultimosGuardias,
                infoCristales,
                infoProyectiles,
                infoTrampas,
                infoConsumibles);
    }
}
