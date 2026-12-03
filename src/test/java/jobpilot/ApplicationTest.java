package jobpilot;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

class ApplicationTest {
    private Application app;

    @BeforeEach
    void setUp() {
        app = new Application(new JobOffer("Backend Developer", "NTT DATA", "Tetouan", 9000));
    }

    @Test
    void startsApplied() {
        assertEquals(Status.APPLIED, app.getStatus());
    }

    @Test
    void idsGoUpByOne() {
        Application newApp = new Application(new JobOffer("FrontEnd Developer", "IBM", "RABAT", 9000));
        assertEquals(app.getId() + 1, newApp.getId());
    }

    @Test
    void allowedMoveChangesTheStatus() {
        assertTrue(app.moveTo(Status.INTERVIEW));
        assertEquals(Status.INTERVIEW, app.getStatus());
    }

    @Test
    void refusedMoveChangesNothing() {
        assertFalse(app.moveTo(Status.OFFER));
        assertEquals(Status.APPLIED, app.getStatus());
    }

    @Test
    void toStringShowsIdOfferAndStatus() {
        assertEquals("#" + app.getId() + " Backend Developer @ NTT DATA (Tetouan) [APPLIED]", app.toString());
    }
}