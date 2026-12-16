package cl.jeremy.laboratorio.model;

import java.util.List;

public class MuestraMutagenica extends MuestraBiologica {

    public static final List<String> TEJIDOS_VALIDOS = List.of("Dérmico", "Neuronal", "Muscular");

    private double masaOrganica;
    private String tipoTejido;

    public MuestraMutagenica() {
        super();
    }

    public MuestraMutagenica(String codigo, String nombreCepa, int nivelPeligro, String estado,
                             Investigador investigador, double masaOrganica, String tipoTejido) {
        super(codigo, nombreCepa, nivelPeligro, estado, investigador);
        setMasaOrganica(masaOrganica);
        setTipoTejido(tipoTejido);
    }

    public double getMasaOrganica() { return masaOrganica; }

    public void setMasaOrganica(double masaOrganica) {
        if (masaOrganica <= 0 || masaOrganica > 5000) {
            throw new IllegalArgumentException("La masa orgánica debe ser mayor a 0 y hasta 5000 gramos.");
        }
        this.masaOrganica = masaOrganica;
    }

    public String getTipoTejido() { return tipoTejido; }

    public void setTipoTejido(String tipoTejido) {
        if (tipoTejido == null || !TEJIDOS_VALIDOS.contains(tipoTejido)) {
            throw new IllegalArgumentException("El tipo de tejido debe ser Dérmico, Neuronal o Muscular.");
        }
        this.tipoTejido = tipoTejido;
    }

    @Override
    public double calcularIndiceRiesgo() {
        double bonoTejido = tipoTejido.equals("Neuronal") ? 200.0 : 0.0;
        return (getNivelPeligro() * 150.0) + (masaOrganica * 2.5) + bonoTejido;
    }

    @Override
    public String getTipo() {
        return "MuestraMutagenica";
    }
}

//subclase de muestra biologica