import java.sql.*;
import java.util.Scanner;

public class Main {

    static Connection con;

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/disaster_db",
                    "root",
                    "your_password"
            );

            Scanner sc = new Scanner(System.in);

            while (true) {
                System.out.println("\n--- Disaster Rescue System ---");
                System.out.println("1. Add Disaster");
                System.out.println("2. View Disasters");
                System.out.println("3. Add Rescue Team");
                System.out.println("4. View Rescue Teams");
                System.out.println("5. Assign Team to Disaster");
                System.out.println("6. View Assigned Operations");
                System.out.println("7. Exit");

                System.out.print("Enter your choice: ");
                int choice = sc.nextInt();

                switch (choice) {
                    case 1: addDisaster(sc); break;
                    case 2: viewDisasters(); break;
                    case 3: addTeam(sc); break;
                    case 4: viewTeams(); break;
                    case 5: assignTeam(sc); break;
                    case 6: viewOperations(); break;
                    case 7:
                        con.close();
                        System.out.println("Exited successfully!");
                        return;
                    default:
                        System.out.println("Invalid choice!");
                }
            }

        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // 🔹 Add Disaster
    static void addDisaster(Scanner sc) throws Exception {
        sc.nextLine();

        System.out.print("Enter Disaster Type: ");
        String type = sc.nextLine().toUpperCase();

        System.out.print("Enter Location: ");
        String location = sc.nextLine();

        System.out.print("Enter Date (YYYY-MM-DD): ");
        String date = sc.nextLine();

        PreparedStatement ps = con.prepareStatement(
                "INSERT INTO disasters(type, location, date) VALUES (?, ?, ?)"
        );

        ps.setString(1, type);
        ps.setString(2, location);
        ps.setString(3, date);

        ps.executeUpdate();
        System.out.println("Disaster added successfully!");
    }

    // 🔹 View Disasters
    static void viewDisasters() throws Exception {
        Statement stmt = con.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT * FROM disasters ORDER BY date");

        System.out.println("\n--- Disasters ---");

        while (rs.next()) {
            System.out.println(
                    rs.getInt("id") + " | " +
                            rs.getString("type") + " | " +
                            rs.getString("location") + " | " +
                            rs.getDate("date")
            );
        }
    }

    // 🔹 Add Rescue Team
    static void addTeam(Scanner sc) throws Exception {
        sc.nextLine();

        System.out.print("Enter Team Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Number of Members: ");
        int members = sc.nextInt();

        PreparedStatement ps = con.prepareStatement(
                "INSERT INTO teams(name, members) VALUES (?, ?)"
        );

        ps.setString(1, name);
        ps.setInt(2, members);

        ps.executeUpdate();
        System.out.println("Rescue Team added successfully!");
    }

    // 🔹 View Rescue Teams
    static void viewTeams() throws Exception {
        Statement stmt = con.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT * FROM teams");

        System.out.println("\n--- Rescue Teams ---");

        while (rs.next()) {
            System.out.println(
                    rs.getInt("id") + " | " +
                            rs.getString("name") + " | Members: " +
                            rs.getInt("members")
            );
        }
    }

    // 🔥 Assign Team (Improved Logic)
    static void assignTeam(Scanner sc) throws Exception {

        Statement stmt = con.createStatement();

        // Available disasters (not assigned)
        System.out.println("\nAvailable Disasters:");
        ResultSet d = stmt.executeQuery(
                "SELECT * FROM disasters WHERE id NOT IN (SELECT disaster_id FROM operations)"
        );

        boolean hasDisaster = false;

        while (d.next()) {
            hasDisaster = true;
            System.out.println(d.getInt("id") + " | " +
                    d.getString("type") + " | " +
                    d.getString("location"));
        }

        if (!hasDisaster) {
            System.out.println("⚠️ All disasters already have assigned rescue teams!");
            return;
        }

        System.out.print("Enter Disaster ID: ");
        int disasterId = sc.nextInt();

        // Available teams (not assigned)
        System.out.println("\nAvailable Rescue Teams:");
        ResultSet t = stmt.executeQuery(
                "SELECT * FROM teams WHERE id NOT IN (SELECT team_id FROM operations)"
        );

        boolean hasTeam = false;

        while (t.next()) {
            hasTeam = true;
            System.out.println(t.getInt("id") + " | " +
                    t.getString("name"));
        }

        if (!hasTeam) {
            System.out.println("⚠️ Rescue team shortage! No teams available.");
            return;
        }

        System.out.print("Enter Team ID: ");
        int teamId = sc.nextInt();

        PreparedStatement ps = con.prepareStatement(
                "INSERT INTO operations(disaster_id, team_id, status) VALUES (?, ?, ?)"
        );

        ps.setInt(1, disasterId);
        ps.setInt(2, teamId);
        ps.setString(3, "ONGOING");

        ps.executeUpdate();

        System.out.println("✅ Rescue Team assigned successfully!");
    }

    // 🔹 View Operations
    static void viewOperations() throws Exception {
        Statement stmt = con.createStatement();

        ResultSet rs = stmt.executeQuery(
                "SELECT o.id, d.type, d.location, t.name, o.status " +
                        "FROM operations o " +
                        "JOIN disasters d ON o.disaster_id = d.id " +
                        "JOIN teams t ON o.team_id = t.id"
        );

        System.out.println("\n--- Assigned Operations ---");

        while (rs.next()) {
            System.out.println(
                    "Operation ID: " + rs.getInt("id") +
                            " | Disaster: " + rs.getString("type") +
                            " | Location: " + rs.getString("location") +
                            " | Team: " + rs.getString("name") +
                            " | Status: " + rs.getString("status")
            );
        }
    }
}