import java.sql.*;
import java.util.Scanner;

public class FlightBookingSystem {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/python";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "your_password";
    private static final String ADMIN_USER = "admin";
    private static final String ADMIN_PASS = "admin123";


    public static void main(String[] args) {
        try {
            initSchema();
            Scanner sc = new Scanner(System.in);

            System.out.println("Welcome to Flight Booking System");
            System.out.print("Enter username: ");
            String user = sc.nextLine();
            System.out.print("Enter password: ");
            String pass = sc.nextLine();

            if (user.equals(ADMIN_USER) && pass.equals(ADMIN_PASS)) {
                adminMenu(sc);
            } else {
                userMenu(sc);
            }

            sc.close();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static void adminMenu(Scanner sc) throws SQLException {
        while (true) {
            System.out.println("\n--- ADMIN MENU ---");
            System.out.println("1. Add Flight");
            System.out.println("2. View Flights");
            System.out.println("3. Exit");
            System.out.print("Choose option: ");
            int ch = sc.nextInt();
            sc.nextLine();

            switch (ch) {
                case 1 -> addFlight(sc);
                case 2 -> viewFlights();
                case 3 -> { return; }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    private static void userMenu(Scanner sc) throws SQLException {
        while (true) {
            System.out.println("\n--- USER MENU ---");
            System.out.println("1. View Flights");
            System.out.println("2. Book Flight");
            System.out.println("3. Exit");
            System.out.print("Choose option: ");
            int ch = sc.nextInt();
            sc.nextLine();

            switch (ch) {
                case 1 -> viewFlights();
                case 2 -> bookFlight(sc);
                case 3 -> { return; }
                default -> System.out.println("Invalid choice!");
            }
        }
    }


    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    private static void initSchema() throws SQLException {
        try (Connection con = getConnection(); Statement st = con.createStatement()) {
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS flights (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    flight_no VARCHAR(20),
                    source VARCHAR(50),
                    destination VARCHAR(50),
                    seats INT
                )
            """);

            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS bookings (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    flight_id INT,
                    passenger_name VARCHAR(100),
                    FOREIGN KEY (flight_id) REFERENCES flights(id)
                )
            """);
        }
    }

    private static void addFlight(Scanner sc) throws SQLException {
        System.out.print("Enter flight number: ");
        String fno = sc.nextLine();
        System.out.print("Enter source: ");
        String src = sc.nextLine();
        System.out.print("Enter destination: ");
        String dest = sc.nextLine();
        System.out.print("Enter seats: ");
        int seats = sc.nextInt();
        sc.nextLine();

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement("INSERT INTO flights (flight_no, source, destination, seats) VALUES (?,?,?,?)")) {
            ps.setString(1, fno);
            ps.setString(2, src);
            ps.setString(3, dest);
            ps.setInt(4, seats);
            ps.executeUpdate();
            System.out.println("Flight added successfully!");
        }
    }

    private static void viewFlights() throws SQLException {
        try (Connection con = getConnection(); Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM flights")) {
            System.out.println("\n--- Flights ---");
            while (rs.next()) {
                System.out.printf("ID: %d | Flight No: %s | From: %s | To: %s | Seats: %d%n",
                        rs.getInt("id"), rs.getString("flight_no"), rs.getString("source"),
                        rs.getString("destination"), rs.getInt("seats"));
            }
        }
    }

    private static void bookFlight(Scanner sc) throws SQLException {
        System.out.print("Enter flight ID to book: ");
        int fid = sc.nextInt();
        sc.nextLine();
        System.out.print("Enter your name: ");
        String pname = sc.nextLine();

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement("INSERT INTO bookings (flight_id, passenger_name) VALUES (?,?)")) {
            ps.setInt(1, fid);
            ps.setString(2, pname);
            ps.executeUpdate();
            System.out.println("Booking successful!");
        }
    }
}

