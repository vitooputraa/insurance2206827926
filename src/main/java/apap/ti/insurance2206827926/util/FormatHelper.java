package apap.ti.insurance2206827926.util;

import apap.ti.insurance2206827926.model.Coverage;
import org.springframework.stereotype.Component;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Component("formatHelper")
public class FormatHelper {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("MMMM dd, yyyy | HH:mm:ss",
            Locale.ENGLISH);

    private static final DateTimeFormatter DATE_LONG_FORMATTER = DateTimeFormatter.ofPattern("MMMM dd, yyyy",
            Locale.ENGLISH);

    private static final DateTimeFormatter DATE_DAY_MONTH_YEAR_FORMATTER = DateTimeFormatter.ofPattern("dd MMMM yyyy",
            Locale.ENGLISH);

    public String formatRupiah(Long amount) {
        if (amount == null) {
            amount = 0L;
        }
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(new Locale("id", "ID"));
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        DecimalFormat formatter = new DecimalFormat("Rp#,##0.00", symbols);
        return formatter.format(amount);
    }

    public String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "-";
        }
        return dateTime.format(DATE_TIME_FORMATTER);
    }

    public String formatDateLong(LocalDate date) {
        if (date == null) {
            return "-";
        }
        return date.format(DATE_LONG_FORMATTER);
    }

    public String formatExpiryDate(LocalDate date) {
        if (date == null) {
            return "-";
        }
        return date.format(DATE_DAY_MONTH_YEAR_FORMATTER);
    }

    public String formatAge(LocalDate birthDate) {
        if (birthDate == null) {
            return "-";
        }
        Period period = Period.between(birthDate, LocalDate.now());
        return String.format("(%d years, %d months, %d days)",
                period.getYears(), period.getMonths(), period.getDays());
    }

    public String formatCoveragesPreview(List<Coverage> coverages) {
        if (coverages == null || coverages.isEmpty()) {
            return "-";
        }
        String joined = coverages.stream()
                .map(Coverage::getName)
                .collect(Collectors.joining(", "));
        if (joined.length() > 52) {
            return joined.substring(0, 49) + "...";
        }
        return joined;
    }

    public String formatPolicyStatus(Integer status) {
        if (status == null)
            return "-";
        return switch (status) {
            case 0 -> "Created";
            case 1 -> "Partially Claimed";
            case 2 -> "Fully Claimed";
            case 3 -> "Expired";
            case 4 -> "Cancelled";
            default -> "Unknown";
        };
    }

    public String formatGender(Integer gender) {
        if (gender == null)
            return "-";
        return gender == 0 ? "Male" : "Female";
    }

    public String formatClassWithLimit(Integer pClass) {
        if (pClass == null)
            return "-";
        return switch (pClass) {
            case 1 -> "Class 1 - Rp100.000.000,00";
            case 2 -> "Class 2 - Rp50.000.000,00";
            case 3 -> "Class 3 - Rp25.000.000,00";
            default -> "-";
        };
    }
}