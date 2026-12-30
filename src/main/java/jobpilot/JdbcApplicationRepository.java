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
        int companyId;
        Application returnedApp;
        try {
            connection.setAutoCommit(false);
            try {
                companyId = getOrAddCompany(offer.company());
                returnedApp = addApp(offer, companyId);
                connection.commit();
                return returnedApp;
            } catch (RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new StorageException("Failed to add application", e);
        }
    }

    private int getOrAddCompany(String name) {
        String selectQuery = """
                SELECT id
                FROM companies
                WHERE LOWER(name) = LOWER(?)
                """;
        String insertQuery = """
                INSERT INTO companies(name)
                VALUES (?)
                RETURNING id
                """;

        try (PreparedStatement statement = connection.prepareStatement(selectQuery)) {
            statement.setString(1, name);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return result.getInt("id");
                }
            }
        } catch (SQLException e) {
            throw new StorageException("Failed to find company", e);
        }

        try (PreparedStatement statement = connection.prepareStatement(insertQuery)) {
            statement.setString(1, name);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getInt("id");
            }
        } catch (SQLException e) {
            throw new StorageException("Failed to insert company", e);
        }
    }

    private Application addApp(JobOffer offer, int companyId) {
        String appQuery = """
                INSERT INTO applications(company_id,title,city,salary)
                VALUES(?,?,?,?) RETURNING id,status
                """;
        try (PreparedStatement statement = connection.prepareStatement(appQuery)) {
            statement.setInt(1, companyId);
            statement.setString(2, offer.title());
            statement.setString(3, offer.city());
            statement.setInt(4, offer.salary());
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                int id = result.getInt("id");
                Status status = Status.fromText(result.getString("status"));
                return new Application(id, status, offer);
            }
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new DuplicateOfferException("Already in your list: " + offer.label());
            }
            throw new StorageException("Failed to insert application", e);
        }
    }

    @Override
    public void update(Application application) {
        String query = """
                UPDATE applications
                SET status=?
                WHERE id=?
                """;
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, application.getStatus().name());
            statement.setInt(2, application.getId());
            int rowAffected = statement.executeUpdate();
            if (rowAffected == 0) {
                throw new ApplicationNotFoundException("No application with id " + application.getId() + ".");
            }
        } catch (SQLException e) {
            throw new StorageException("Failed to update application", e);
        }
    }
}
