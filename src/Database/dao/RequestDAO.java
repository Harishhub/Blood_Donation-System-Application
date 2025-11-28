package database.dao;  // Adjust package as needed (e.g., database.dao)

import database.models.Request;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RequestDAO {

    // Database connection details (same as in AdminDashboardController; replace with your own)
    private static final String DB_URL = "jdbc:postgresql://localhost:5432/your_database_name";  // Replace
    private static final String DB_USER = "your_username";  // Replace
    private static final String DB_PASSWORD = "your_password";  // Replace

    // Get a database connection
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    // Save (Insert) a new Request
    public boolean save(Request request) {
        String query = "INSERT INTO blood_request (requester_id, patient_name, age, blood_group, hospital, location, status, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, request.getRequesterId());
            stmt.setString(2, request.getPatientName());
            stmt.setInt(3, request.getAge());
            stmt.setString(4, request.getBloodGroup());
            stmt.setString(5, request.getHospital());
            stmt.setString(6, request.getLocation());
            stmt.setString(7, request.getStatus());
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Update an existing Request
    public boolean update(Request request) {
        String query = "UPDATE blood_request SET requester_id = ?, patient_name = ?, age = ?, blood_group = ?, hospital = ?, location = ?, status = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, request.getRequesterId());
            stmt.setString(2, request.getPatientName());
            stmt.setInt(3, request.getAge());
            stmt.setString(4, request.getBloodGroup());
            stmt.setString(5, request.getHospital());
            stmt.setString(6, request.getLocation());
            stmt.setString(7, request.getStatus());
            stmt.setInt(8, request.getId());
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Delete a Request by ID
    public boolean delete(int id) {
        String query = "DELETE FROM blood_request WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, id);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Find a Request by ID
    public Request findById(int id) {
        String query = "SELECT id, requester_id, patient_name, age, blood_group, hospital, location, status, created_at FROM blood_request WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Request(
                    rs.getInt("id"),
                    rs.getInt("requester_id"),
                    rs.getString("patient_name"),
                    rs.getInt("age"),
                    rs.getString("blood_group"),
                    rs.getString("hospital"),
                    rs.getString("location"),
                    rs.getString("status"),
                    rs.getTimestamp("created_at")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Find all Requests
    public List<Request> findAll() {
        List<Request> requests = new ArrayList<>();
        String query = "SELECT id, requester_id, patient_name, age, blood_group, hospital, location, status, created_at FROM blood_request ORDER BY created_at DESC";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Request request = new Request(
                    rs.getInt("id"),
                    rs.getInt("requester_id"),
                    rs.getString("patient_name"),
                    rs.getInt("age"),
                    rs.getString("blood_group"),
                    rs.getString("hospital"),
                    rs.getString("location"),
                    rs.getString("status"),
                    rs.getTimestamp("created_at")
                );
                requests.add(request);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return requests;
    }

    // Find Requests by Status (e.g., "PENDING", "FULFILLED")
    public List<Request> findByStatus(String status) {
        List<Request> requests = new ArrayList<>();
        String query = "SELECT id, requester_id, patient_name, age, blood_group, hospital, location, status, created_at FROM blood_request WHERE status = ? ORDER BY created_at DESC";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, status);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Request request = new Request(
                    rs.getInt("id"),
                    rs.getInt("requester_id"),
                    rs.getString("patient_name"),
                    rs.getInt("age"),
                    rs.getString("blood_group"),
                    rs.getString("hospital"),
                    rs.getString("location"),
                    rs.getString("status"),
                    rs.getTimestamp("created_at")
                );
                requests.add(request);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return requests;
    }
}