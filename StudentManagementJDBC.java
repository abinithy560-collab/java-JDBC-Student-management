import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class StudentManagementJDBC {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/student_db?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "your_mysql_password";

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL JDBC Driver not found. Add mysql-connector-j JAR to classpath.");
            return;
        }

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("Connected to MySQL database successfully!");
            boolean running = true;

            while (running) {
                printMenu();
                System.out.print("Choose an option: ");
                String choice = scanner.nextLine().trim();

                switch (choice) {
                    case "1": addStudent(conn, scanner); break;
                    case "2": viewAllStudents(conn); break;
                    case "3": findStudentById(conn, scanner); break;
                    case "4": updateStudent(conn, scanner); break;
                    case "5": deleteStudent(conn, scanner); break;
                    case "6":
                        running = false;
                        System.out.println("Exiting application. Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid choice. Enter 1 to 6.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private static void printMenu() {
        System.out.println("\n=== STUDENT MANAGEMENT SYSTEM (JDBC) ===");
        System.out.println("1. Add Student");
        System.out.println("2. View All Students");
        System.out.println("3. Search Student by ID");
        System.out.println("4. Update Student Course & Marks");
        System.out.println("5. Delete Student by ID");
        System.out.println("6. Exit");
    }

    private static void addStudent(Connection conn, Scanner scanner) {
        System.out.print("Enter Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Enter Course: ");
        String course = scanner.nextLine().trim();

        int marks;
        try {
            System.out.print("Enter Marks (0-100): ");
            marks = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Marks must be a valid integer.");
            return;
        }

        String sql = "INSERT INTO students (name, email, course, marks) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, email);
            pstmt.setString(3, course);
            pstmt.setInt(4, marks);
            int rows = pstmt.executeUpdate();
            System.out.println(rows > 0 ? "Student added successfully!" : "Failed to add student.");
        } catch (SQLException e) {
            System.out.println("Error inserting student: " + e.getMessage());
        }
    }

    private static void viewAllStudents(Connection conn) {
        String sql = "SELECT id, name, email, course, marks FROM students ORDER BY id";
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            System.out.println("\nID | Name | Email | Course | Marks");
            System.out.println("--------------------------------------------------------");
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("%d | %s | %s | %s | %d%n",
                        rs.getInt("id"), rs.getString("name"),
                        rs.getString("email"), rs.getString("course"), rs.getInt("marks"));
            }
            if (!found) System.out.println("No student records found.");
        } catch (SQLException e) {
            System.out.println("Error fetching students: " + e.getMessage());
        }
    }

    private static void findStudentById(Connection conn, Scanner scanner) {
        int id;
        try {
            System.out.print("Enter Student ID: ");
            id = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID.");
            return;
        }

        String sql = "SELECT id, name, email, course, marks FROM students WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    System.out.printf("Found -> ID: %d | Name: %s | Email: %s | Course: %s | Marks: %d%n",
                            rs.getInt("id"), rs.getString("name"),
                            rs.getString("email"), rs.getString("course"), rs.getInt("marks"));
                } else {
                    System.out.println("Student not found with ID " + id);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error searching student: " + e.getMessage());
        }
    }

    private static void updateStudent(Connection conn, Scanner scanner) {
        try {
            System.out.print("Enter Student ID to update: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Enter New Course: ");
            String course = scanner.nextLine().trim();
            System.out.print("Enter New Marks (0-100): ");
            int marks = Integer.parseInt(scanner.nextLine().trim());

            String sql = "UPDATE students SET course = ?, marks = ? WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, course);
                pstmt.setInt(2, marks);
                pstmt.setInt(3, id);
                int rows = pstmt.executeUpdate();
                System.out.println(rows > 0 ? "Student record updated!" : "No record updated. Check ID.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid numeric input.");
        } catch (SQLException e) {
            System.out.println("Error updating student: " + e.getMessage());
        }
    }

    private static void deleteStudent(Connection conn, Scanner scanner) {
        try {
            System.out.print("Enter Student ID to delete: ");
            int id = Integer.parseInt(scanner.nextLine().trim());

            String sql = "DELETE FROM students WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                int rows = pstmt.executeUpdate();
                System.out.println(rows > 0 ? "Student deleted successfully!" : "No record found with ID " + id);
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid ID.");
        } catch (SQLException e) {
            System.out.println("Error deleting student: " + e.getMessage());
        }
    }
}
