package database.dao;

import database.BaseDAO;
import database.models.Request;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BloodRequestDAO extends BaseDAO {

    // ------------------------------
    // CREATE NEW BLOOD REQUEST
    // ------------------------------
    public boolean createRequest(Request r) {
        String sql = "INSERT INTO blood_request (requester_id, patient_name, age, blood_group, hospital, location, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, r.getRequesterId());
            ps.setString(2, r.getPatientName());
            ps.setInt(3, r.getAge());
            ps.setString(4, r.getBloodGroup());
            ps.setString(5, r.getHospital());
            ps.setString(6, r.getLocation());
            ps.setString(7, r.getStatus());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error creating request: " + e.getMessage());
        }
        return false;
    }

    // ------------------------------
    // GET ALL BLOOD REQUESTS
    // ------------------------------
    public List<Request> getRequests() {

        List<Request> list = new ArrayList<>();
        String sql = "SELECT * FROM blood_request";

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                list.add(new Request(
                        rs.getInt("id"),
                        rs.getInt("requester_id"),
                        rs.getString("patient_name"),
                        rs.getInt("age"),
                        rs.getString("blood_group"),
                        rs.getString("hospital"),
                        rs.getString("location"),
                        rs.getString("status"),
                        rs.getTimestamp("created_at")
                ));
            }

        } catch (SQLException e) {
            System.err.println("Error retrieving requests: " + e.getMessage());
        }

        return list;
    }
}
