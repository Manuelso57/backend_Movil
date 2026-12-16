package cl.duoc.Movil.config;

import cl.duoc.Movil.model.Alerta;
import cl.duoc.Movil.model.Granja;
import cl.duoc.Movil.model.Medicion;
import cl.duoc.Movil.model.PuntoMedicion;
import cl.duoc.Movil.repository.AlertaRepository;
import cl.duoc.Movil.repository.GranjaRepository;
import cl.duoc.Movil.repository.MedicionRepository;
import cl.duoc.Movil.repository.PuntoRepository;
import cl.duoc.Movil.service.ClasificadorCloro;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class DatosIniciales implements ApplicationRunner {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private final GranjaRepository granjas;
    private final PuntoRepository puntos;
    private final MedicionRepository mediciones;
    private final AlertaRepository alertas;
    private final ClasificadorCloro clasificador;

    public DatosIniciales(
            GranjaRepository granjas,
            PuntoRepository puntos,
            MedicionRepository mediciones,
            AlertaRepository alertas,
            ClasificadorCloro clasificador) {
        this.granjas = granjas;
        this.puntos = puntos;
        this.mediciones = mediciones;
        this.alertas = alertas;
        this.clasificador = clasificador;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (granjas.count() > 0) {
            return;
        }

        Granja losAromos = granjas.save(new Granja("Granja Los Aromos", "Melipilla"));
        Granja elRetiro = granjas.save(new Granja("Granja El Retiro", "Alhué"));

        PuntoMedicion entrada = puntos.save(new PuntoMedicion(losAromos.getId(), "Galpón 1 - Entrada", "GALPON"));
        PuntoMedicion bebederos = puntos.save(new PuntoMedicion(losAromos.getId(), "Galpón 2 - Bebederos", "GALPON"));
        PuntoMedicion estanque = puntos.save(new PuntoMedicion(elRetiro.getId(), "Galpón A - Estanque", "GALPON"));
        PuntoMedicion red = puntos.save(new PuntoMedicion(elRetiro.getId(), "Punto Red Principal", "PUNTO_RED"));

        medir(entrada, 1.0, 8, "SISTEMA", null);
        Medicion ultimaEntrada = medir(entrada, 0.9, 6, "SISTEMA", null);

        medir(bebederos, 0.8, 8, "SISTEMA", null);
        medir(bebederos, 0.4, 7, "SISTEMA", null);
        Medicion ultimaBebederos = medir(bebederos, 0.1, 6, "SISTEMA", null);

        medir(estanque, 1.4, 8, "SISTEMA", null);
        Medicion ultimaEstanque = medir(estanque, 1.7, 6, "SISTEMA", null);

        Medicion ultimaRed = medir(red, 1.1, 6, "MANUAL", "Control de rutina");

        alertaSiCorresponde(entrada, ultimaEntrada);
        alertaSiCorresponde(bebederos, ultimaBebederos);
        alertaSiCorresponde(estanque, ultimaEstanque);
        alertaSiCorresponde(red, ultimaRed);
    }

    private Medicion medir(PuntoMedicion punto, double nivel, int horasAtras, String origen, String observacion) {
        String fecha = LocalDateTime.now().minusHours(horasAtras).format(FORMATO);
        String estado = clasificador.clasificar(nivel);

        Medicion medicion = new Medicion();
        medicion.setPuntoId(punto.getId());
        medicion.setNivelCloro(nivel);
        medicion.setFechaHora(fecha);
        medicion.setEstado(estado);
        medicion.setOrigen(origen);
        medicion.setObservacion(observacion);
        medicion = mediciones.save(medicion);

        punto.setNivelActual(nivel);
        punto.setEstadoActual(estado);
        punto.setUltimaActualizacion(fecha);
        puntos.save(punto);
        return medicion;
    }

    private void alertaSiCorresponde(PuntoMedicion punto, Medicion medicion) {
        if ("NORMAL".equals(medicion.getEstado())) {
            return;
        }
        Alerta alerta = new Alerta();
        alerta.setPuntoId(punto.getId());
        alerta.setMedicionId(medicion.getId());
        alerta.setEstado(medicion.getEstado());
        alerta.setMensaje(clasificador.mensaje(medicion.getNivelCloro(), medicion.getEstado()));
        alerta.setFechaHora(medicion.getFechaHora());
        alerta.setActiva(true);
        alertas.save(alerta);
    }
}
