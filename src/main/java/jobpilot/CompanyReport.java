package jobpilot;

import java.util.List;

/** Numbers about one company. */
public class CompanyReport {
    private final List<Application> applications;

    public CompanyReport(List<Application> applications) {
        this.applications = applications;
    }

    public int applicationsAt(String company) {
        int total = 0;
        for (Application application : applications) {
            if (application.getOffer().company() == company) {
                total++;
            }
        }
        return total;
    }

    public int answersFrom(String company) {
        int answers = 0;
        for (Application application : applications) {
            if (application.getOffer().company() == company && application.getStatus() != Status.APPLIED) {
                answers++;
            }
        }
        return answers;
    }

    public int answerRate(String company) {
        return answersFrom(company) / applicationsAt(company) * 100;
    }

    public String summary(String company) {
        return company + ": " + applicationsAt(company) + " application(s), " + answerRate(company) + "% answered";
    }
}
