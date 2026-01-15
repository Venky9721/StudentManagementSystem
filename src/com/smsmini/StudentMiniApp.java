package com.smsmini;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class StudentMiniApp {
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n--- Student Management (JDBC CRUD) ---");
            System.out.println("1) Add Student");
            System.out.println("2) View All Students");
            System.out.println("3) Search Student by ID");
            System.out.println("4) Update Student by ID");
            System.out.println("5) Delete Student by ID");
            System.out.println("0) Exit");
            System.out.print("Choose: ");

            int choice = Integer.parseInt(sc.nextLine());

            switch (choice) {
                case 1 -> addStudent();
                case 2 -> viewAllStudents();
                case 3 -> searchStudentById();
                case 4 -> updateStudentById();
                case 5 -> deleteStudentById();
                case 0 -> { System.out.println("Bye!"); return; }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    // CREATE (INSERT)
    static void addStudent() {
        try {
            System.out.print("Name: ");
            String name = sc.nextLine();
            System.out.print("Dept: ");
            String dept = sc.nextLine();
            System.out.print("Year: ");
            int year = Integer.parseInt(sc.nextLine());

            String sql = "INSERT INTO students(name, dept, year) VALUES(?,?,?)";

            try (Connection con = DBUtil.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, name);
                ps.setString(2, dept);
                ps.setInt(3, year);

                int rows = ps.executeUpdate();
                System.out.println(rows > 0 ? "✅ Student Added" : "❌ Failed");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // READ (SELECT ALL)
    static void viewAllStudents() {
        String sql = "SELECT id, name, dept, year FROM students ORDER BY id";

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\nID | NAME | DEPT | YEAR");
            System.out.println("------------------------");

            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.println(
                        rs.getInt("id") + " | " +
                        rs.getString("name") + " | " +
                        rs.getString("dept") + " | " +
                        rs.getInt("year")
                );
            }
            if (!found) System.out.println("No students found.");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // READ (SELECT BY ID)
    static void searchStudentById() {
        try {
            System.out.print("Enter ID: ");
            int id = Integer.parseInt(sc.nextLine());

            String sql = "SELECT id, name, dept, year FROM students WHERE id=?";

            try (Connection con = DBUtil.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, id);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("✅ Found: " +
                                rs.getInt("id") + " | " +
                                rs.getString("name") + " | " +
                                rs.getString("dept") + " | " +
                                rs.getInt("year"));
                    } else {
                        System.out.println("❌ Student not found.");
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // UPDATE
    static void updateStudentById() {
        try {
            System.out.print("Enter ID to update: ");
            int id = Integer.parseInt(sc.nextLine());

            // 1) Check if student exists
            String checkSql = "SELECT id FROM students WHERE id=?";
            try (Connection con = DBUtil.getConnection();
                 PreparedStatement checkPs = con.prepareStatement(checkSql)) {

                checkPs.setInt(1, id);
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("❌ Student not found.");
                        return;
                    }
                }

                // 2) Take new details
                System.out.print("New Name: ");
                String name = sc.nextLine();
                System.out.print("New Dept: ");
                String dept = sc.nextLine();
                System.out.print("New Year: ");
                int year = Integer.parseInt(sc.nextLine());

                // 3) Update
                String sql = "UPDATE students SET name=?, dept=?, year=? WHERE id=?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, name);
                    ps.setString(2, dept);
                    ps.setInt(3, year);
                    ps.setInt(4, id);

                    int rows = ps.executeUpdate();
                    System.out.println(rows > 0 ? "✅ Updated" : "❌ Update Failed");
                }
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // DELETE
    static void deleteStudentById() {
        try {
            System.out.print("Enter ID to delete: ");
            int id = Integer.parseInt(sc.nextLine());

            String sql = "DELETE FROM students WHERE id=?";

            try (Connection con = DBUtil.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, id);
                int rows = ps.executeUpdate();

                System.out.println(rows > 0 ? "✅ Deleted" : "❌ ID not found");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
