package clinic;

import java.sql.*;
import java.util.*;

public class DoctorDao {
    public static List<Map<String, String>> all() throws SQLException {
        List<Map<String, String>> doctors = new ArrayList<>();
        try (Connection con = Db.connect();
             PreparedStatement ps = con.prepareStatement("SELECT id, name, specialty FROM doctors ORDER BY name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                doctors.add(Map.of("id", rs.getString("id"), "name", rs.getString("name"),
                        "specialty", rs.getString("specialty")));
            }
        }
        return doctors;
    }
}
