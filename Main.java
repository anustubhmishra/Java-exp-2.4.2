import java.sql.*;
import java.util.Scanner;

public class Main {
    private static final String URL = "jdbc:mysql://localhost:3306/testdb";
    private static final String USER = "root";
    private static final String PASS = "password";

    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             Scanner sc = new Scanner(System.in)) {
            
            conn.setAutoCommit(false); // Enable transaction management

            while (true) {
                System.out.println("\n--- Product CRUD Menu ---");
                System.out.println("1. Create Product");
                System.out.println("2. Read Products");
                System.out.println("3. Update Product");
                System.out.println("4. Delete Product");
                System.out.println("5. Exit");
                System.out.print("Choose option: ");
                int choice = sc.nextInt();

                switch (choice) {
                    case 1:
                        System.out.print("Enter ProductID: ");
                        int pid = sc.nextInt();
                        sc.nextLine();
                        System.out.print("Enter ProductName: ");
                        String pname = sc.nextLine();
                        System.out.print("Enter Price: ");
                        double price = sc.nextDouble();
                        System.out.print("Enter Quantity: ");
                        int qty = sc.nextInt();

                        try (PreparedStatement ps = conn.prepareStatement(
                                "INSERT INTO Product VALUES (?, ?, ?, ?)")) {
                            ps.setInt(1, pid);
                            ps.setString(2, pname);
                            ps.setDouble(3, price);
                            ps.setInt(4, qty);
                            ps.executeUpdate();
                            conn.commit();
                            System.out.println("Product inserted successfully.");
                        } catch (SQLException e) {
                            conn.rollback();
                            e.printStackTrace();
                        }
                        break;

                    case 2:
                        try (Statement stmt = conn.createStatement();
                             ResultSet rs = stmt.executeQuery("SELECT * FROM Product")) {
                            System.out.println("ProductID | Name | Price | Quantity");
                            while (rs.next()) {
                                System.out.println(rs.getInt(1) + " | " +
                                        rs.getString(2) + " | " +
                                        rs.getDouble(3) + " | " +
                                        rs.getInt(4));
                            }
                        }
                        break;

                    case 3:
                        System.out.print("Enter ProductID to update: ");
                        int upid = sc.nextInt();
                        sc.nextLine();
                        System.out.print("Enter new ProductName: ");
                        String newName = sc.nextLine();
                        System.out.print("Enter new Price: ");
                        double newPrice = sc.nextDouble();
                        System.out.print("Enter new Quantity: ");
                        int newQty = sc.nextInt();

                        try (PreparedStatement ps = conn.prepareStatement(
                                "UPDATE Product SET ProductName=?, Price=?, Quantity=? WHERE ProductID=?")) {
                            ps.setString(1, newName);
                            ps.setDouble(2, newPrice);
                            ps.setInt(3, newQty);
                            ps.setInt(4, upid);
                            int rows = ps.executeUpdate();
                            if (rows > 0) {
                                conn.commit();
                                System.out.println("Product updated.");
                            } else {
                                System.out.println("Product not found.");
                            }
                        } catch (SQLException e) {
                            conn.rollback();
                            e.printStackTrace();
                        }
                        break;

                    case 4:
                        System.out.print("Enter ProductID to delete: ");
                        int delid = sc.nextInt();
                        try (PreparedStatement ps = conn.prepareStatement(
                                "DELETE FROM Product WHERE ProductID=?")) {
                            ps.setInt(1, delid);
                            int rows = ps.executeUpdate();
                            if (rows > 0) {
                                conn.commit();
                                System.out.println("Product deleted.");
                            } else {
                                System.out.println("Product not found.");
                            }
                        } catch (SQLException e) {
                            conn.rollback();
                            e.printStackTrace();
                        }
                        break;

                    case 5:
                        conn.close();
                        System.out.println("Exiting...");
                        return;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
