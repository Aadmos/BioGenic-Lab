package cl.jeremy.laboratorio.dao;

import cl.jeremy.laboratorio.model.Investigador;
import cl.jeremy.laboratorio.model.MuestraBiologica;
import java.util.List;

public interface MuestraDAO {
    List<MuestraBiologica> listarTodas();
    void guardar(MuestraBiologica muestra);
    void actualizar(MuestraBiologica muestra);
    void eliminar(String codigo);
    boolean existeCodigo(String codigo);

    List<Investigador> listarInvestigadores();
    void guardarInvestigador(Investigador inv);
}