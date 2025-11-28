package database.dao;

import database.BaseDAO;
import database.models.Donor;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DonorDAO extends BaseDAO {

    // ===============================
    // ADD DONOR
    // ===============================
    public boolean addDonor(Donor d) {
        String sql = "INSERT INTO donor(name, age, gender, phone, email, address, blood_group, " +
                "last_donation_date, medical_conditions, eligibility_status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, d.getName());
            ps.setInt(2, d.getAge());
            ps.setString(3, d.getGender());
            ps.setString(4, d.getPhone());
            ps.setString(5, d.getEmail());
            ps.setString(6, d.getAddress());
            ps.setString(7, d.getBloodGroup());

            // last donation date (nullable)
            if (d.getLastDonationDate() != null) {
                ps.setDate(8, Date.valueOf(d.getLastDonationDate()));
            } else {
                ps.setNull(8, java.sql.Types.DATE);
            }

            ps.setString(9, d.getMedicalConditions());
            ps.setString(10, d.getEligibilityStatus());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Error adding donor: " + e.getMessage());
        }
        return false;
    }

    // ===============================
    // UPDATE DONOR
    // ===============================
    public boolean updateDonor(Donor d) {
        String sql = "UPDATE donor SET name=?, age=?, gender=?, phone=?, email=?, address=?, " +
                "blood_group=?, last_donation_date=?, medical_conditions=?, eligibility_status=? WHERE id=?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, d.getName());
            ps.setInt(2, d.getAge());
            ps.setString(3, d.getGender());
            ps.setString(4, d.getPhone());
            ps.setString(5, d.getEmail());
            ps.setString(6, d.getAddress());
            ps.setString(7, d.getBloodGroup());

            if (d.getLastDonationDate() != null) {
                ps.setDate(8, Date.valueOf(d.getLastDonationDate()));
            } else {
                ps.setNull(8, java.sql.Types.DATE);
            }

            ps.setString(9, d.getMedicalConditions());
            ps.setString(10, d.getEligibilityStatus());
            ps.setInt(11, d.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Error updating donor: " + e.getMessage());
        }
        return false;
    }

    // ===============================
    // GET DONOR BY ID
    // ===============================
    public Donor getDonorById(int id) {
        String sql = "SELECT * FROM donor WHERE id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    java.sql.Date dbDate = rs.getDate("last_donation_date");

                    return new Donor(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getInt("age"),
                            rs.getString("gender"),
                            rs.getString("phone"),
                            rs.getString("email"),
                            rs.getString("address"),
                            rs.getString("blood_group"),
                            dbDate != null ? dbDate.toLocalDate() : null,
                            rs.getString("medical_conditions"),
                            rs.getString("eligibility_status")
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Error retrieving donor: " + e.getMessage());
        }

        return null;
    }

    // ===============================
    // GET BY BLOOD GROUP
    // ===============================
    public List<Donor> getDonorsByBlood(String blood) {
        List<Donor> list = new ArrayList<>();
        String sql = "SELECT * FROM donor WHERE blood_group = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, blood);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {

                    java.sql.Date dbDate = rs.getDate("last_donation_date");

                    list.add(new Donor(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getInt("age"),
                            rs.getString("gender"),
                            rs.getString("phone"),
                            rs.getString("email"),
                            rs.getString("address"),
                            rs.getString("blood_group"),
                            dbDate != null ? dbDate.toLocalDate() : null,
                            rs.getString("medical_conditions"),
                            rs.getString("eligibility_status")
                    ));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Error retrieving donors: " + e.getMessage());
        }

        return list;
    }

    // ===============================
    // GET ALL DONORS
    // ===============================
    public List<Donor> getAllDonors() {
        List<Donor> list = new ArrayList<>();
        String sql = "SELECT * FROM donor";

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                java.sql.Date dbDate = rs.getDate("last_donation_date");

                list.add(new Donor(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getString("gender"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("address"),
                        rs.getString("blood_group"),
                        dbDate != null ? dbDate.toLocalDate() : null,
                        rs.getString("medical_conditions"),
                        rs.getString("eligibility_status")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Error retrieving all donors: " + e.getMessage());
        }

        return list;
    }
}
