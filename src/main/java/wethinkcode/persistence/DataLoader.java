package wethinkcode.persistence;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Exercise 3.2
 */
public class DataLoader {
    private final Connection connection;

    /**
     * These are the Genres that must be persisted to the database
     */
    private final Map<String, Genre> genres = Map.of(
            "PROG", new Genre("PROG", "Programming"),
            "BIO", new Genre("BIO", "Biography"),
            "SCIFI", new Genre("SCIFI", "Science Fiction"));

    /**
     * These are the Books that must be persisted to the database
     */
    private final List<Book> books = List.of(
            new Book("Test Driven Development", genres.get("PROG")),
            new Book("Programming in Haskell", genres.get("PROG")),
            new Book("Scatterlings of Africa", genres.get("BIO")));

    /**
     * Create an instance of the DataLoader object using the provided database connection
     *
     * @param connection The JDBC connection to use
     */
    public DataLoader(Connection connection) {
        this.connection = connection;
    }

    /**
     * 3.2 (part 1) Complete this method
     * <p>
     * Inserts data from the `Genres` collection into the `Genres` table.
     *
     * @return true if the data was successfully inserted, otherwise false
     */
    public boolean insertGenres() {
        String sql = "INSERT INTO Genres (code, description) VALUES (?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            for (Genre genre : genres.values()) {
                stmt.setString(1, genre.getCode());
                stmt.setString(2, genre.getDescription());
                stmt.executeUpdate();
            }
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 3.2 (part 1) Complete this method
     * <p>
     * Inserts data from the `Books` collection into the `Books` table.
     *
     * @return true if the data was successfully inserted, otherwise false
     */
    public List<Book> insertBooks() throws SQLException {
        String genreSql = "INSERT OR IGNORE INTO Genres (code, description) VALUES (?, ?)";
        try (PreparedStatement genreStmt = connection.prepareStatement(genreSql)) {
            for (Genre genre : genres.values()) {
                genreStmt.setString(1, genre.getCode());
                genreStmt.setString(2, genre.getDescription());
                genreStmt.executeUpdate();
            }
        }

        String bookSql = "INSERT INTO Books (title, genre_code) VALUES (?, ?)";
        List<Book> insertedBooks = new ArrayList<>();
        try (PreparedStatement stmt = connection.prepareStatement(bookSql, Statement.RETURN_GENERATED_KEYS)) {
            for (Book book : books) {
                stmt.setString(1, book.getTitle());
                stmt.setString(2, book.getGenre().getCode());
                stmt.executeUpdate();

                int id = getGeneratedId(stmt);
                book.assignId(id);

                insertedBooks.add(book);
            }
        }

        return insertedBooks;
    }

    /**
     * Get the last id generated from the prepared statement
     *
     * @param s the prepared statement
     * @return the last id generated
     * @throws SQLException if the id was not generated
     */
    private int getGeneratedId(PreparedStatement s) throws SQLException {
        ResultSet generatedKeys = s.getGeneratedKeys();
        if (!generatedKeys.next()) throw new SQLException("Id was not generated");
        return generatedKeys.getInt(1);
    }
}


