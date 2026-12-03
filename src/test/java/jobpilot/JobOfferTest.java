package jobpilot;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class JobOfferTest {
    private final JobOffer ntt = new JobOffer("  Backend Developer ", "NTT DATA", "Tetouan", 9000);

    @Test
    void spacesAreCleaned() {
        assertEquals("Backend Developer", ntt.title());
    }

    @Test
    void label() {
        assertEquals("Backend Developer @ NTT DATA (Tetouan)", ntt.label());
    }

    @Test
    void negativeSalaryBecomesUnknown() {
        assertEquals(0, new JobOffer("  frontEnd Developer ", "IBM", "CASABLANCA", -5).salary());
    }

    @Test
    void hasSalary() {
        assertTrue(ntt.hasSalary());
        assertFalse(new JobOffer("Dev", "X", "Rabat", 0).hasSalary());
    }

    @Test
    void remoteIgnoresSpacesAndCase() {
        assertFalse(ntt.isRemote());
        assertTrue(new JobOffer("  frontEnd Developer ", "IBM", "ReMotE", 8000).isRemote());
        assertTrue(new JobOffer("Dev", "X", " REMOTE ", 0).isRemote());
    }

    @Test
    void sameDetailsMeanEqualOffers() {
        assertEquals(new JobOffer("Backend Developer", "NTT DATA", "Tetouan", 9000), ntt);
    }

}