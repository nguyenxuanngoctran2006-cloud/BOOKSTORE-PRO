package Main;

import java.sql.Connection;
import Database.DBConnection;

public class TestDB {
    public static void main(String[] args) {
        Connection con = DBConnection.getConnection();

        if (con != null) {
            System.out.println("Database hoạt động OK");
        } else {
            System.out.println("Kết nối thất bại");
        }
    }
}
