package jobpilot;

public record SavedApplication(int id, Status status, JobOffer offer) {
    public static SavedApplication from(Application app) {
        return new SavedApplication(
                app.getId(),
                app.getStatus(),
                app.getOffer()
        );
    }
}
