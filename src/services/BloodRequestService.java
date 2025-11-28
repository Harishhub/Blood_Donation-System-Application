package services;

import database.dao.BloodRequestDAO;
import database.models.Request;

import java.util.List;

public class BloodRequestService {

    private final BloodRequestDAO dao = new BloodRequestDAO();

    public boolean create(Request r) {
        return dao.createRequest(r);
    }

    public List<Request> allRequests() {
        return dao.getRequests();
    }
}
