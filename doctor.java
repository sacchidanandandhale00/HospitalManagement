package HospitalManagement;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class doctor {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/HospitalManagement?useSSL=false";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "root";

    private Connection openConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    public void addDoctor() {
        String sql = "INSERT INTO doctor (f_name, l_name, specialization, phone_no, fees) VALUES (?, ?, ?, ?, ?)";

        String firstName = Main.readText("First name: ");
        String lastName = Main.readText("Last name: ");
        String specialization = Main.readText("Specialization: ");
        long phone = Main.readLong("Phone number: ");
        int fees = Main.readInt("Consultation fee: ");

        try (Connection conn = openConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, firstName);
            stmt.setString(2, lastName);
            stmt.setString(3, specialization);
            stmt.setLong(4, phone);
            stmt.setInt(5, fees);

            int inserted = stmt.executeUpdate();
            System.out.println(inserted > 0 ? "Doctor added successfully." : "Failed to add doctor.");
        } catch (SQLException e) {
            System.err.println("Database error while adding doctor: " + e.getMessage());
        }
    }

    public void listDoctors() {
        String sql = "SELECT doctor_id, f_name, l_name, specialization, phone_no, fees FROM doctor";

        try (Connection conn = openConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            printDoctorTable(rs, "No doctor records found.");
        } catch (SQLException e) {
            System.err.println("Database error while listing doctors: " + e.getMessage());
        }
    }

    public void findDoctor() {
        int doctorId = Main.readInt("Enter Doctor ID to look up: ");
        String sql = "SELECT doctor_id, f_name, l_name, specialization, phone_no, fees FROM doctor WHERE doctor_id = ?";

        try (Connection conn = openConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, doctorId);
            try (ResultSet rs = stmt.executeQuery()) {
                printDoctorTable(rs, "No doctor found with ID " + doctorId + ".");
            }
        } catch (SQLException e) {
            System.err.println("Database error while searching doctor: " + e.getMessage());
        }
    }

    public void editDoctor() {
        int doctorId = Main.readInt("Enter Doctor ID to update: ");

        try (Connection conn = openConnection()) {
            if (!doctorExists(conn, doctorId)) {
                System.out.println("No doctor found with ID " + doctorId + ".");
                return;
            }

            int option;
            do {
                System.out.println();
                System.out.println("--- Edit Doctor #" + doctorId + " ---");
                System.out.println("  [1] First Name");
                System.out.println("  [2] Last Name");
                System.out.println("  [3] Specialization");
                System.out.println("  [4] Phone Number");
                System.out.println("  [5] Consultation Fee");
                System.out.println("  [6] Done");
                option = Main.readInt("Select field: ");

                switch (option) {
                    case 1 -> updateField(conn, doctorId, "f_name", Main.readText("New first name: "));
                    case 2 -> updateField(conn, doctorId, "l_name", Main.readText("New last name: "));
                    case 3 -> updateField(conn, doctorId, "specialization", Main.readText("New specialization: "));
                    case 4 -> updateField(conn, doctorId, "phone_no", Main.readLong("New phone number: "));
                    case 5 -> updateField(conn, doctorId, "fees", Main.readInt("New consultation fee: "));
                    case 6 -> System.out.println("Finished editing doctor.");
                    default -> System.out.println("Invalid option. Try again.");
                }
            } while (option != 6);
        } catch (SQLException e) {
            System.err.println("Database error while updating doctor: " + e.getMessage());
        }
    }

    public void removeDoctor() {
        int doctorId = Main.readInt("Enter Doctor ID to remove: ");
        String sql = "DELETE FROM doctor WHERE doctor_id = ?";

        try (Connection conn = openConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, doctorId);
            int deleted = stmt.executeUpdate();
            System.out.println(deleted > 0
                    ? "Doctor record deleted."
                    : "No doctor found with ID " + doctorId + ".");
        } catch (SQLException e) {
            System.err.println("Database error while deleting doctor: " + e.getMessage());
        }
    }

    public void filterBySpecialization() {
        String keyword = Main.readText("Enter specialization keyword: ");
        String sql = "SELECT doctor_id, f_name, l_name, specialization, phone_no, fees FROM doctor WHERE specialization LIKE ?";

        try (Connection conn = openConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + keyword + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                printDoctorTable(rs, "No doctors found matching '" + keyword + "'.");
            }
        } catch (SQLException e) {
            System.err.println("Database error while filtering doctors: " + e.getMessage());
        }
    }

    private boolean doctorExists(Connection conn, int doctorId) throws SQLException {
        String sql = "SELECT 1 FROM doctor WHERE doctor_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, doctorId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    private void updateField(Connection conn, int doctorId, String column, Object value) throws SQLException {
        String sql = "UPDATE doctor SET " + column + " = ? WHERE doctor_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setObject(1, value);
            stmt.setInt(2, doctorId);
            int updated = stmt.executeUpdate();
            System.out.println(updated > 0 ? "Record updated." : "No changes made.");
        }
    }

    private void printDoctorTable(ResultSet rs, String emptyMessage) throws SQLException {
        boolean headerPrinted = false;
        while (rs.next()) {
            if (!headerPrinted) {
                System.out.printf("%-10s %-14s %-14s %-18s %-15s %-8s%n",
                        "Doctor ID", "First Name", "Last Name", "Specialization", "Phone", "Fees");
                System.out.println("------------------------------------------------------------------------------------");
                headerPrinted = true;
            }
            System.out.printf("%-10d %-14s %-14s %-18s %-15d %-8d%n",
                    rs.getInt("doctor_id"),
                    rs.getString("f_name"),
                    rs.getString("l_name"),
                    rs.getString("specialization"),
                    rs.getLong("phone_no"),
                    rs.getInt("fees"));
        }
        if (!headerPrinted) {
            System.out.println(emptyMessage);
        }
    }
}
