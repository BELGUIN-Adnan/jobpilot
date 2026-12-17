package jobpilot;

import java.util.List;

/**
 * Numbers about one company.
 */
public class CompanyReport {
    private final List<Application> applications;

    public CompanyReport(List<Application> applications) {
        this.applications = (applications == null) ? List.of() : applications;
    }

    public int applicationsAt(String company) {
        if (company == null || company.isBlank()) {
            return 0;
        }
        long total = applications.stream().filter(application -> application.getOffer().company().equalsIgnoreCase(company)).count();
        return (int) total;
    }

    public int answersFrom(String company) {
        if (company == null || company.isBlank()) {
            return 0;
        }
        long answers = applications.stream()
                .filter(app -> app.getOffer().company().equalsIgnoreCase(company))
                .filter(app -> app.getStatus() != Status.APPLIED)
                .count();
        return (int) answers;
    }

    public int answerRate(String company) {
        int applications = applicationsAt(company);
        if (applications == 0) {
            return 0;
        }
        return (int) Math.round((double) answersFrom(company) / applications * 100);
    }

    public String summary(String company) {
        return String.format("%s: %d application(s), %d%% answered",
                company,
                applicationsAt(company),
                answerRate(company));
    }
}
