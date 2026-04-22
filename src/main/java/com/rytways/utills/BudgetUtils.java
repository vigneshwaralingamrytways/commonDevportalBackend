package com.rytways.utills;

import java.time.LocalDate;
import com.rytways.specifications.BudgetMonth;

public class BudgetUtils {

    // Get current budget month as enum (e.g., BudgetMonth.APRIL)
    public static BudgetMonth getCurrentBudgetMonth() {
        int month = LocalDate.now().getMonthValue();

        switch (month) {
            case 4: return BudgetMonth.APRIL;
            case 5: return BudgetMonth.MAY;
            case 6: return BudgetMonth.JUNE;
            case 7: return BudgetMonth.JULY;
            case 8: return BudgetMonth.AUGUST;
            case 9: return BudgetMonth.SEPTEMBER;
            case 10: return BudgetMonth.OCTOBER;
            case 11: return BudgetMonth.NOVEMBER;
            case 12: return BudgetMonth.DECEMBER;
            case 1: return BudgetMonth.JANUARY;
            case 2: return BudgetMonth.FEBRUARY;
            case 3: return BudgetMonth.MARCH;
            default: throw new IllegalArgumentException("Invalid month: " + month);
        }
    }

    // Get current financial year as "YY/YY" format (e.g., "24/25" or "25/26")
    public static String getCurrentFinancialYear() {
        LocalDate today = LocalDate.now();
        int year = today.getYear();
        int month = today.getMonthValue();

        int startYear;
        int endYear;

        if (month >= 4) {
            startYear = year % 100;
            endYear = (year + 1) % 100;
        } else {
            startYear = (year - 1) % 100;
            endYear = year % 100;
        }

        return String.format("%02d/%02d", startYear, endYear);
    }
}