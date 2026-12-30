package jobpilot;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "DB_PASSWORD", matches = ".+")
class JdbcApplicationRepositoryTest {
    private static Connection connection;
    private ApplicationRepository repository;

    @BeforeAll
    static void openConnection() throws SQLException {
        connection = Database.connect("jobpilot_test");
    }

    @AfterAll
    static void closeConnection() throws SQLException {
        connection.close();
    }

    @BeforeEach
    void emptyTables() throws SQLException {
        run("TRUNCATE applications, companies RESTART IDENTITY");   // delete all the rows, ids start at 1 again
        repository = new JdbcApplicationRepository(connection);
    }

    private void run(String sql) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.executeUpdate();
        }
    }

    @Test
    void emptyDatabaseGivesAnEmptyList() {
        assertEquals(List.of(), repository.findAll());
    }

    @Test
    void findAllGivesBackTheWholeApplication() throws SQLException {
        run("INSERT INTO companies (name) VALUES ('NTT DATA')");
        run("INSERT INTO applications (title, company_id, city, salary, status) VALUES ('Backend Developer', 1, 'Tetouan', 9000, 'INTERVIEW')");

        List<Application> all = repository.findAll();

        assertEquals(1, all.size());
        assertEquals(1, all.get(0).getId());
        assertEquals(Status.INTERVIEW, all.get(0).getStatus());
        assertEquals(new JobOffer("Backend Developer", "NTT DATA", "Tetouan", 9000), all.get(0).getOffer());
    }
}
