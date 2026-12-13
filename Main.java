package HospitalManagement;

import java.util.Scanner;

public class Main {
    private static final Scanner input = new Scanner(System.in);

    public static String readText(String prompt) {
        System.out.print(prompt);
        return input.nextLine().trim();
    }

    public static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = input.nextLine().trim();
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please try again.");
            }
        }
    }

    public static long readLong(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = input.nextLine().trim();
            try {
                return Long.parseLong(raw);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please try again.");
            }
        }
    }

    private static void printMenuHeader(String title) {
        System.out.println();
        System.out.println("+----------------------------------------+");
        System.out.printf("| %-38s |%n", title);
        System.out.println("+----------------------------------------+");
    }

    private static int readMenuChoice() {
        System.out.println("------------------------------------------");
        return readInt("Select an option: ");
    }

    private static void managePatients() {
        patient patientService = new patient();
        int choice;

        do {
            printMenuHeader("PATIENT RECORDS");
            System.out.println("  [1] Add New Patient");
            System.out.println("  [2] List All Patients");
            System.out.println("  [3] Find Patient");
            System.out.println("  [4] Edit Patient Info");
            System.out.println("  [5] Remove Patient");
            System.out.println("  [6] Back to Main Menu");
            choice = readMenuChoice();

            switch (choice) {
                case 1 -> patientService.addPatient();
                case 2 -> patientService.listPatients();
                case 3 -> patientService.findPatient();
                case 4 -> patientService.editPatient();
                case 5 -> patientService.removePatient();
                case 6 -> System.out.println("Returning to main menu...");
                default -> System.out.println("Unknown option (" + choice + "). Try again.");
            }
        } while (choice != 6);
    }

    private static void manageDoctors() {
        doctor doctorService = new doctor();
        int choice;

        do {
            printMenuHeader("DOCTOR DIRECTORY");
            System.out.println("  [1] Add New Doctor");
            System.out.println("  [2] List All Doctors");
            System.out.println("  [3] Find Doctor");
            System.out.println("  [4] Edit Doctor Details");
            System.out.println("  [5] Remove Doctor Record");
            System.out.println("  [6] Filter by Specialization");
            System.out.println("  [7] Back to Main Menu");
            choice = readMenuChoice();

            switch (choice) {
                case 1 -> doctorService.addDoctor();
                case 2 -> doctorService.listDoctors();
                case 3 -> doctorService.findDoctor();
                case 4 -> doctorService.editDoctor();
                case 5 -> doctorService.removeDoctor();
                case 6 -> doctorService.filterBySpecialization();
                case 7 -> System.out.println("Returning to main menu...");
                default -> System.out.println("Unknown option (" + choice + "). Try again.");
            }
        } while (choice != 7);
    }

    private static void manageAppointments() {
        appointment appointmentService = new appointment();
        int choice;

        do {
            printMenuHeader("APPOINTMENT SCHEDULER");
            System.out.println("  [1] Schedule Appointment");
            System.out.println("  [2] View Appointments");
            System.out.println("  [3] Find Appointment");
            System.out.println("  [4] Update Appointment Details");
            System.out.println("  [5] Cancel Appointment");
            System.out.println("  [6] Back to Main Menu");
            choice = readMenuChoice();

            switch (choice) {
                case 1 -> appointmentService.scheduleAppointment();
                case 2 -> appointmentService.listAppointments();
                case 3 -> appointmentService.findAppointment();
                case 4 -> appointmentService.editAppointment();
                case 5 -> appointmentService.cancelAppointment();
                case 6 -> System.out.println("Returning to main menu...");
                default -> System.out.println("Unknown option (" + choice + "). Try again.");
            }
        } while (choice != 6);
    }

    public static void main(String[] args) {
        int choice;

        do {
            printMenuHeader("HOSPITAL MANAGEMENT SYSTEM");
            System.out.println("  [1] Patients");
            System.out.println("  [2] Doctors");
            System.out.println("  [3] Appointments");
            System.out.println("  [4] Exit");
            choice = readMenuChoice();

            switch (choice) {
                case 1 -> managePatients();
                case 2 -> manageDoctors();
                case 3 -> manageAppointments();
                case 4 -> System.out.println("Exiting system. Goodbye!");
                default -> System.out.println("Unknown option (" + choice + "). Try again.");
            }
        } while (choice != 4);

        input.close();
    }
}
