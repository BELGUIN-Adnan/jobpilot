package jobpilot;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ApplicationStoreTest {
    @TempDir
    Path folder;

    @Test
    void loadGivesBackTheSavedApplications() throws IOException {
        ApplicationTracker tracker = new ApplicationTracker();
        Application app = tracker.add(new JobOffer("Backend; Developer", "NTT DATA", "Tetouan", 9000));
        tracker.changeStatus(app.getId(), Status.INTERVIEW);

        ApplicationStore store = new ApplicationStore(folder.resolve("applications.json"));
        store.save(tracker.all());

        assertEquals(List.of(new SavedApplication(app.getId(), Status.INTERVIEW, app.getOffer())), store.load());
    }

    @Test
    void loadingAFileThatDoesntExistReturnsEmptyList() throws IOException {
        ApplicationStore store = new ApplicationStore(folder.resolve("missing.json"));
        assertEquals(List.of(), store.load());
    }

    @Test
    void savingTwiceKeepsOnlyTheSecondContent() throws IOException {
        ApplicationStore store = new ApplicationStore(folder.resolve("applications.json"));

        ApplicationTracker firstTracker = new ApplicationTracker();
        firstTracker.add(new JobOffer("Backend Developer", "NTT DATA", "Tetouan", 9000));
        store.save(firstTracker.all());

        ApplicationTracker secondTracker = new ApplicationTracker();
        Application secondApp = secondTracker.add(new JobOffer("Java Developer", "Capgemini", "Casablanca", 11000));
        store.save(secondTracker.all());

        assertEquals(
                List.of(new SavedApplication(secondApp.getId(), Status.APPLIED, secondApp.getOffer())),
                store.load()
        );
    }

    @Test
    void savingIntoAFolderThatDoesntExistYetWorks() throws IOException {
        ApplicationStore store = new ApplicationStore(folder.resolve("new-folder/applications.json"));

        ApplicationTracker tracker = new ApplicationTracker();
        Application app = tracker.add(new JobOffer("Backend Developer", "NTT DATA", "Tetouan", 9000));

        store.save(tracker.all());

        assertEquals(
                List.of(new SavedApplication(app.getId(), Status.APPLIED, app.getOffer())),
                store.load()
        );
    }

    @Test
    void loadingAnEmptyFileThrowsIOExceptionNamingFile() throws IOException {
        Path emptyFile = folder.resolve("empty.json");
        Files.writeString(emptyFile, "");
        ApplicationStore store = new ApplicationStore(emptyFile);

        IOException ex = assertThrows(IOException.class, store::load);
        assertEquals("Failed to load applications from " + emptyFile, ex.getMessage());
    }

    @Test
    void loadingADamagedFileThrowsIOException() throws IOException {
        Path damagedFile = folder.resolve("damaged.json");
        String badContent = "this is not json with random words";
        Files.writeString(damagedFile, badContent);
        ApplicationStore store = new ApplicationStore(damagedFile);

        IOException ex = assertThrows(IOException.class, store::load);
        assertEquals("Failed to load applications from " + damagedFile, ex.getMessage());
    }

    @Test
    void restartKeepsSameIdAndStatus() throws IOException {
        ApplicationStore store = new ApplicationStore(folder.resolve("applications.json"));
        ApplicationTracker tracker1 = new ApplicationTracker();
        Application app = tracker1.add(new JobOffer("Backend Developer", "NTT DATA", "Tetouan", 9000));
        tracker1.changeStatus(app.getId(), Status.INTERVIEW);
        store.save(tracker1.all());
        InMemoryApplicationRepository memoRepo = new InMemoryApplicationRepository();
        ApplicationTracker tracker2 = new ApplicationTracker(memoRepo);
        List<SavedApplication> savedApps = store.load();
        for (SavedApplication saved : savedApps) {
            memoRepo.restore(saved);
        }

        Application restored = tracker2.all().get(0);
        assertEquals(app.getId(), restored.getId());
        assertEquals(Status.INTERVIEW, restored.getStatus());
    }

    @Test
    void restartGivesNewIdToNewApplication() {
        InMemoryApplicationRepository memoRepo = new InMemoryApplicationRepository();
        ApplicationTracker tracker = new ApplicationTracker(memoRepo);
        JobOffer firstOffer = new JobOffer("Backend Developer", "NTT DATA", "Tetouan", 9000);
        memoRepo.restore(new SavedApplication(100, Status.APPLIED, firstOffer));
        Application second = tracker.add(new JobOffer("Java Developer", "Capgemini", "Casablanca", 11000));
        assertTrue(second.getId() > 100);
    }

    @Test
    void restartRefusesDuplicateOffer() throws IOException {
        ApplicationStore store = new ApplicationStore(folder.resolve("applications.json"));
        ApplicationTracker tracker1 = new ApplicationTracker();
        Application first = tracker1.add(new JobOffer("Backend Developer", "NTT DATA", "Tetouan", 9000));
        store.save(tracker1.all());
        InMemoryApplicationRepository memoRepo = new InMemoryApplicationRepository();
        ApplicationTracker tracker2 = new ApplicationTracker(memoRepo);
        List<SavedApplication> savedApps = store.load();
        for (SavedApplication saved : savedApps) {
            memoRepo.restore(saved);
        }
        assertThrows(DuplicateOfferException.class, () -> tracker2.add(first.getOffer()));
    }
}
