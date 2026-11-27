package it.unicam.hackhub.domain.hackathon.model;

import it.unicam.hackhub.domain.submission.model.Submission;
import it.unicam.hackhub.domain.team.model.Team;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class HackathonStateTest {

    private final Team team = new Team("Hackers");
    private final Submission submission = new Submission("https://example.com/project");

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void subscriptionState_delegatesRegistrationAndRejectsSubmission(boolean result) {
        RecordingHackathon hackathon = new RecordingHackathon(result);
        HackathonState state = new SubscriptionState(hackathon);

        assertEquals(result, state.registerTeam(team));
        assertFalse(state.addSubmission(team, submission));

        assertEquals(1, hackathon.registrationCalls);
        assertSame(team, hackathon.registeredTeam);
        assertEquals(0, hackathon.submissionCalls);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void inProgressState_delegatesSubmissionAndRejectsRegistration(boolean result) {
        RecordingHackathon hackathon = new RecordingHackathon(result);
        HackathonState state = new InProgressState(hackathon);

        assertFalse(state.registerTeam(team));
        assertEquals(result, state.addSubmission(team, submission));

        assertEquals(0, hackathon.registrationCalls);
        assertEquals(1, hackathon.submissionCalls);
        assertSame(team, hackathon.submittingTeam);
        assertSame(submission, hackathon.submitted);
    }

    @Test
    void evaluationState_rejectsBothOperations() {
        RecordingHackathon hackathon = new RecordingHackathon(true);
        assertBothOperationsRejected(new EvaluationState(hackathon), hackathon);
    }

    @Test
    void finalState_rejectsBothOperations() {
        RecordingHackathon hackathon = new RecordingHackathon(true);
        assertBothOperationsRejected(new FinalState(hackathon), hackathon);
    }

    private void assertBothOperationsRejected(HackathonState state, RecordingHackathon hackathon) {
        assertFalse(state.registerTeam(team));
        assertFalse(state.addSubmission(team, submission));
        assertEquals(0, hackathon.registrationCalls);
        assertEquals(0, hackathon.submissionCalls);
    }

    private static class RecordingHackathon extends Hackathon {
        private final boolean result;
        private int registrationCalls;
        private Team registeredTeam;
        private int submissionCalls;
        private Team submittingTeam;
        private Submission submitted;

        RecordingHackathon(boolean result) {
            super("Hackathon", 1L, null, null, null);
            this.result = result;
        }

        @Override
        public boolean addTeam(Team team) {
            registrationCalls++;
            registeredTeam = team;
            return result;
        }

        @Override
        public boolean addSubmission(Team team, Submission submission) {
            submissionCalls++;
            submittingTeam = team;
            submitted = submission;
            return result;
        }
    }
}
