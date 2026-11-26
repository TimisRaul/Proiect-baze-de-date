package com.asigurari.app;
import com.asigurari.ui.ClientPanel;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import com.asigurari.db.DatabaseConnection;
import com.asigurari.ui.LoginFrame;
import com.formdev.flatlaf.FlatIntelliJLaf;
import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class AsigurariSwing {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
        String sql = "SELECT COUNT(*) FROM client";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                System.out.println("Conexiune reușită! Număr clienți în BD: " + rs.getInt(1));
            }
        } catch (SQLException e) {
            System.err.println("Eroare la conectarea/interogarea PostgreSQL: " + e.getMessage());
        }
        FlatIntelliJLaf.setup();
    }
}
