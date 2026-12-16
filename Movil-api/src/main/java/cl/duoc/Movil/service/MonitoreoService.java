package cl.duoc.Movil.service;

import cl.duoc.Movil.dto.MedicionRequest;
import cl.duoc.Movil.dto.ResultadoMedicion;
import cl.duoc.Movil.model.Alerta;
import cl.duoc.Movil.model.Medicion;
import cl.duoc.Movil.model.PuntoMedicion;
import cl.duoc.Movil.repository.AlertaRepository;
import cl.duoc.Movil.repository.MedicionRepository;
import cl.duoc.Movil.repository.PuntoRepository;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MonitoreoService {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private final PuntoRepository puntos;
    private final MedicionRepository mediciones;
    private final AlertaRepository alertas;
    private final ClasificadorCloro clasificador;

    public MonitoreoService(
            PuntoRepository puntos,
            MedicionRepository mediciones,
            AlertaRepository alertas,
            ClasificadorCloro clasificador) {
        this.puntos = puntos;
        this.mediciones = mediciones;
        this.alertas = alertas;
        this.clasificador = clasificador;
    }

    public static String ahora() {
        return LocalDateTime.now().format(FORMATO);
    }

    @Transactional
    public ResultadoMedicion registrar(MedicionRequest solicitud) {
        PuntoMedicion punto = puntos.findById(solicitud.puntoId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "El punto de medición no existe"));

        String fecha = (solicitud.fechaHora() == null || solicitud.fechaHora().isBlank())
                ? ahora()
                : solicitud.fechaHora();
        double nivel = solicitud.nivelCloro();
        String estado = clasificador.clasificar(nivel);

        Medicion medicion = new Medicion();
        medicion.setPuntoId(punto.getId());
        medicion.setNivelCloro(nivel);
        medicion.setFechaHora(fecha);
        medicion.setEstado(estado);
        medicion.setOrigen(solicitud.origen() == null || solicitud.origen().isBlank()
                ? "MANUAL"
                : solicitud.origen());
        medicion.setObservacion(solicitud.observacion());
        medicion = mediciones.save(medicion);

        boolean esReciente = punto.getUltimaActualizacion() == null
                || fecha.compareTo(punto.getUltimaActualizacion()) >= 0;

        Alerta alertaNueva = null;
        if (esReciente) {
            punto.setNivelActual(nivel);
            punto.setEstadoActual(estado);
            punto.setUltimaActualizacion(fecha);
            puntos.save(punto);

            List<Alerta> activas = alertas.findByPuntoIdAndActivaTrue(punto.getId());
            for (Alerta anterior : activas) {
                anterior.setActiva(false);
            }
            alertas.saveAll(activas);

            if (!"NORMAL".equals(estado)) {
                alertaNueva = new Alerta();
                alertaNueva.setPuntoId(punto.getId());
                alertaNueva.setMedicionId(medicion.getId());
                alertaNueva.setEstado(estado);
                alertaNueva.setMensaje(clasificador.mensaje(nivel, estado));
                alertaNueva.setFechaHora(fecha);
                alertaNueva.setActiva(true);
                alertaNueva = alertas.save(alertaNueva);
            }
        }

        return new ResultadoMedicion(medicion, alertaNueva);
    }
}
