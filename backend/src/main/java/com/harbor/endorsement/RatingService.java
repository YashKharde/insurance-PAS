package com.harbor.endorsement;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Service;

@Service
public class RatingService {
    public record Rating(BigDecimal annualDelta, BigDecimal termDelta) {
    }

    public Rating calculate(BigDecimal oldLimit, BigDecimal newLimit,
                            LocalDate effectiveDate, LocalDate termStart, LocalDate termEnd) {
        // Training rate: $1 annual premium per $100 of changed limit.
        BigDecimal annualDelta = newLimit.subtract(oldLimit)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        long remainingDays = ChronoUnit.DAYS.between(effectiveDate, termEnd);
        long termDays = ChronoUnit.DAYS.between(termStart, termEnd);
        BigDecimal termDelta = annualDelta.multiply(BigDecimal.valueOf(remainingDays))
                .divide(BigDecimal.valueOf(termDays), 2, RoundingMode.HALF_UP);
        return new Rating(annualDelta, termDelta);
    }
}
