package com.teamstarter.backend.service;

import java.time.LocalDate;
import java.util.Map;
import java.time.LocalDateTime;
import java.time.DayOfWeek;
import java.util.List;

public class AdmissionRules {
    public int getHigherRankApplicant(
        double cetA, double mathA, double phyA, LocalDate dobA,
        double cetB, double mathB, double phyB, LocalDate dobB
    ) {
        if (cetA != cetB) {
            return cetA > cetB ? 1 : 2;
        }
        if (mathA != mathB) {
            return mathA > mathB ? 1 : 2;
        }
        if (phyA != phyB) {
            return phyA > phyB ? 1 : 2;
        }
        if (dobA.isBefore(dobB)) {
            return 1;
        }
        return 2;
    }

    public String allotseat(String category, Map<String, Integer> freeSeats) {
        if (freeSeats.getOrDefault("OPEN", 0) > 0) {
            return "OPEN";
        }
        String cat = category.toUpperCase();
        if (freeSeats.getOrDefault(cat, 0) > 0) {
            return cat;
        }
        return "NO_SEAT";
    }

    public boolean isEligible(String category, List<String> verifiedDocs) {
     if (!verifiedDocs.contains("MARKSHEET")
                || !verifiedDocs.contains("CET_SCORECARD")
                || !verifiedDocs.contains("DOMICILE")) {
            return false;
        }

        String cat = category.toUpperCase();  

        if (cat.equals("SC") || cat.equals("ST") || cat.equals("OBC")
                || cat.equals("SEBC") || cat.equals("VJ") || cat.startsWith("NT")) {
            return verifiedDocs.contains("CASTE_CERTIFICATE")
                    && verifiedDocs.contains("CASTE_VALIDITY");
        }

        if (cat.equals("EWS")) {
            return verifiedDocs.contains("EWS_CERTIFICATE");
        }

        return true;
    }

    public boolean isEligibleForTfws(boolean optedForTfws, double familyIncome) {
        if (optedForTfws && familyIncome <= 800000) {
            return true;
        }
        return false;
    }

    public int getInstituteSeats(int totalIntake) {
        return (totalIntake * 20) / 100;
    }

    public int getTfwsSeats(int totalIntake) {
        return (totalIntake * 5) / 100;
    }

    public LocalDateTime getAcceptanceDeadline(LocalDate resultDate) {
        LocalDate date = resultDate;
        int daysAdded = 0;

        while (daysAdded < 3) {
            date = date.plusDays(1);
            if (date.getDayOfWeek() != DayOfWeek.SATURDAY
                    && date.getDayOfWeek() != DayOfWeek.SUNDAY) {
                daysAdded++;
            }
        }
        return date.atTime(17, 0);
    }

}