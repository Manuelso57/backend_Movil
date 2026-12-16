package cl.duoc.Movil.dto;

public record RangosDto(
        double criticoMin,
        double advertenciaMin,
        double normalMin,
        double normalMax,
        double advertenciaMax,
        String unidad
) {
}
