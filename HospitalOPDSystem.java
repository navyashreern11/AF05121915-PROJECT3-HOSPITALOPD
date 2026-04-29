package src;

import java.sql.*;
import java.util.Scanner;

public class HospitalOPDSystem {

    static final String URL = "jdbc:mysql://localhost:3306/hospital_db";
    static final String USER = "root";
    static final String PASS = "root";

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(URL, USER, PASS);

            while (true) {
                System.out.println("\n===== HOSPITAL OPD SYSTEM =====");
                System.out.println("1. Register Patient");
                System.out.println("2. Search Patient");
                System.out.println("3. Consultation Complete");
                System.out.println("4. View Queue");
                System.out.println("5. Exit");
                System.out.println("enter your choice");
                int choice = sc.nextInt();

                switch (choice) {
                    case 1 -> registerPatient(con);
                    case 2 -> searchPatient(con);
                    case 3 -> markConsulted(con);
                    case 4 -> viewQueue(con);
                    case 5 -> System.exit(0);
                }
            }

        } catch (Exception e) {
            System.out.println(e);
        }
    }

    // REGISTER PATIENT
    static void registerPatient(Connection con) throws Exception {

        sc.nextLine();

        System.out.print("Enter Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Age: ");
        int age = sc.nextInt();

        System.out.println("1.General 2.ENT 3.Cardiology");
        int choice = sc.nextInt();

        String dept = "";
        if (choice == 1) dept = "General";
        else if (choice == 2) dept = "ENT";
        else if (choice == 3) dept = "Cardiology";
        else {
            System.out.println("Invalid");
            return;
        }

        // generate token
        PreparedStatement count = con.prepareStatement(
            "SELECT COUNT(*) FROM patients WHERE department=?");
        count.setString(1, dept);

        ResultSet rs = count.executeQuery();
        rs.next();

        int num = rs.getInt(1) + 1;
        String token = dept.charAt(0) + String.valueOf(num);
        String time = (10 + num) + ":00 AM";

        PreparedStatement ps = con.prepareStatement(
            "INSERT INTO patients VALUES (?, ?, ?, ?, ?, ?)");

        ps.setString(1, token);
        ps.setString(2, name);
        ps.setInt(3, age);
        ps.setString(4, dept);
        ps.setString(5, time);
        ps.setString(6, "Waiting");

        ps.executeUpdate();

        System.out.println("✅ Registered");
        System.out.println("Token: " + token);
        System.out.println("Time: " + time);
    }

    // SEARCH
    static void searchPatient(Connection con) throws Exception {

        System.out.print("Enter Name or Token: ");
        String key = sc.next();

        PreparedStatement ps = con.prepareStatement(
            "SELECT * FROM patients WHERE token=? OR name=?");

        ps.setString(1, key);
        ps.setString(2, key);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            System.out.println("Found:");
            System.out.println(
                rs.getString("token") + " " +
                rs.getString("name") + " " +
                rs.getString("status"));
        } else {
            System.out.println("Not found");
        }
    }

    // MARK CONSULTED
    static void markConsulted(Connection con) throws Exception {

        System.out.print("Enter Token: ");
        String token = sc.next();

        PreparedStatement ps = con.prepareStatement(
            "UPDATE patients SET status='Consulted' WHERE token=?");

        ps.setString(1, token);

        int rows = ps.executeUpdate();

        if (rows > 0)
            System.out.println("✅ Updated");
        else
            System.out.println("❌ Token not found");
    }

    // VIEW QUEUE
    static void viewQueue(Connection con) throws Exception {

        Statement stmt = con.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT * FROM patients");

        while (rs.next()) {
            System.out.println(
                rs.getString("department") + " | " +
                rs.getString("token") + " | " +
                rs.getString("name") + " | " +
                rs.getString("status"));
        }
    }
}

	