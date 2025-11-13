import java.sql.*;
import java.util.*;

public class LibraryBackend {
    private Connection con;

    public LibraryBackend() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        con = DriverManager.getConnection("jdbc:mysql://localhost:3306/library", "root", "");
    }

    // Admin Login
    public boolean login(String username, String password) throws Exception {
        PreparedStatement pst = con.prepareStatement("SELECT * FROM admin WHERE username=? AND password=?");
        pst.setString(1, username); pst.setString(2, password);
        ResultSet rs = pst.executeQuery();
        return rs.next();
    }

    // Book CRUD
    public void addBook(String title, String author, int year, String publisher) throws Exception {
        PreparedStatement pst = con.prepareStatement("INSERT INTO books (title, author, year, publisher, is_available) VALUES (?, ?, ?, ?, true)");
        pst.setString(1, title); pst.setString(2, author); pst.setInt(3, year); pst.setString(4, publisher);
        pst.executeUpdate();
    }

    public List<Map<String, Object>> searchBooks(String query) throws Exception {
        PreparedStatement pst = con.prepareStatement("SELECT * FROM books WHERE title LIKE ? OR author LIKE ?");
        pst.setString(1, "%"+query+"%"); pst.setString(2, "%"+query+"%");
        ResultSet rs = pst.executeQuery();
        List<Map<String, Object>> result = new ArrayList<>();
        while(rs.next()) {
            Map<String,Object> row = new HashMap<>();
            row.put("book_id", rs.getInt("book_id"));
            row.put("title", rs.getString("title"));
            row.put("author", rs.getString("author"));
            row.put("year", rs.getInt("year"));
            row.put("publisher", rs.getString("publisher"));
            row.put("is_available", rs.getBoolean("is_available"));
            result.add(row);
        }
        return result;
    }

    // Member CRUD
    public void addMember(String name, String email) throws Exception {
        PreparedStatement pst = con.prepareStatement("INSERT INTO members(name, email, join_date) VALUES (?, ?, CURRENT_DATE)");
        pst.setString(1, name); pst.setString(2, email);
        pst.executeUpdate();
    }

    public List<Map<String, Object>> searchMembers(String query) throws Exception {
        PreparedStatement pst = con.prepareStatement("SELECT * FROM members WHERE name LIKE ? OR email LIKE ?");
        pst.setString(1, "%"+query+"%"); pst.setString(2, "%"+query+"%");
        ResultSet rs = pst.executeQuery();
        List<Map<String, Object>> result = new ArrayList<>();
        while(rs.next()) {
            Map<String,Object> row = new HashMap<>();
            row.put("member_id", rs.getInt("member_id"));
            row.put("name", rs.getString("name"));
            row.put("email", rs.getString("email"));
            row.put("join_date", rs.getDate("join_date"));
            result.add(row);
        }
        return result;
    }

    // Issue Book
    public boolean issueBook(int bookId, int memberId, int days) throws Exception {
        // Check availability
        PreparedStatement pst = con.prepareStatement("SELECT is_available FROM books WHERE book_id=?");
        pst.setInt(1, bookId);
        ResultSet rs = pst.executeQuery();
        if(rs.next() && !rs.getBoolean("is_available")) return false;

        // Issue book
        pst = con.prepareStatement("UPDATE books SET is_available=false WHERE book_id=?");
        pst.setInt(1, bookId); pst.executeUpdate();
        pst = con.prepareStatement("INSERT INTO borrowings(book_id, member_id, borrow_date, expected_return) VALUES (?, ?, CURRENT_DATE, DATE_ADD(CURRENT_DATE, INTERVAL ? DAY))");
        pst.setInt(1, bookId); pst.setInt(2, memberId); pst.setInt(3, days); pst.executeUpdate();
        return true;
    }

    // Return Book (with fine)
    public double returnBook(int loanId, int finePerDay) throws Exception {
        PreparedStatement pst = con.prepareStatement("SELECT expected_return, book_id FROM borrowings WHERE loan_id=?");
        pst.setInt(1, loanId);
        ResultSet rs = pst.executeQuery();
        if(!rs.next()) return -1;
        java.sql.Date expectedReturn = rs.getDate("expected_return"); int bookId = rs.getInt("book_id");
        java.util.Date now = new java.util.Date(System.currentTimeMillis());
        long overdue = now.getTime()/86400000 - expectedReturn.getTime()/86400000;
        double fine = overdue > 0 ? overdue * finePerDay : 0;

        pst = con.prepareStatement("UPDATE borrowings SET actual_return=CURRENT_DATE, fine_paid=? WHERE loan_id=?");
        pst.setDouble(1, fine); pst.setInt(2, loanId); pst.executeUpdate();
        pst = con.prepareStatement("UPDATE books SET is_available=true WHERE book_id=?");
        pst.setInt(1, bookId); pst.executeUpdate();
        return fine;
    }

    // Get Borrow Transactions
    public List<Map<String, Object>> getBorrowings() throws Exception {
        Statement stmt = con.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT * FROM borrowings");
        List<Map<String, Object>> result = new ArrayList<>();
        while(rs.next()) {
            Map<String,Object> row = new HashMap<>();
            row.put("loan_id", rs.getInt("loan_id"));
            row.put("book_id", rs.getInt("book_id"));
            row.put("member_id", rs.getInt("member_id"));
            row.put("borrow_date", rs.getDate("borrow_date"));
            row.put("expected_return", rs.getDate("expected_return"));
            row.put("actual_return", rs.getDate("actual_return"));
            row.put("fine_paid", rs.getDouble("fine_paid"));
            result.add(row);
        }
        return result;
    }
}