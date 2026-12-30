package jobpilot;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;


import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

class ApplicationTrackerTest {
    private ApplicationTracker tracker;
    private Application a1;
    private Application a2;

    @BeforeEach
    void setUp() {
        tracker = new ApplicationTracker();
        a1 = tracker.add(new JobOffer("Backend Developer", "NTT DATA", "Tetouan", 9000));
        a2 = tracker.add(new JobOffer("Java Developer", "Capgemini", "Casablanca", 11000));
        tracker.add(new JobOffer("Junior Developer", "StartupX", "Remote", 0));
    }

    @Test
    void unknownIdIsRefused() {
        ApplicationNotFoundException e = assertThrows(ApplicationNotFoundException.class, () -> tracker.changeStatus(-1, Status.APPLIED));
        assertEquals("No application with id -1.", e.getMessage());
    }

    @Test
    void responseRate() {
        tracker.changeStatus(a1.getId(), Status.INTERVIEW);
        tracker.changeStatus(a2.getId(), Status.REJECTED);
        assertEquals(66.67, tracker.responseRate(), 0.01);
    }

    @Test
    void duplicateIsRefusedWithTheReason() {
        DuplicateOfferException e = assertThrows(DuplicateOfferException.class, () -> tracker.add(a1.getOffer()));
        assertEquals("Already in your list: Backend Developer @ NTT DATA (Tetouan)", e.getMessage());
        assertEquals(3, tracker.size());
    }

    @Test
    void addReturnsTheApplication() {
        Application a3 = tracker.add(new JobOffer("FrontEnd Developer", "OFFSHORE", "Tetouan", 8922));
        assertEquals("OFFSHORE", a3.getOffer().company());
        assertEquals(4, tracker.size());
    }

    @Test
    void nullOfferIsRefused() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> tracker.add(null));
        assertEquals("The offer is required.", e.getMessage());
        assertEquals(3, tracker.size());
    }

    @Test
    void duplicateIgnoresCaseAndSalary() {
        assertThrows(DuplicateOfferException.class,
                () -> tracker.add(new JobOffer("JAVA DEVELOPER", "capgemini", "casablanca", 1)));
        assertEquals(3, tracker.size());
    }

    @Test
    void sameJobInAnotherCityIsNotADuplicate() {
        Application a3 = tracker.add(new JobOffer("Java Developer", "Capgemini", "Rabat", 11000));
        assertEquals("Rabat", a3.getOffer().city());
        assertEquals(4, tracker.size());
    }

    @Test
    void noCapacityLimit() {
        ApplicationTracker many = new ApplicationTracker();
        for (int i = 1; i <= 50_000; i++) {
            many.add(new JobOffer("DEV " + i, "Company", "Tetouan", 0));
        }
        assertEquals(50_000, many.size());
        DuplicateOfferException e = assertThrows(DuplicateOfferException.class, () -> many.add(new JobOffer("DEV 7", "Company", "Tetouan", 0)));
        assertEquals("Already in your list: DEV 7 @ Company (Tetouan)", e.getMessage());
    }

    @Test
    void findById() {
        assertEquals(a2, tracker.findById(a2.getId()).orElse(null));
        assertTrue(tracker.findById(-1).isEmpty());
    }

    @Test
    void changeStatusMovesTheApplication() {
        tracker.changeStatus(a1.getId(), Status.INTERVIEW);
        assertEquals(Status.INTERVIEW, tracker.findById(a1.getId()).map(Application::getStatus).orElse(null));
    }

    @Test
    void bestOfferIncludesAnOfferWithUnknownSalary() {
        ApplicationTracker freshTracker = new ApplicationTracker();
        JobOffer offerWithoutSalary = new JobOffer("Java Developer", "Capgemini", "Casablanca", 0);
        Application app = freshTracker.add(offerWithoutSalary);

        freshTracker.changeStatus(app.getId(), Status.INTERVIEW);
        freshTracker.changeStatus(app.getId(), Status.OFFER);

        Optional<Application> best = freshTracker.bestOffer();

        assertTrue(best.isPresent());
        assertEquals(app, best.get());
    }

    @Test
    void refusedMoveGivesTheReasonAndChangesNothing() {
        tracker.changeStatus(a1.getId(), Status.INTERVIEW);
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> tracker.changeStatus(a1.getId(), Status.APPLIED));
        assertEquals("Not allowed: " + Status.INTERVIEW + " → " + Status.APPLIED + ".", e.getMessage());
        assertEquals(Status.INTERVIEW, a1.getStatus());
    }

    @Test
    void nullStatusIsRefused() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> tracker.changeStatus(a1.getId(), null));
        assertEquals("The status is required.", e.getMessage());
    }

    @Test
    void allReturnsACopy() {
        List<Application> copy = tracker.all();
        copy.set(0, null);
        assertEquals(a1, tracker.all().getFirst());
    }

    @Test
    void byStatus() {
        tracker.changeStatus(a1.getId(), Status.INTERVIEW);
        assertEquals(List.of(a1), tracker.byStatus(Status.INTERVIEW));
        assertTrue(tracker.byStatus(Status.OFFER).isEmpty());
    }

    @Test
    void count() {
        tracker.changeStatus(a1.getId(), Status.INTERVIEW);
        tracker.changeStatus(a2.getId(), Status.REJECTED);
        assertEquals(1, tracker.count(Status.APPLIED));
        assertEquals(1, tracker.count(Status.REJECTED));
    }

    @Test
    void averageSalaryIgnoresUnknownSalaries() {
        assertEquals(10000.0, tracker.averageSalary(), 0.001);
    }

    @Test
    void averageSalaryReturnsZeroWhenNoSalariesKnown() {
        ApplicationTracker emptyOrUnknown = new ApplicationTracker();
        assertEquals(0.0, emptyOrUnknown.averageSalary(), 0.001);

        emptyOrUnknown.add(new JobOffer("Intern", "StartupX", "Remote", 0));
        assertEquals(0.0, emptyOrUnknown.averageSalary(), 0.001);
    }

    @Test
    void noBestOfferYet() {
        assertTrue(tracker.bestOffer().isEmpty());
    }

    @Test
    void bestOffer() {
        tracker.changeStatus(a1.getId(), Status.INTERVIEW);
        tracker.changeStatus(a1.getId(), Status.OFFER);
        assertEquals(a1, tracker.bestOffer().orElse(null));
    }

    @Test
    void emptyTrackerStatistics() {
        ApplicationTracker newTracker = new ApplicationTracker();
        assertEquals(0, newTracker.responseRate());
        assertEquals(0, newTracker.averageSalary());
        assertTrue(newTracker.bestOffer().isEmpty());
    }

    @Test
    void countByStatus() {
        tracker.changeStatus(a1.getId(), Status.INTERVIEW);
        assertEquals(2, tracker.countByStatus().get(Status.APPLIED));
        assertEquals(1, tracker.countByStatus().get(Status.INTERVIEW));
    }

    @Test
    void countByStatusHasEveryStatusEvenWithZero() {
        Map<Status, Integer> counts = tracker.countByStatus();
        assertEquals(4, counts.size());
        assertEquals(0, counts.get(Status.OFFER));
    }

    @Test
    void countByStatusOnEmptyTracker() {
        ApplicationTracker emptyTracker = new ApplicationTracker();
        assertEquals(0, emptyTracker.countByStatus().get(Status.REJECTED));
    }

    @Test
    void searchByTitleFindsApplications() {
        assertEquals(List.of(a2), tracker.search("java"));
    }

    @Test
    void searchByCompanyFindsApplications() {
        assertEquals(List.of(a1), tracker.search("NTT"));
    }

    @Test
    void searchByCityFindsApplicationsIgnoringCasesAndExtraSpaces() {
        assertEquals(List.of(a1), tracker.search(" TEToUaN "));
    }

    @Test
    void searchByWrongTextFindsNoApplication() {
        assertTrue(tracker.search("Banana").isEmpty());
    }

    @Test
    void searchByBlankTextFindsNoApplication() {
        assertTrue(tracker.search("").isEmpty());
        assertTrue(tracker.search("   ").isEmpty());
    }

    @Test
    void searchMatchingBothTitleAndCompanyReturnsApplicationOnlyOnce() {
        Application app = tracker.add(new JobOffer("Oracle Developer", "Oracle", "Rabat", 12000));
        List<Application> results = tracker.search("oracle");
        assertEquals(List.of(app), results);
    }

    @Test
    void searchIgnoresLabelSymbols() {
        assertTrue(tracker.search("@").isEmpty());
        assertTrue(tracker.search("(").isEmpty());
    }

    @Test
    void searchWithNullReturnsEmptyList() {
        assertTrue(tracker.search(null).isEmpty());
    }
}