//

package cl.jeremy.laboratorio.model;

public class MuestraViral extends MuestraBiologica {

    private double tasaContagio;
    private boolean requiereCrio;

    public MuestraViral() {
        super();
    }

    public MuestraViral(String codigo, String nombreCepa, int nivelPeligro, String estado,
                        Investigador investigador, double tasaContagio, boolean requiereCrio) {
        super(codigo, nombreCepa, nivelPeligro, estado, investigador);
        setTasaContagio(tasaContagio);
        this.requiereCrio = requiereCrio;
    }

    public double getTasaContagio() { return tasaContagio; }

    public void setTasaContagio(double tasaContagio) {
        if (tasaContagio < 0.1 || tasaContagio > 10.0) {
            throw new IllegalArgumentException("La tasa de contagio debe estar entre 0.1 y 10.0.");
        }
        this.tasaContagio = tasaContagio;
    }

    public boolean isRequiereCrio() { return requiereCrio; }

    public void setRequiereCrio(boolean requiereCrio) {
        this.requiereCrio = requiereCrio;
    }

    @Override
    public double calcularIndiceRiesgo() {
        double extraCrio = requiereCrio ? 120.0 : 0.0;
        return (getNivelPeligro() * 100.0) + (tasaContagio * 50.0) + extraCrio;
    }

    @Override
    public String getTipo() {
        return "MuestraViral";
    }
}

//subclase