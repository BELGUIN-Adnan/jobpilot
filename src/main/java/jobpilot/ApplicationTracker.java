package jobpilot;

import java.util.*;

public class ApplicationTracker {
    private final ApplicationRepository repository;

    public ApplicationTracker(ApplicationRepository repository) {
        this.repository = repository;
    }

    public ApplicationTracker() {
        this(new InMemoryApplicationRepository());
    }

    public Application add(JobOffer offer) {
        if (offer == null) {
            throw new IllegalArgumentException("The offer is required.");
        }
        return repository.add(offer);
    }

    public int size() {
        return repository.findAll().size();
    }

    public Optional<Application> findById(int id) {
        if (id <= 0) {
            return Optional.empty();
        }
        return repository.findAll().stream().filter(application -> application.getId() == id).findFirst();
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
        repository.update(foundApp);
    }

    public List<Application> all() {
        return repository.findAll();
    }

    public int count(Status status) {
        if (status == null) {
            return 0;
        }
        return (int) repository.findAll().stream()
                .filter(application -> application.getStatus() == status)
                .count();
    }

    public List<Application> byStatus(Status status) {
        return repository.findAll().stream()
                .filter(application -> application.getStatus() == status)
                .toList();
    }

    public double responseRate() {

        List<Application> apps = repository.findAll();
        if (apps.isEmpty()) {
            return 0.0;
        }
        long responded = apps.stream()
                .filter(app -> app.getStatus() != Status.APPLIED)
                .count();
        return responded * 100.0 / apps.size();
    }

    public double averageSalary() {
        return repository.findAll().stream().filter(app -> app.getOffer() != null && app.getOffer().hasSalary())
                .mapToDouble(app -> app.getOffer().salary()).average().orElse(0.0);
    }

    public Optional<Application> bestOffer() {
        return byStatus(Status.OFFER).stream()
                .filter(app -> app.getOffer() != null)
                .max(Comparator.comparing(application -> application.getOffer().salary()));

    }

    public Map<Status, Integer> countByStatus() {
        List<Application> applications = repository.findAll();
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
        return repository.findAll().stream().filter(app -> app.getOffer().title().toLowerCase()
                .contains(editedText)
                || app.getOffer().company().toLowerCase().contains(editedText)
                || app.getOffer().city().toLowerCase().contains(editedText)).toList();
    }
}
