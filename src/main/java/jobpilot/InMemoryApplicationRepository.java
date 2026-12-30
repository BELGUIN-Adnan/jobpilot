package jobpilot;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class InMemoryApplicationRepository implements ApplicationRepository {
    private final List<Application> applications = new ArrayList<>();
    private final Set<OfferKey> keys = new HashSet<>();

    @Override
    public List<Application> findAll() {
        return new ArrayList<>(applications);
    }

    @Override
    public Application add(JobOffer offer) {
        if (!keys.add(OfferKey.from(offer))) {
            throw new DuplicateOfferException("Already in your list: " + offer.label());
        }
        Application newApp = new Application(offer);
        applications.add(newApp);
        return newApp;
    }

    @Override
    public void update(Application application) {
        for (int i = 0; i < applications.size(); i++) {
            if (applications.get(i).getId() == application.getId()) {
                applications.set(i, application);
                return;
            }
        }
        throw new ApplicationNotFoundException("No application with id " + application.getId() + ".");
    }

    public void restore(SavedApplication save) {
        if (!keys.add(OfferKey.from(save.offer()))) {
            throw new DuplicateOfferException("Already in your list: " + save.offer().label());
        }
        applications.add(new Application(save.id(), save.status(), save.offer()));
    }
}
