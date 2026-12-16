package cl.jeremy.laboratorio.model;

import java.util.List;

public abstract class MuestraBiologica implements Contenible {

    public static final List<String> ESTADOS_VALIDOS = List.of(
            "Cuarentena", "En Análisis", "Estabilizada", "Neutralizada"
    );

    private String codigo;
    private String nombreCepa;
    private int nivelPeligro;
    private String estado;
    private Investigador investigador;

    protected MuestraBiologica() {
    }

    public MuestraBiologica(String codigo, String nombreCepa, int nivelPeligro, String estado, Investigador investigador) {
        setCodigo(codigo);
        setNombreCepa(nombreCepa);
        setNivelPeligro(nivelPeligro);
        setEstado(estado);
        setInvestigador(investigador);
    }

    public String getCodigo() { return codigo; }

    public void setCodigo(String codigo) {
        if (codigo == null || !codigo.trim().matches("^BIO-\\d{4}$")) {
            throw new IllegalArgumentException("El código debe tener el formato BIO-0000 (ej: BIO-1024).");
        }
        this.codigo = codigo.trim();
    }

    public String getNombreCepa() { return nombreCepa; }

    public void setNombreCepa(String nombreCepa) {
        if (nombreCepa == null || nombreCepa.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la cepa no puede ser nulo ni vacío.");
        }
        this.nombreCepa = nombreCepa.trim();
    }

    public int getNivelPeligro() { return nivelPeligro; }

    public void setNivelPeligro(int nivelPeligro) {
        if (nivelPeligro < 1 || nivelPeligro > 5) {
            throw new IllegalArgumentException("El nivel de peligro debe estar entre 1 y 5.");
        }
        this.nivelPeligro = nivelPeligro;
    }

    public String getEstado() { return estado; }

    public void setEstado(String estado) {
        if (estado == null || !ESTADOS_VALIDOS.contains(estado)) {
            throw new IllegalArgumentException("Estado inválido. Debe ser uno de la lista permitida.");
        }
        this.estado = estado;
    }

    public Investigador getInvestigador() { return investigador; }

    public void setInvestigador(Investigador investigador) {
        if (investigador == null) {
            throw new IllegalArgumentException("Debe asociar un investigador responsable.");
        }
        this.investigador = investigador;
    }

    public abstract double calcularIndiceRiesgo();

    public abstract String getTipo();

    @Override
    public String evaluarContencion() {
        return calcularIndiceRiesgo() > 500 ? "Alerta Nivel Rojo" : "Contención Estable";
    }

    @Override
    public String toString() {
        return codigo + " | Cepa: " + nombreCepa;
    }
}

//hijo