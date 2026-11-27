package com.ejemplo.lab12;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Prueba de integracion: inicia PostgreSQL 17 en un contenedor efimero,
 * inserta un pedido, consulta el dato y deja que Testcontainers limpie el contenedor.
 */
@Testcontainers
class PostgreSQLIntegrationTest {

    @Container
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17.6-alpine3.22")
            .withDatabaseName("laboratorio12")
            .withUsername("alumno")
            .withPassword("clave123");

    @Test
    void debeGuardarYConsultarUnPedidoEnPostgreSQLReal() throws SQLException {
        try (Connection connection = DriverManager.getConnection(
                postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword())) {

            try (Statement statement = connection.createStatement()) {
                statement.execute("CREATE TABLE pedidos (id INT PRIMARY KEY, producto VARCHAR(100), estado VARCHAR(30))");
            }

            try (PreparedStatement insert = connection.prepareStatement(
                    "INSERT INTO pedidos (id, producto, estado) VALUES (?, ?, ?)")) {
                insert.setInt(1, 1);
                insert.setString(2, "Teclado mecanico");
                insert.setString(3, "PAGADO");
                assertEquals(1, insert.executeUpdate(), "Debe insertarse exactamente un pedido");
            }

            try (PreparedStatement select = connection.prepareStatement(
                    "SELECT producto, estado FROM pedidos WHERE id = ?")) {
                select.setInt(1, 1);
                try (ResultSet result = select.executeQuery()) {
                    assertTrue(result.next(), "El pedido debe existir en PostgreSQL");
                    assertEquals("Teclado mecanico", result.getString("producto"));
                    assertEquals("PAGADO", result.getString("estado"));
                    assertTrue(!result.next(), "La consulta debe devolver un solo pedido");
                }
            }
        }
    }
}
