package jobpilot;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CompanyReportTest {
    private CompanyReport report;

    @BeforeEach
    void setUp() {
        ApplicationTracker tracker = new ApplicationTracker();
        Application first = tracker.add(new JobOffer("Backend Developer", "NTT DATA", "Tetouan", 9000));
        tracker.add(new JobOffer("Java Developer", "Capgemini", "Casablanca", 11000));
        tracker.changeStatus(first.getId(), Status.INTERVIEW);
        report = new CompanyReport(tracker.all());
    }

    @Test
    void countsTheApplicationsAtACompany() {
        assertEquals(1, report.applicationsAt("NTT DATA"));
    }

    @Test
    void answerRateIsOneHundredWhenEveryApplicationWasAnswered() {
        assertEquals(100, report.answerRate("NTT DATA"));
    }

    @Test
    void answerRateIsZeroWhenNothingWasAnswered() {
        assertEquals(0, report.answerRate("Capgemini"));
    }
}
