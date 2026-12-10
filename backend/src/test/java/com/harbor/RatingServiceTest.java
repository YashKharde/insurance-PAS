package com.harbor;

import com.harbor.endorsement.RatingService;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class RatingServiceTest {
    private final RatingService rating = new RatingService();

    @Test
    void computesReturnPremiumWithoutFloatingPointRounding() {
        var result = rating.calculate(new BigDecimal("200000.00"), new BigDecimal("150000.00"),
                LocalDate.parse("2026-12-10"), LocalDate.parse("2026-07-01"), LocalDate.parse("2027-07-01"));
        assertThat(result.annualDelta()).isEqualByComparingTo("-500.00");
        assertThat(result.termDelta()).isEqualByComparingTo("-278.08");
    }

    @Test
    void usesActualTermDaysAcrossLeapYear() {
        var result = rating.calculate(new BigDecimal("100000"), new BigDecimal("136600"),
                LocalDate.parse("2028-01-01"), LocalDate.parse("2028-01-01"), LocalDate.parse("2029-01-01"));
        assertThat(result.termDelta()).isEqualByComparingTo("366.00");
    }
}
