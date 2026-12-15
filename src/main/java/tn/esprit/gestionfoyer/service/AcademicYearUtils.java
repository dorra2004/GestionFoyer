package tn.esprit.gestionfoyer.service;

import java.time.LocalDate;
import java.util.Date;

final class AcademicYearUtils {

    private AcademicYearUtils() {
    }

    static LocalDate currentStart() {
        LocalDate today = LocalDate.now();
        int year = today.getMonthValue() >= 9 ? today.getYear() : today.getYear() - 1;
        return LocalDate.of(year, 9, 1);
    }

    static LocalDate toLocalDate(Date date) {
        return new java.sql.Date(date.getTime()).toLocalDate();
    }
}
