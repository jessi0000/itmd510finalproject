package huang.bookmanagement.dao;

import huang.bookmanagement.models.Book;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {
    private static final Logger logger = LoggerFactory.getLogger(BookDAO.class);

    public boolean createTableIfNotExists() {
        String sql = """
            CREATE TABLE IF NOT EXISTS jhuan_510_books (
                bid INT AUTO_INCREMENT PRIMARY KEY,
                title VARCHAR(500) NOT NULL,
                author VARCHAR(255) NOT NULL,
                isbn VARCHAR(20) UNIQUE,
                category VARCHAR(100),
                available BOOLEAN DEFAULT TRUE
            )
            """;
        try (Connection conn = DBConnect.getConnection()) {
            assert conn != null;
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.executeUpdate();
                logger.info("Ensured jhuan_510_books table exists.");
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error creating jhuan_510_books table: {}", e.getMessage(), e);
            return false;
        }
    }

    public int insert(Book book) {
        String sql = "INSERT INTO jhuan_510_books (title, author, isbn, category, available) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnect.getConnection()) {
            assert conn != null;
            try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, book.getTitle());
                stmt.setString(2, book.getAuthor());
                stmt.setString(3, book.getIsbn());
                stmt.setString(4, book.getCategory());
                stmt.setBoolean(5, book.getAvailable());

                int affectedRows = stmt.executeUpdate();
                if (affectedRows == 0) {
                    throw new SQLException("Creating book failed, no rows affected.");
                }

                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int bid = generatedKeys.getInt(1);
                        book.setBid(bid);
                        return bid;
                    } else {
                        throw new SQLException("Creating book failed, no ID obtained.");
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("Error inserting book: {}", e.getMessage(), e);
            return -1;
        }
    }

    public boolean update(Book book) {
        String sql = "UPDATE jhuan_510_books SET title = ?, author = ?, isbn = ?, category = ?, available = ? WHERE bid = ?";
        try (Connection conn = DBConnect.getConnection()) {
            assert conn != null;
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, book.getTitle());
                stmt.setString(2, book.getAuthor());
                stmt.setString(3, book.getIsbn());
                stmt.setString(4, book.getCategory());
                stmt.setBoolean(5, book.getAvailable());
                stmt.setInt(6, book.getBid());

                int affectedRows = stmt.executeUpdate();
                if (affectedRows == 0) {
                    logger.warn("Update book failed, no rows affected for bid: {}", book.getBid());
                    return false;
                }
                logger.debug("Successfully updated book with bid: {}", book.getBid());
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error updating book with bid {}: {}", book.getBid(), e.getMessage(), e);
            return false;
        }
    }

    public boolean delete(int bid) {
        String sql = "DELETE FROM jhuan_510_books WHERE bid = ?";
        try (Connection conn = DBConnect.getConnection()) {
            assert conn != null;
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, bid);

                int affectedRows = stmt.executeUpdate();
                if (affectedRows == 0) {
                    logger.warn("Delete book failed, no rows affected for bid: {}", bid);
                    return false;
                }
                logger.debug("Successfully deleted book with bid: {}", bid);
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error deleting book with bid {}: {}", bid, e.getMessage(), e);
            return false;
        }
    }

    public Book findById(int bid) {
        String sql = "SELECT * FROM jhuan_510_books WHERE bid = ?";
        try (Connection conn = DBConnect.getConnection()) {
            assert conn != null;
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, bid);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    Book book = new Book();
                    book.setBid(rs.getInt("bid"));
                    book.setTitle(rs.getString("title"));
                    book.setAuthor(rs.getString("author"));
                    book.setIsbn(rs.getString("isbn"));
                    book.setCategory(rs.getString("category"));
                    book.setAvailable(rs.getBoolean("available"));
                    return book;
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding book by id {}: {}", bid, e.getMessage(), e);
        }
        return null;
    }

    public List<Book> getAvailableBooks() {
        String sql = "SELECT * FROM jhuan_510_books WHERE available = TRUE";
        List<Book> books = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection()) {
            assert conn != null;
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    Book book = new Book();
                    book.setBid(rs.getInt("bid"));
                    book.setTitle(rs.getString("title"));
                    book.setAuthor(rs.getString("author"));
                    book.setIsbn(rs.getString("isbn"));
                    book.setCategory(rs.getString("category"));
                    book.setAvailable(rs.getBoolean("available"));
                    books.add(book);
                }
            }
        } catch (SQLException e) {
            logger.error("Error getting available books: {}", e.getMessage(), e);
        }
        return books;
    }

    public List<Book> getAllBooks() {
        String sql = "SELECT * FROM jhuan_510_books ORDER BY title";
        List<Book> books = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection()) {
            assert conn != null;
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    Book book = new Book();
                    book.setBid(rs.getInt("bid"));
                    book.setTitle(rs.getString("title"));
                    book.setAuthor(rs.getString("author"));
                    book.setIsbn(rs.getString("isbn"));
                    book.setCategory(rs.getString("category"));
                    book.setAvailable(rs.getBoolean("available"));
                    books.add(book);
                }
            }
        } catch (SQLException e) {
            logger.error("Error getting all books: {}", e.getMessage(), e);
        }
        return books;
    }
}