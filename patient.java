package HospitalManagement;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class patient {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/HospitalManagement?useSSL=false";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "root";

    private Connection openConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    public void addPatient() {
        String sql = "INSERT INTO patient (f_name, l_name, age, gender, phone_no, disease) VALUES (?, ?, ?, ?, ?, ?)";

        String firstName = Main.readText("First name: ");
        String lastName = Main.readText("Last name: ");
        int age = Main.readInt("Age: ");
        String gender = Main.readText("Gender: ");
        long phone = Main.readLong("Phone number: ");
        String disease = Main.readText("Suspected condition / disease: ");

        try (Connection conn = openConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, firstName);
            stmt.setString(2, lastName);
            stmt.setInt(3, age);
            stmt.setString(4, gender);
            stmt.setLong(5, phone);
            stmt.setString(6, disease);

            int inserted = stmt.executeUpdate();
            System.out.println(inserted > 0 ? "Patient registered successfully." : "Failed to register patient.");
        } catch (SQLException e) {
            System.err.println("Database error while adding patient: " + e.getMessage());
        }
    }

    public void listPatients() {
        String sql = "SELECT patient_id, f_name, l_name, age, gender, phone_no, disease FROM patient";

        try (Connection conn = openConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            printPatientHeader(true);
            boolean anyFound = false;
            while (rs.next()) {
                anyFound = true;
                printPatientRow(rs, true);
            }
            if (!anyFound) {
                System.out.println("No patient records found.");
            }
        } catch (SQLException e) {
            System.err.println("Database error while listing patients: " + e.getMessage());
        }
    }

    public void findPatient() {
        int patientId = Main.readInt("Enter Patient ID to look up: ");
        String sql = "SELECT patient_id, f_name, l_name, age, gender, disease FROM patient WHERE patient_id = ?";

        try (Connection conn = openConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, patientId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    System.out.println("Record found:");
                    printPatientHeader(false);
                    printPatientRow(rs, false);
                } else {
                    System.out.println("No patient found with ID " + patientId + ".");
                }
            }
        } catch (SQLException e) {
            System.err.println("Database error while searching patient: " + e.getMessage());
        }
    }

    public void editPatient() {
        int patientId = Main.readInt("Enter Patient ID to update: ");

        try (Connection conn = openConnection()) {
            if (!patientExists(conn, patientId)) {
                System.out.println("No patient found with ID " + patientId + ".");
                return;
            }

            int option;
            do {
                System.out.println();
                System.out.println("--- Edit Patient #" + patientId + " ---");
                System.out.println("  [1] First Name");
                System.out.println("  [2] Last Name");
                System.out.println("  [3] Age");
                System.out.println("  [4] Phone Number");
                System.out.println("  [5] Disease");
                System.out.println("  [6] Done");
                option = Main.readInt("Select field: ");

                switch (option) {
                    case 1 -> updateField(conn, patientId, "f_name", Main.readText("New first name: "));
                    case 2 -> updateField(conn, patientId, "l_name", Main.readText("New last name: "));
                    case 3 -> updateField(conn, patientId, "age", Main.readInt("New age: "));
                    case 4 -> updateField(conn, patientId, "phone_no", Main.readLong("New phone number: "));
                    case 5 -> updateField(conn, patientId, "disease", Main.readText("New disease: "));
                    case 6 -> System.out.println("Finished editing patient.");
                    default -> System.out.println("Invalid option. Try again.");
                }
            } while (option != 6);
        } catch (SQLException e) {
            System.err.println("Database error while updating patient: " + e.getMessage());
        }
    }

    public void removePatient() {
        int patientId = Main.readInt("Enter Patient ID to remove: ");
        String sql = "DELETE FROM patient WHERE patient_id = ?";

        try (Connection conn = openConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, patientId);
            int deleted = stmt.executeUpdate();
            System.out.println(deleted > 0
                    ? "Patient record deleted."
                    : "No patient found with ID " + patientId + ".");
        } catch (SQLException e) {
            System.err.println("Database error while deleting patient: " + e.getMessage());
        }
    }

    private boolean patientExists(Connection conn, int patientId) throws SQLException {
        String sql = "SELECT 1 FROM patient WHERE patient_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, patientId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    private void updateField(Connection conn, int patientId, String column, Object value) throws SQLException {
        String sql = "UPDATE patient SET " + column + " = ? WHERE patient_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setObject(1, value);
            stmt.setInt(2, patientId);
            int updated = stmt.executeUpdate();
            System.out.println(updated > 0 ? "Record updated." : "No changes made.");
        }
    }

    private void printPatientHeader(boolean includePhone) {
        if (includePhone) {
            System.out.printf("%-10s %-14s %-14s %-6s %-10s %-15s %-20s%n",
                    "ID", "First Name", "Last Name", "Age", "Gender", "Phone", "Disease");
            System.out.println("---------------------------------------------------------------------------------------------");
        } else {
            System.out.printf("%-10s %-14s %-14s %-6s %-10s %-20s%n",
                    "ID", "First Name", "Last Name", "Age", "Gender", "Disease");
            System.out.println("-----------------------------------------------------------------------------");
        }
    }

    private void printPatientRow(ResultSet rs, boolean includePhone) throws SQLException {
        if (includePhone) {
            System.out.printf("%-10d %-14s %-14s %-6d %-10s %-15d %-20s%n",
                    rs.getInt("patient_id"),
                    rs.getString("f_name"),
                    rs.getString("l_name"),
                    rs.getInt("age"),
                    rs.getString("gender"),
                    rs.getLong("phone_no"),
                    rs.getString("disease"));
        } else {
            System.out.printf("%-10d %-14s %-14s %-6d %-10s %-20s%n",
                    rs.getInt("patient_id"),
                    rs.getString("f_name"),
                    rs.getString("l_name"),
                    rs.getInt("age"),
                    rs.getString("gender"),
                    rs.getString("disease"));
        }
    }
}
