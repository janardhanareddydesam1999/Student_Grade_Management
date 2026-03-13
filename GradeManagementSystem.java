import java.sql.*;
import java.util.Scanner;


public class GradeManagementSystem {
    private static Connection connection;
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            // Connect to the database
            String url = "jdbc:mysql://localhost:3306/studentdb";
            String username = "root";
            String password = "45454545";
            connection = DriverManager.getConnection(url, username, password);

            // Create table if not exists
            createTable();

            // Main menu
            while (true) {
                displayMenu();
                int choice = scanner.nextInt();
                scanner.nextLine(); // Consume newline

                switch (choice) {
                    case 1:
                        addStudent();
                        break;
                    case 2:
                        updateStudent();
                        break;
                    case 3:
                        deleteStudent();
                        break;
                    case 4:
                        displayStudentList();
                        break;
                    case 5:
                        displayStatistics();
                        break;
                    case 6:
                        System.out.println("Exiting Grade Management System. Goodbye!");
                        System.exit(0);
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (connection != null) {
                    connection.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private static void displayMenu() {
        System.out.println("\nGrade Management System Menu:");
        System.out.println("1. Add Student");
        System.out.println("2. Update Student");
        System.out.println("3. Delete Student");
        System.out.println("4. Display Student List");
        System.out.println("5. Display Statistics");
        System.out.println("6. Exit");
        System.out.print("Enter your choice: ");
    }

    private static void addStudent() throws SQLException {
        System.out.print("Enter student name: ");
        String name = scanner.nextLine();
        System.out.print("Enter student grade: ");
        double grade = scanner.nextDouble();
        scanner.nextLine(); // Consume newline

        String sql = "INSERT INTO students (name, grade) VALUES (?, ?)";
        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setString(1, name);
        statement.setDouble(2, grade);
        int rowsInserted = statement.executeUpdate();
        if (rowsInserted > 0) {
            System.out.println("Student added successfully.");
        }
    }

    private static void updateStudent() throws SQLException {
        System.out.print("Enter student ID to update: ");
        int id = scanner.nextInt();
        scanner.nextLine(); // Consume newline
        System.out.print("Enter new grade: ");
        double grade = scanner.nextDouble();
        scanner.nextLine(); // Consume newline

        String sql = "UPDATE students SET grade = ? WHERE id = ?";
        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setDouble(1, grade);
        statement.setInt(2, id);
        int rowsUpdated = statement.executeUpdate();
        if (rowsUpdated > 0) {
            System.out.println("Student updated successfully.");
        } else {
            System.out.println("No student found with ID: " + id);
        }
    }

    private static void deleteStudent() throws SQLException {
        System.out.print("Enter student ID to delete: ");
        int id = scanner.nextInt();
        scanner.nextLine(); // Consume newline

        String sql = "DELETE FROM students WHERE id = ?";
        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setInt(1, id);
        int rowsDeleted = statement.executeUpdate();
        if (rowsDeleted > 0) {
            System.out.println("Student deleted successfully.");
        } else {
            System.out.println("No student found with ID: " + id);
        }
    }

    private static void displayStudentList() throws SQLException {
        String sql = "SELECT * FROM students";
        Statement statement = connection.createStatement();
        ResultSet resultSet = statement.executeQuery(sql);
        System.out.println("\nStudent List:");
        while (resultSet.next()) {
            int id = resultSet.getInt("id");
            String name = resultSet.getString("name");
            double grade = resultSet.getDouble("grade");
            System.out.println("ID: " + id + ", Name: " + name + ", Grade: " + grade);
        }
    }

    private static void displayStatistics() throws SQLException {
        String sql = "SELECT AVG(grade) AS average_grade, MAX(grade) AS highest_grade, MIN(grade) AS lowest_grade FROM students";
        Statement statement = connection.createStatement();
        ResultSet resultSet = statement.executeQuery(sql);
        if (resultSet.next()) {
            double averageGrade = resultSet.getDouble("average_grade");
            double highestGrade = resultSet.getDouble("highest_grade");
            double lowestGrade = resultSet.getDouble("lowest_grade");
            System.out.println("\nStatistics:");
            System.out.println("Average Grade: " + averageGrade);
            System.out.println("Highest Grade: " + highestGrade);
            System.out.println("Lowest Grade: " + lowestGrade);
        }
    }

    private static void createTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS students (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "name VARCHAR(255) NOT NULL," +
                "grade DOUBLE NOT NULL)";
        Statement statement = connection.createStatement();
        statement.execute(sql);
    }
}
