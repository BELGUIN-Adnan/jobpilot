package jobpilot;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CompanyReportTest {
    private CompanyReport report;
    private ApplicationTracker tracker;

    @BeforeEach
    void setUp() {
        tracker = new ApplicationTracker();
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

    @Test
    void countsTheApplicationsAtACompanyIgnoringCases() {
        assertEquals(1, report.applicationsAt("ntt data"));
    }
    @Test
    void answerRateIsThirtyThreeWhenOneOfThreeApplicationsIsAnswered() {
        tracker.add(new JobOffer("tester", "NTT DATA", "Tetouan", 10000));
        tracker.add(new JobOffer("FrontEnd Developer", "NTT DATA", "Tetouan", 8000));
        report = new CompanyReport(tracker.all());
        assertEquals(33, report.answerRate("NTT DATA"));
    }

    @Test
    void answerRateIsZeroWhenCompanyHasNoApplications() {
        assertEquals(0, report.answerRate("Google"));
    }

    @Test
    void returnsZeroWhenCompanyIsNullOrBlank() {
        assertEquals(0, report.applicationsAt(null));
        assertEquals(0, report.applicationsAt("   "));
        assertEquals(0, report.answersFrom(null));
        assertEquals(0, report.answersFrom("   "));
    }
    @Test
    void countsTheApplicationsWhenCompanyIsNotFromStringPool() {
        assertEquals(1, report.applicationsAt(new String("NTT DATA")));
    }
}
