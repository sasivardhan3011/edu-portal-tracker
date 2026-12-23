
import java.sql.Connection;

public class TestConnection {

    public static void main(String[] args) {

        System.out.println("Starting EduTrack...");

        Connection connection = DBConnection.getConnection();

        if (connection != null) {
            System.out.println("EduTrack is ready!");

            try {
                connection.close();
                System.out.println("Database connection closed.");
            } catch (Exception e) {
                e.printStackTrace();
            }

        } else {
            System.out.println("Database connection failed.");
        }
    }
}
