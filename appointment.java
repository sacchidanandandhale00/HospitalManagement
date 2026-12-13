package HospitalManagement;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class appointment {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/HospitalManagement?useSSL=false";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "root";

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private static final String BASE_JOIN_QUERY =
            "SELECT a.appointment_id, p.f_name AS patient_name, d.f_name AS doctor_name, "
            + "d.specialization, a.appointment_date, a.appointment_time, a.status "
            + "FROM appointment a "
            + "INNER JOIN patient p ON a.patient_id = p.patient_id "
            + "INNER JOIN doctor d ON a.doctor_id = d.doctor_id";

    private Connection openConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    private LocalDate promptDate() {
        while (true) {
            String raw = Main.readText("Appointment date (dd-MM-yyyy): ");
            try {
                return LocalDate.parse(raw, DATE_FORMAT);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date. Please use dd-MM-yyyy (e.g. 25-12-2026).");
            }
        }
    }

    private LocalTime promptTime() {
        while (true) {
            String raw = Main.readText("Appointment time (HH:mm): ");
            try {
                return LocalTime.parse(raw, TIME_FORMAT);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid time. Please use 24-hour HH:mm (e.g. 14:30).");
            }
        }
    }

    public void scheduleAppointment() {
        int patientId = Main.readInt("Patient ID: ");
        int doctorId = Main.readInt("Doctor ID: ");
        LocalDate date = promptDate();
        LocalTime time = promptTime();

        String conflictSql = "SELECT 1 FROM appointment WHERE doctor_id = ? AND appointment_date = ? "
                + "AND appointment_time = ? AND status = 'scheduled'";
        String insertSql = "INSERT INTO appointment (patient_id, doctor_id, appointment_date, appointment_time) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection conn = openConnection();
             PreparedStatement conflictStmt = conn.prepareStatement(conflictSql)) {

            conflictStmt.setInt(1, doctorId);
            conflictStmt.setDate(2, Date.valueOf(date));
            conflictStmt.setTime(3, Time.valueOf(time));

            try (ResultSet rs = conflictStmt.executeQuery()) {
                if (rs.next()) {
                    System.out.println("Doctor is already booked at that date and time.");
                    return;
                }
            }

            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setInt(1, patientId);
                insertStmt.setInt(2, doctorId);
                insertStmt.setDate(3, Date.valueOf(date));
                insertStmt.setTime(4, Time.valueOf(time));

                int rows = insertStmt.executeUpdate();
                System.out.println(rows > 0
                        ? "Appointment scheduled successfully."
                        : "Could not schedule appointment. Verify the IDs and try again.");
            }
        } catch (SQLException e) {
            System.err.println("Database error while scheduling appointment: " + e.getMessage());
        }
    }

    public void listAppointments() {
        try (Connection conn = openConnection();
             PreparedStatement stmt = conn.prepareStatement(BASE_JOIN_QUERY);
             ResultSet rs = stmt.executeQuery()) {

            printAppointmentTable(rs, "No appointments scheduled.");
        } catch (SQLException e) {
            System.err.println("Database error while listing appointments: " + e.getMessage());
        }
    }

    public void findAppointment() {
        try (Connection conn = openConnection()) {
            int option;
            do {
                System.out.println();
                System.out.println("--- Search Appointments ---");
                System.out.println("  [1] By Appointment ID");
                System.out.println("  [2] By Patient ID");
                System.out.println("  [3] By Doctor ID");
                System.out.println("  [4] Back");
                option = Main.readInt("Select search filter: ");

                switch (option) {
                    case 1 -> queryById(conn, "a.appointment_id", Main.readInt("Appointment ID: "));
                    case 2 -> queryById(conn, "a.patient_id", Main.readInt("Patient ID: "));
                    case 3 -> queryById(conn, "a.doctor_id", Main.readInt("Doctor ID: "));
                    case 4 -> System.out.println("Returning to appointment menu...");
                    default -> System.out.println("Invalid option. Try again.");
                }
            } while (option != 4);
        } catch (SQLException e) {
            System.err.println("Database error while searching appointments: " + e.getMessage());
        }
    }

    public void editAppointment() {
        int appointmentId = Main.readInt("Enter Appointment ID to update: ");

        try (Connection conn = openConnection()) {
            if (!appointmentExists(conn, appointmentId)) {
                System.out.println("No appointment found with ID " + appointmentId + ".");
                return;
            }

            int option;
            do {
                System.out.println();
                System.out.println("--- Edit Appointment #" + appointmentId + " ---");
                System.out.println("  [1] Change Doctor");
                System.out.println("  [2] Reschedule Date");
                System.out.println("  [3] Reschedule Time");
                System.out.println("  [4] Update Status");
                System.out.println("  [5] Done");
                option = Main.readInt("Select field: ");

                switch (option) {
                    case 1 -> updateField(conn, appointmentId, "doctor_id", Main.readInt("New Doctor ID: "));
                    case 2 -> updateField(conn, appointmentId, "appointment_date", Date.valueOf(promptDate()));
                    case 3 -> updateField(conn, appointmentId, "appointment_time", Time.valueOf(promptTime()));
                    case 4 -> updateField(conn, appointmentId, "status", Main.readText("New status: "));
                    case 5 -> System.out.println("Finished editing appointment.");
                    default -> System.out.println("Invalid option. Try again.");
                }
            } while (option != 5);
        } catch (SQLException e) {
            System.err.println("Database error while updating appointment: " + e.getMessage());
        }
    }

    public void cancelAppointment() {
        int appointmentId = Main.readInt("Enter Appointment ID to cancel: ");
        String sql = "UPDATE appointment SET status = 'cancelled' WHERE appointment_id = ?";

        try (Connection conn = openConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, appointmentId);
            int updated = stmt.executeUpdate();
            System.out.println(updated > 0
                    ? "Appointment cancelled."
                    : "No appointment found with ID " + appointmentId + ".");
        } catch (SQLException e) {
            System.err.println("Database error while cancelling appointment: " + e.getMessage());
        }
    }

    private void queryById(Connection conn, String column, int id) throws SQLException {
        String sql = BASE_JOIN_QUERY + " WHERE " + column + " = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                printAppointmentTable(rs, "No matching appointments found.");
            }
        }
    }

    private boolean appointmentExists(Connection conn, int appointmentId) throws SQLException {
        String sql = "SELECT 1 FROM appointment WHERE appointment_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, appointmentId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    private void updateField(Connection conn, int appointmentId, String column, Object value) throws SQLException {
        String sql = "UPDATE appointment SET " + column + " = ? WHERE appointment_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setObject(1, value);
            stmt.setInt(2, appointmentId);
            int updated = stmt.executeUpdate();
            System.out.println(updated > 0 ? "Appointment updated." : "No changes made.");
        }
    }

    private void printAppointmentTable(ResultSet rs, String emptyMessage) throws SQLException {
        boolean headerPrinted = false;
        while (rs.next()) {
            if (!headerPrinted) {
                System.out.printf("%-16s %-15s %-15s %-18s %-14s %-12s %-12s%n",
                        "Appointment ID", "Patient", "Doctor", "Specialization", "Date", "Time", "Status");
                System.out.println("--------------------------------------------------------------------------------------------------------");
                headerPrinted = true;
            }
            System.out.printf("%-16d %-15s %-15s %-18s %-14s %-12s %-12s%n",
                    rs.getInt("appointment_id"),
                    rs.getString("patient_name"),
                    rs.getString("doctor_name"),
                    rs.getString("specialization"),
                    rs.getDate("appointment_date"),
                    rs.getTime("appointment_time"),
                    rs.getString("status"));
        }
        if (!headerPrinted) {
            System.out.println(emptyMessage);
        }
    }
}
