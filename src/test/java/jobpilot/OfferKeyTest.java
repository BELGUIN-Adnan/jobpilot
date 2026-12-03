package jobpilot;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class OfferKeyTest {

    @Test
    void ignoresCaseAndSalary() {
        assertEquals(OfferKey.from(new JobOffer("Java Dev", "NTT", "Tetouan", 0)), OfferKey.from(new JobOffer("JAVA DEV", "ntt", "tetouan", 9000)));
    }
}