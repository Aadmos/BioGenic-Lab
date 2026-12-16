package cl.jeremy.laboratorio.dao;

import cl.jeremy.laboratorio.model.Investigador;
import cl.jeremy.laboratorio.model.MuestraBiologica;
import cl.jeremy.laboratorio.model.MuestraMutagenica;
import cl.jeremy.laboratorio.model.MuestraViral;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MuestraDAOMySQLImpl implements MuestraDAO {

    @Override
    public List<MuestraBiologica> listarTodas() {
        List<MuestraBiologica> lista = new ArrayList<>();
        String sql = """
            SELECT m.*, i.nombre_completo, i.especialidad
            FROM muestra_biologica m
            JOIN investigador i ON m.id_investigador = i.id_investigador
            """;

        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Investigador inv = new Investigador(
                        rs.getString("id_investigador"),
                        rs.getString("nombre_completo"),
                        rs.getString("especialidad")
                );

                String tipo = rs.getString("tipo");
                if ("MuestraViral".equals(tipo)) {
                    lista.add(new MuestraViral(
                            rs.getString("codigo"),
                            rs.getString("nombre_cepa"),
                            rs.getInt("nivel_peligro"),
                            rs.getString("estado"),
                            inv,
                            rs.getDouble("tasa_contagio"),
                            rs.getBoolean("requiere_crio")
                    ));
                } else {
                    lista.add(new MuestraMutagenica(
                            rs.getString("codigo"),
                            rs.getString("nombre_cepa"),
                            rs.getInt("nivel_peligro"),
                            rs.getString("estado"),
                            inv,
                            rs.getDouble("masa_organica"),
                            rs.getString("tipo_tejido")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar muestras: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public void guardar(MuestraBiologica m) {
        String sql = """
            INSERT INTO muestra_biologica
            (codigo, tipo, nombre_cepa, nivel_peligro, estado, id_investigador,
             tasa_contagio, requiere_crio, masa_organica, tipo_tejido)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, m.getCodigo());
            ps.setString(2, m.getTipo());
            ps.setString(3, m.getNombreCepa());
            ps.setInt(4, m.getNivelPeligro());
            ps.setString(5, m.getEstado());
            ps.setString(6, m.getInvestigador().getIdInvestigador());

            if (m instanceof MuestraViral mv) {
                ps.setDouble(7, mv.getTasaContagio());
                ps.setBoolean(8, mv.isRequiereCrio());
                ps.setNull(9, Types.DOUBLE);
                ps.setNull(10, Types.VARCHAR);
            } else if (m instanceof MuestraMutagenica mm) {
                ps.setNull(7, Types.DOUBLE);
                ps.setNull(8, Types.BOOLEAN);
                ps.setDouble(9, mm.getMasaOrganica());
                ps.setString(10, mm.getTipoTejido());
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar muestra: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(MuestraBiologica m) {
        String sql = """
            UPDATE muestra_biologica
            SET nombre_cepa=?, nivel_peligro=?, estado=?, id_investigador=?,
                tasa_contagio=?, requiere_crio=?, masa_organica=?, tipo_tejido=?
            WHERE codigo=?
            """;

        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, m.getNombreCepa());
            ps.setInt(2, m.getNivelPeligro());
            ps.setString(3, m.getEstado());
            ps.setString(4, m.getInvestigador().getIdInvestigador());

            if (m instanceof MuestraViral mv) {
                ps.setDouble(5, mv.getTasaContagio());
                ps.setBoolean(6, mv.isRequiereCrio());
                ps.setNull(7, Types.DOUBLE);
                ps.setNull(8, Types.VARCHAR);
            } else if (m instanceof MuestraMutagenica mm) {
                ps.setNull(5, Types.DOUBLE);
                ps.setNull(6, Types.BOOLEAN);
                ps.setDouble(7, mm.getMasaOrganica());
                ps.setString(8, mm.getTipoTejido());
            }
            ps.setString(9, m.getCodigo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar muestra: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigo) {
        String sql = "DELETE FROM muestra_biologica WHERE codigo = ?";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar muestra: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existeCodigo(String codigo) {
        String sql = "SELECT 1 FROM muestra_biologica WHERE codigo = ?";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            return ps.executeQuery().next();
        } catch (SQLException e) {
            return false;
        }
    }

    @Override
    public List<Investigador> listarInvestigadores() {
        List<Investigador> lista = new ArrayList<>();
        String sql = "SELECT * FROM investigador";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Investigador(
                        rs.getString("id_investigador"),
                        rs.getString("nombre_completo"),
                        rs.getString("especialidad")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar investigadores: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public void guardarInvestigador(Investigador inv) {
        String sql = "INSERT INTO investigador (id_investigador, nombre_completo, especialidad) VALUES (?, ?, ?)";
        try (Connection con = ConexionDB.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, inv.getIdInvestigador());
            ps.setString(2, inv.getNombreCompleto());
            ps.setString(3, inv.getEspecialidad());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar investigador: " + e.getMessage(), e);
        }
    }
}