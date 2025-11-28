package services;

import database.DBConnection;
import database.models.Donor;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class MatchingService {

    public List<Donor> findMatchingDonors(String bloodGroup, String city) {

        List<Donor> list = new ArrayList<>();

        // Correct table name → donor
        // Use LIKE for flexible search
        String sql = "SELECT * FROM donor WHERE blood_group = ? AND address ILIKE ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, bloodGroup);
            ps.setString(2, "%" + city + "%");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Date lastDate = rs.getDate("last_donation_date");

                    // Correct constructor matching your Donor model
                    Donor donor = new Donor(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getInt("age"),
                            rs.getString("gender"),
                            rs.getString("phone"),
                            rs.getString("email"),
                            rs.getString("address"),
                            rs.getString("blood_group"),
                            lastDate != null ? lastDate.toLocalDate() : null,
                            rs.getString("medical_conditions"),
                            rs.getString("eligibility_status")
                    );

                    list.add(donor);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error finding matching donors: " + e.getMessage());
        }

        return list;
    }
}
