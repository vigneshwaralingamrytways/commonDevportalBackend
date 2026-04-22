package com.rytways.specifications;

public enum BudgetMonth {
    APRIL, MAY, JUNE, JULY, AUGUST, SEPTEMBER,
    OCTOBER, NOVEMBER, DECEMBER, JANUARY, FEBRUARY, MARCH;

    public BudgetMonth next() {
        return values()[(this.ordinal() + 1) % values().length];
    }
    
    public int toCalendarMonth() {
        switch (this) {
            case APRIL: return 4;
            case MAY: return 5;
            case JUNE: return 6;
            case JULY: return 7;
            case AUGUST: return 8;
            case SEPTEMBER: return 9;
            case OCTOBER: return 10;
            case NOVEMBER: return 11;
            case DECEMBER: return 12;
            case JANUARY: return 1;
            case FEBRUARY: return 2;
            case MARCH: return 3;
            default: throw new IllegalArgumentException("Unknown month: " + this);
        }
    }
}

