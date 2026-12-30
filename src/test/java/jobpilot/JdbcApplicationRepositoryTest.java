package jobpilot;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "DB_PASSWORD", matches = ".+")
class JdbcApplicationRepositoryTest {
    private static Connection connection;
    private ApplicationRepository repository;
    private static final String selectCompanies = "SELECT COUNT(*) FROM companies";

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

    @Test
    void firstAppGetIdOneAndFindAllGivesItBack() {
        ApplicationTracker tracker = new ApplicationTracker(repository);
        JobOffer offer = new JobOffer("java backend", "NTT DATA", "tetouan", 7000);

        Application added = tracker.add(offer);
        assertEquals(1, added.getId());

        List<Application> all = repository.findAll();
        assertEquals(1, all.size());
        assertEquals(1, all.getFirst().getId());
        assertEquals(Status.APPLIED, all.getFirst().getStatus());
        assertEquals(offer, all.getFirst().getOffer());
    }

    @Test
    void twoApplicationsAtSameCompanyCreateOnlyOneCompany() throws SQLException {
        ApplicationTracker tracker = new ApplicationTracker(repository);
        JobOffer offer = new JobOffer("java backend", "Atos", "tetouan", 7000);
        JobOffer offer2 = new JobOffer("java frontEnd", "ATOS", "rabat", 7000);
        tracker.add(offer);
        tracker.add(offer2);
        assertEquals(2, repository.findAll().size());
        try (PreparedStatement statement = connection.prepareStatement(selectCompanies);
             ResultSet result = statement.executeQuery()) {
            result.next();
            assertEquals(1, result.getInt(1));
            assertEquals(2, repository.findAll().size());
        }
    }

    @Test
    void sameOfferWithDifferentCaseIsRefusedAndOnlyOneApplicationIsStored() {
        ApplicationTracker tracker = new ApplicationTracker(repository);
        JobOffer offer = new JobOffer("java backend", "Atos", "tetouan", 7000);
        JobOffer offer2 = new JobOffer("JAVA BACKEND", "ATOS", "TETOUAN", 7000);
        tracker.add(offer);
        DuplicateOfferException e = assertThrows(DuplicateOfferException.class, () -> tracker.add(offer2));
        assertEquals("Already in your list: " + offer2.label(), e.getMessage());
        assertEquals(1, tracker.all().size());
    }

    @Test
    void refusedOfferAtNewCompanyThrowsStorageExceptionWithoutStoringCompany() throws SQLException {
        ApplicationTracker tracker = new ApplicationTracker(repository);
        JobOffer offer = new JobOffer("", "Atos", "tetouan", 7000);
        StorageException e = assertThrows(StorageException.class, () -> tracker.add(offer));
        assertEquals("Failed to insert application", e.getMessage());

        try (PreparedStatement statement = connection.prepareStatement(selectCompanies);
             ResultSet result = statement.executeQuery()) {
            result.next();
            assertEquals(0, result.getInt(1));
        }
    }

    @Test
    void afterRefusedAddNextAddWorksNormally() {
        ApplicationTracker tracker = new ApplicationTracker(repository);
        JobOffer firstOffer = new JobOffer("java backend", "Atos", "tetouan", 7000);
        JobOffer duplicateOffer = new JobOffer("JAVA BACKEND", "ATOS", "TETOUAN", 7000);
        JobOffer nextOffer = new JobOffer("java frontend", "NTT DATA", "rabat", 8000);

        tracker.add(firstOffer);
        assertThrows(DuplicateOfferException.class, () -> tracker.add(duplicateOffer));

        Application addedAfterRefusal = tracker.add(nextOffer);

        assertEquals(3, addedAfterRefusal.getId());
        assertEquals(Status.APPLIED, addedAfterRefusal.getStatus());
        assertEquals(nextOffer, addedAfterRefusal.getOffer());
        assertEquals(2, repository.findAll().size());
    }

    @Test
    void statusChangePersistsAcrossRestart() {
        ApplicationTracker tracker = new ApplicationTracker(repository);
        Application added = tracker.add(new JobOffer("java backend", "Atos", "tetouan", 7000));
        tracker.changeStatus(added.getId(), Status.INTERVIEW);
        ApplicationRepository restartedRepository = new JdbcApplicationRepository(connection);
        ApplicationTracker restartedTracker = new ApplicationTracker(restartedRepository);
        assertEquals(Status.INTERVIEW, restartedTracker.all().getFirst().getStatus());
        assertEquals(added.getId(), restartedTracker.all().getFirst().getId());
    }

    @Test
    void sameOfferIsStillRefusedAfterRestart() {
        ApplicationTracker tracker = new ApplicationTracker(repository);
        JobOffer offer = new JobOffer("java backend", "Atos", "tetouan", 7000);
        tracker.add(offer);

        ApplicationRepository restartedRepository = new JdbcApplicationRepository(connection);
        ApplicationTracker restartedTracker = new ApplicationTracker(restartedRepository);

        JobOffer sameOfferDifferentCase = new JobOffer("JAVA BACKEND", "ATOS", "TETOUAN", 7000);
        DuplicateOfferException e = assertThrows(
                DuplicateOfferException.class,
                () -> restartedTracker.add(sameOfferDifferentCase)
        );
        assertEquals("Already in your list: " + sameOfferDifferentCase.label(), e.getMessage());
        assertEquals(1, restartedTracker.all().size());
    }

    @Test
    void changingOneApplicationDoesNotChangeOtherOnes() {
        ApplicationTracker tracker = new ApplicationTracker(repository);
        Application first = tracker.add(new JobOffer("java backend", "Atos", "tetouan", 7000));
        Application second = tracker.add(new JobOffer("java frontend", "NTT DATA", "rabat", 8000));

        tracker.changeStatus(first.getId(), Status.INTERVIEW);

        ApplicationRepository restartedRepository = new JdbcApplicationRepository(connection);
        ApplicationTracker restartedTracker = new ApplicationTracker(restartedRepository);
        List<Application> all = restartedTracker.all();

        assertEquals(2, all.size());
        assertEquals(Status.INTERVIEW, all.get(0).getStatus());
        assertEquals(Status.APPLIED, all.get(1).getStatus());
    }

    @Test
    void updatingApplicationNotInDatabaseThrowsApplicationNotFoundException() {
        JobOffer offer = new JobOffer("java backend", "Atos", "tetouan", 7000);
        Application nonExistent = new Application(999, Status.INTERVIEW, offer);

        ApplicationNotFoundException e = assertThrows(ApplicationNotFoundException.class, () -> repository.update(nonExistent));
        assertEquals("No application with id " + nonExistent.getId() + ".", e.getMessage());
    }
}
