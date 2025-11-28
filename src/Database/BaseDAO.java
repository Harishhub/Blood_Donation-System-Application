package database;

import java.sql.Connection;

public abstract class BaseDAO {
    protected Connection conn;

    public BaseDAO() {
        conn = DBConnection.getConnection();
    }
}
