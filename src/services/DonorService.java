package services;

import database.dao.DonorDAO;
import database.models.Donor;
import java.util.List;

public class DonorService {

    private final DonorDAO dao = new DonorDAO();

    public boolean addDonor(Donor d) {
        if (d == null || d.getName() == null || d.getName().trim().isEmpty()) {
            System.err.println("Invalid donor data.");
            return false;
        }
        return dao.addDonor(d);
    }

    // Added: Update donor method
    public boolean updateDonor(Donor d) {
        if (d == null || d.getId() <= 0) {
            System.err.println("Invalid donor data for update.");
            return false;
        }
        return dao.updateDonor(d);
    }

    public List<Donor> matchDonors(String blood) {
        if (blood == null || blood.trim().isEmpty()) {
            System.err.println("Invalid blood group.");
            return new java.util.ArrayList<>();
        }
        return dao.getDonorsByBlood(blood);
    }

    // Added: Get all donors for the controller
    public List<Donor> getAllDonors() {
        return dao.getAllDonors();
    }
}