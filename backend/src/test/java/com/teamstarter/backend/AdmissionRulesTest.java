package com.teamstarter.backend;

import org.junit.jupiter.api.Test;

import com.teamstarter.backend.service.AdmissionRules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;


public class AdmissionRulesTest {
    AdmissionRules rules = new AdmissionRules();

    @Test
    void testMeritRule_higherCetWins(){
        int winner = rules.getHigherRankApplicant(
             91.32, 90.0, 88.0, LocalDate.of(2008,3,3),
             77.32, 70.0, 68.0, LocalDate.of(2008, 10, 7));
             assertEquals(1, winner);
    }

    @Test
    void testTieRule_mathPhysicsAndOlderDob(){
        int winner = rules.getHigherRankApplicant(
            85.0, 90.0, 88.0, LocalDate.of(2009, 7, 28),
             85.0, 90.0, 88.0, LocalDate.of(2008, 3, 3));

             assertEquals(2, winner);
    }

    @Test 
    void testEligibilityRule_documentsMustVerified(){
        List<String> incompleteDocs = List.of("MARKSHEET", "CET_SCORECARD", "DOMICILE", "CASTE_CERTIFICATE");
        assertFalse(rules.isEligible("SEBC", incompleteDocs));

        List<String> completeDocs = List.of("MARKSHEET", "CET_SCORECARD", "DOMICILE", "CASTE_CERTIFICATE", "CASTE_VALIDITY");
        assertTrue(rules.isEligible("SEBC", completeDocs));
    }

    @Test 
    void testTfwsScholarshipAndIntakeSplit(){
        assertTrue(rules.isEligibleForTfws(true, 600000));
        assertFalse(rules.isEligibleForTfws(true, 950000));

        assertEquals(6, rules.getTfwsSeats(120));
        assertEquals(6, rules.getTfwsSeats(120));
    }

    @Test 
    void testAcceptanceDeadline_threeWorkingDayAt5PM(){
        LocalDateTime deadline = rules.getAcceptanceDeadline(LocalDate.of(2026, 8 , 28));
        assertEquals(LocalDateTime.of(2026,9, 2, 17, 0 ), deadline);
    }
    }

    

