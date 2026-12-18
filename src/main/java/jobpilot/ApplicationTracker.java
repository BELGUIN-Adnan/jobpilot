package jobpilot;

import java.util.*;

public class ApplicationTracker {

    private final List<Application> applications = new ArrayList<>();
    private final Set<OfferKey> keys = new HashSet<>();

    public Application add(JobOffer offer) {
        if (offer == null) {
            throw new IllegalArgumentException("The offer is required.");
        }
        if (!keys.add(OfferKey.from(offer))) {
            throw new DuplicateOfferException("Already in your list: " + offer.label());
        }
        Application newApp = new Application(offer);
        applications.add(newApp);
        return newApp;
    }

    public void restore(SavedApplication save) {
        if (!keys.add(OfferKey.from(save.offer()))) {
            throw new DuplicateOfferException("Already in your list: " + save.offer().label());
        }
        applications.add(new Application(save.id(), save.status(), save.offer()));
    }


    public int size() {
        return applications.size();
    }

    public Optional<Application> findById(int id) {
        if (id <= 0) {
            return Optional.empty();
        }
        return applications.stream().filter(application -> application.getId() == id).findFirst();
    }

    public void changeStatus(int id, Status next) {
        if (next == null) {
            throw new IllegalArgumentException("The status is required.");
        }
        Application foundApp = findById(id)
                .orElseThrow(() -> new ApplicationNotFoundException("No application with id " + id + "."));
        Status current = foundApp.getStatus();
        if (!foundApp.moveTo(next)) {
            throw new IllegalStateException("Not allowed: " + current + " → " + next + ".");
        }
    }

    public List<Application> all() {
        return new ArrayList<>(applications);
    }

    public int count(Status status) {
        if (status == null) {
            return 0;
        }
        return (int) applications.stream()
                .filter(application -> application.getStatus() == status)
                .count();
    }

    public List<Application> byStatus(Status status) {
        return applications.stream()
                .filter(application -> application.getStatus() == status)
                .toList();
    }

    public double responseRate() {
        if (this.size() == 0) {
            return 0.0;
        }
        return (this.size() - count(Status.APPLIED)) * 100.0 / this.size();
    }

    public double averageSalary() {
        return applications.stream().filter(app -> app.getOffer() != null && app.getOffer().hasSalary())
                .mapToDouble(app -> app.getOffer().salary()).average().orElse(0.0);
    }

    public Optional<Application> bestOffer() {
        return byStatus(Status.OFFER).stream()
                .filter(app -> app.getOffer() != null)
                .max(Comparator.comparing(application -> application.getOffer().salary()));

    }

    public Map<Status, Integer> countByStatus() {
        Map<Status, Integer> result = new HashMap<>();
        for (Status status : Status.values()) {
            result.put(status, 0);
        }
        for (Application application : applications) {
            Status status = application.getStatus();
            result.put(status, result.get(status) + 1);
        }
        return result;
    }

    public List<Application> search(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        String editedText = text.trim().toLowerCase();
        return applications.stream().filter(app -> app.getOffer().title().toLowerCase()
                .contains(editedText)
                || app.getOffer().company().toLowerCase().contains(editedText)
                || app.getOffer().city().toLowerCase().contains(editedText)).toList();
    }
}
