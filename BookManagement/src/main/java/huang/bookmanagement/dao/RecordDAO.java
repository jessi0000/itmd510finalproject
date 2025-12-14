package huang.bookmanagement.dao;

import huang.bookmanagement.models.Book;
import huang.bookmanagement.models.Record;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RecordDAO {
    private static final Logger logger = LoggerFactory.getLogger(RecordDAO.class);

    public boolean createTableIfNotExists() {
        String sql = """
            CREATE TABLE IF NOT EXISTS jhuan_510_records (
                rid INT AUTO_INCREMENT PRIMARY KEY,
                uid INT NOT NULL,
                bid INT NOT NULL,
                borrow_date DATE NOT NULL,
                due_date DATE NOT NULL,
                returned BOOLEAN DEFAULT FALSE,
                FOREIGN KEY (uid) REFERENCES jhuan_510_users(uid) ON DELETE CASCADE,
                FOREIGN KEY (bid) REFERENCES jhuan_510_books(bid) ON DELETE CASCADE
            )
            """;
        try (Connection conn = DBConnect.getConnection()) {
            assert conn != null;
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.executeUpdate();
                logger.info("Ensured jhuan_510_records table exists.");
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error creating jhuan_510_records table: {}", e.getMessage(), e);
            return false;
        }
    }

    public boolean insert(Record record) {
        String sql = "INSERT INTO jhuan_510_records (uid, bid, borrow_date, due_date, returned) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnect.getConnection()) {
            assert conn != null;
            try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setInt(1, record.getUid());
                stmt.setInt(2, record.getBid());
                stmt.setDate(3, record.getBorrowDate());
                stmt.setDate(4, record.getDueDate());
                stmt.setBoolean(5, record.getReturned());

                int affectedRows = stmt.executeUpdate();
                if (affectedRows == 0) {
                    throw new SQLException("Creating record failed, no rows affected.");
                }

                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        record.setRid(generatedKeys.getInt(1));
                        return true;
                    } else {
                        throw new SQLException("Creating record failed, no ID obtained.");
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("Error inserting record: {}", e.getMessage(), e);
            return false;
        }
    }

    public boolean returnBook(int uid, int bid) {
        String sql = "UPDATE jhuan_510_records SET returned = TRUE WHERE uid = ? AND bid = ? AND returned = FALSE";
        try (Connection conn = DBConnect.getConnection()) {
            assert conn != null;
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, uid);
                stmt.setInt(2, bid);

                int affectedRows = stmt.executeUpdate();
                if (affectedRows == 0) {
                    logger.warn("No record found for user {} and book {} to return.", uid, bid);
                    return false;
                }

                BookDAO bookDAO = new BookDAO();
                Book book = bookDAO.findById(bid);
                if (book != null) {
                    book.setAvailable(true);
                    bookDAO.update(book);
                }

                logger.info("Book {} returned by user {}.", bid, uid);
                return true;
            }
        } catch (SQLException e) {
            logger.error("Error returning book {} for user {}: {}", bid, uid, e.getMessage(), e);
            return false;
        }
    }

    public List<Book> getBorrowedBooksByUser(int uid) {
        String sql = """
            SELECT b.* FROM jhuan_510_books b
            INNER JOIN jhuan_510_records r ON b.bid = r.bid
            WHERE r.uid = ? AND r.returned = FALSE
            """;
        List<Book> books = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection()) {
            assert conn != null;
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, uid);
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
            logger.error("Error getting borrowed books for user {}: {}", uid, e.getMessage(), e);
        }
        return books;
    }

    public int getBorrowedCountByUser(int uid) {
        String sql = "SELECT COUNT(*) FROM jhuan_510_records WHERE uid = ? AND returned = FALSE";
        try (Connection conn = DBConnect.getConnection()) {
            assert conn != null;
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, uid);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            logger.error("Error getting borrowed count for user {}: {}", uid, e.getMessage(), e);
        }
        return 0;
    }

    public List<Record> getAllRecords() {
        String sql = "SELECT * FROM jhuan_510_records ORDER BY borrow_date DESC";
        List<Record> records = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection()) {
            assert conn != null;
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    Record record = new Record();
                    record.setRid(rs.getInt("rid"));
                    record.setUid(rs.getInt("uid"));
                    record.setBid(rs.getInt("bid"));
                    record.setBorrowDate(rs.getDate("borrow_date"));
                    record.setDueDate(rs.getDate("due_date"));
                    record.setReturned(rs.getBoolean("returned"));
                    records.add(record);
                }
            }
        } catch (SQLException e) {
            logger.error("Error getting all records: {}", e.getMessage(), e);
        }
        return records;
    }

    public boolean update(Record record) {
        String sql = """
        UPDATE jhuan_510_records 
        SET uid = ?, bid = ?, borrow_date = ?, due_date = ?, returned = ? 
        WHERE rid = ?
        """;
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, record.getUid());
            stmt.setInt(2, record.getBid());
            stmt.setDate(3, record.getBorrowDate());
            stmt.setDate(4, record.getDueDate());
            stmt.setBoolean(5, record.getReturned());
            stmt.setInt(6, record.getRid());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(int rid) {
        String sql = "DELETE FROM jhuan_510_records WHERE rid = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, rid);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteRecordsByUserId(int uid) {
        String sql = "DELETE FROM jhuan_510_records WHERE uid = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (conn == null) {
                logger.error("Database connection is null in deleteRecordsByUserId");
                return false;
            }
            stmt.setInt(1, uid);
            int rowsAffected = stmt.executeUpdate();
            logger.debug("Deleted {} records for user ID {}", rowsAffected, uid);
            return rowsAffected >= 0;
        } catch (SQLException e) {
            logger.error("Error deleting records for user ID {}: {}", uid, e.getMessage(), e);
            return false;
        }
    }

}