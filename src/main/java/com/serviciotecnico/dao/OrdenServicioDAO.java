package com.serviciotecnico.dao;

import com.serviciotecnico.config.DatabaseConfig;
import com.serviciotecnico.models.OrdenServicio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OrdenServicioDAO {

    public List<OrdenServicio> listarPorCliente(int idCliente) throws SQLException {
        String sql = "SELECT id_orden, id_cliente, fecha_orden, tipo_servicio, costo, estado "
                + "FROM servicios.ordenes_servicio WHERE id_cliente = ? "
                + "ORDER BY fecha_orden, id_orden";
        List<OrdenServicio> ordenes = new ArrayList<>();
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ordenes.add(new OrdenServicio(rs.getInt("id_orden"), rs.getInt("id_cliente"),
                            rs.getObject("fecha_orden", LocalDate.class),
                            rs.getString("tipo_servicio"), rs.getBigDecimal("costo"),
                            rs.getString("estado")));
                }
            }
        }
        return ordenes;
    }
}
