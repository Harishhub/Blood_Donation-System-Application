package services;

import database.dao.UserDAO;
import database.models.User;
import java.util.List;

public class UserService {

    private final UserDAO dao = new UserDAO();

    public List<User> login() {
        return dao.getAllUsers();
    }
}