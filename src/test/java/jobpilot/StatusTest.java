package jobpilot;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StatusTest {
    @Test
    void appliedCanMoveToInterview() {
        assertTrue(Status.APPLIED.canMoveTo(Status.INTERVIEW));
    }

    @Test
    void appliedCanMoveToRejected() {
        assertTrue(Status.APPLIED.canMoveTo(Status.REJECTED));
    }

    @Test
    void interviewCanMoveToOffer() {
        assertTrue(Status.INTERVIEW.canMoveTo(Status.OFFER));
    }

    @Test
    void interviewCanMoveToRejected() {
        assertTrue(Status.INTERVIEW.canMoveTo(Status.REJECTED));
    }

    @Test
    void appliedCannotMoveToOffer() {
        assertFalse(Status.APPLIED.canMoveTo(Status.OFFER));
    }

    @Test
    void interviewCannotMoveToApplied() {
        assertFalse(Status.INTERVIEW.canMoveTo(Status.APPLIED));
    }

    @Test
    void nullIsRefused() {
        assertFalse(Status.APPLIED.canMoveTo(null));
    }

    @Test
    void offerIsFinalStatus() {
        assertTrue(Status.OFFER.isFinal());
    }

    @Test
    void rejectedIsFinalStatus() {
        assertTrue(Status.REJECTED.isFinal());
    }

    @Test
    void appliedIsNotFinalStatus() {
        assertFalse(Status.APPLIED.isFinal());
    }

    @Test
    void interviewIsNotFinalStatus() {
        assertFalse(Status.INTERVIEW.isFinal());
    }

    @Test
    void textIsNull() {
        assertNull(Status.fromText(null));
    }

    @Test
    void statusFromTextTrimmed() {
        assertEquals(Status.INTERVIEW, Status.fromText(" Interview "));
    }

    @Test
    void statusFromText() {
        assertEquals(Status.APPLIED, Status.fromText("Applied"));
    }

    @Test
    void unknownStatusCheck() {
        assertNull(Status.fromText("banana"));
    }

    @Test
    void nothingAfterAFinalStatus() {
        assertFalse(Status.REJECTED.canMoveTo(Status.INTERVIEW));
        assertFalse(Status.OFFER.canMoveTo(Status.REJECTED));
    }

    @Test
    void fromTextWithExtraWordsGivesNull() {
        assertNull(Status.fromText("fdgjdlkj offer"));
    }
}