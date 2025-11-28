package database.dao;

import database.BaseDAO;
import database.models.User;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class UserDAO extends BaseDAO {

    
   public List<User> getAllUsers() {
    List<User> users = new ArrayList<>();

    String sql = "SELECT id, name, email, role, status FROM users";

    try (PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {

            User user = new User();  

            user.setId(rs.getInt("id"));
            user.setName(rs.getString("name"));
            user.setEmail(rs.getString("email"));
            user.setRole(rs.getString("role"));
            user.setStatus(rs.getString("status"));

            users.add(user);
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return users;
}

}