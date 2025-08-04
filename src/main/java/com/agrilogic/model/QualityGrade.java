package com.agrilogic.model;

public enum QualityGrade {
    PREMIUM("Premium"),
    GRADE_A("Grade A"),
    GRADE_B("Grade B"),
    GRADE_C("Grade C"),
    STANDARD("Standard"),
    ORGANIC("Organic"),
    EXPORT_QUALITY("Export Quality");

    private final String displayName;

    QualityGrade(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}