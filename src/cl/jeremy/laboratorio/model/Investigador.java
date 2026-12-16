package cl.jeremy.laboratorio.model;

public class Investigador {
    private String idInvestigador;
    private String nombreCompleto;
    private String especialidad;

    public Investigador() {
    }

    public Investigador(String idInvestigador, String nombreCompleto, String especialidad) {
        setIdInvestigador(idInvestigador);
        setNombreCompleto(nombreCompleto);
        setEspecialidad(especialidad);
    }

    public String getIdInvestigador() { return idInvestigador; }

    public void setIdInvestigador(String idInvestigador) {
        if (idInvestigador == null || idInvestigador.trim().isEmpty()) {
            throw new IllegalArgumentException("El ID del investigador no puede estar vacío.");
        }
        this.idInvestigador = idInvestigador.trim();
    }

    public String getNombreCompleto() { return nombreCompleto; }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del investigador no puede estar vacío.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getEspecialidad() { return especialidad; }

    public void setEspecialidad(String especialidad) {
        if (especialidad == null || especialidad.trim().isEmpty()) {
            throw new IllegalArgumentException("La especialidad no puede estar vacía.");
        }
        this.especialidad = especialidad.trim();
    }

    @Override
    public String toString() {
        return idInvestigador + " - " + nombreCompleto;
    }
}

//padre asosiada a la muestrabiologica