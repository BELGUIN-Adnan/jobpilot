package jobpilot;

import java.util.List;

public interface ApplicationRepository {
    List<Application> findAll();

    Application add(JobOffer offer);

    void update(Application application);
}
