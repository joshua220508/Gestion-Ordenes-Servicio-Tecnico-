package com.serviciotecnico.dao;

import com.serviciotecnico.config.DatabaseConfig;
import com.serviciotecnico.models.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

    public List<Cliente> listarTodos() throws SQLException {
        String sql = "SELECT id_cliente, nombre, telefono, correo "
                + "FROM servicios.clientes ORDER BY nombre, id_cliente";
        List<Cliente> clientes = new ArrayList<>();
        try (Connection con = DatabaseConfig.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(new Cliente(rs.getInt("id_cliente"), rs.getString("nombre"),
                        rs.getString("telefono"), rs.getString("correo")));
            }
        }
        return clientes;
    }
}
