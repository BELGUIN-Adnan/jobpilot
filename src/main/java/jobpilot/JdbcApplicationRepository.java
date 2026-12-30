package jobpilot;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcApplicationRepository implements ApplicationRepository {
    private final Connection connection;

    public JdbcApplicationRepository(Connection connection) {
        this.connection = connection;
    }

    private static Application toApplication(ResultSet result) throws SQLException {
        return new Application(result.getInt("id"),
                Status.fromText(result.getString("status")),
                new JobOffer(result.getString("title"),
                        result.getString("company_name"),
                        result.getString("city"),
                        result.getInt("salary"))
        );
    }

    @Override
    public List<Application> findAll() {
        List<Application> appList = new ArrayList<>();
        String query = """
                SELECT a.id as id,
                       a.status as status,
                       a.title as title,
                       a.city as city,
                       a.salary as salary,
                       c.name AS company_name
                FROM applications a
                JOIN companies c ON c.id = a.company_id
                ORDER BY a.id ASC
                """;
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    appList.add(toApplication(result));
                }
            }

        } catch (SQLException e) {
            throw new StorageException("Failed to fetch applications", e);
        }
        return appList;
    }

    @Override
    public Application add(JobOffer offer) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void update(Application application) {
        throw new UnsupportedOperationException();
    }
}
