package airline.ticket.reservation.system.pricing;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HolidaySeasonManagerTest {

    private static final String CSV = """
            date,type,name,notes
            2030-03-26,Public Holiday,Independence Day,
            2030-06-01,School Holiday,Summer Vacation Start,
            2030-06-15,School Holiday,Summer Vacation End,
            2030-12-15,Season,Winter Start,Peak
            2030-12-31,Season,Winter End,Peak
            2030-12-20,Season,Holidays Start,High
            2030-12-25,Season,Holidays End,High
            2030-02-03,Inferred,Weekday,Off-Peak
            2030-02-04,Inferred,Weekday,Off-Peak
            2030-02-05,Inferred,Weekday,Off-Peak
            2030-02-10,Inferred,Weekday,Off-Peak
            not-a-date,Public Holiday,Broken row,
            too,short
            """;

    private final HolidaySeasonManager calendar = new HolidaySeasonManager();

    @BeforeEach
    void load() throws IOException {
        calendar.load(new StringReader(CSV));
    }

    @Test
    void publicHolidaysAndSchoolVacations() {
        assertThat(calendar.isPublicHoliday(LocalDate.of(2030, 3, 26))).isTrue();
        assertThat(calendar.isPublicHoliday(LocalDate.of(2030, 3, 27))).isFalse();
        assertThat(calendar.isSchoolHoliday(LocalDate.of(2030, 6, 1))).isTrue();
        assertThat(calendar.isSchoolHoliday(LocalDate.of(2030, 6, 15))).isTrue();
        assertThat(calendar.isSchoolHoliday(LocalDate.of(2030, 6, 16))).isFalse();
    }

    @Test
    void seasonRangesAreInclusiveAndPeakWinsOverHigh() {
        assertThat(calendar.seasonOf(LocalDate.of(2030, 12, 15))).isEqualTo("Peak");
        assertThat(calendar.seasonOf(LocalDate.of(2030, 12, 22))).isEqualTo("Peak");
        assertThat(calendar.seasonOf(LocalDate.of(2030, 12, 31))).isEqualTo("Peak");
    }

    @Test
    void inferredDaysAreGroupedIntoRanges() {
        assertThat(calendar.seasonOf(LocalDate.of(2030, 2, 4))).isEqualTo("Off-Peak");
        assertThat(calendar.seasonOf(LocalDate.of(2030, 2, 10))).isEqualTo("Off-Peak");
        assertThat(calendar.seasonOf(LocalDate.of(2030, 2, 7))).isEqualTo("Regular");
    }

    @Test
    void datesOutsideAnySeasonAreRegular() {
        assertThat(calendar.seasonOf(LocalDate.of(2030, 8, 1))).isEqualTo("Regular");
    }

    @Test
    void missingFileGivesAnEmptyCalendar(@TempDir Path dir) {
        HolidaySeasonManager empty = HolidaySeasonManager.fromFile(dir.resolve("does-not-exist.csv"));

        assertThat(empty.seasonOf(LocalDate.of(2030, 12, 20))).isEqualTo("Regular");
    }

    @Test
    void groupIntoRangesJoinsConsecutiveDays() {
        List<HolidaySeasonManager.DateRange> ranges = HolidaySeasonManager.groupIntoRanges(List.of(
                LocalDate.of(2030, 1, 3), LocalDate.of(2030, 1, 1), LocalDate.of(2030, 1, 2), LocalDate.of(2030, 1, 9)));

        assertThat(ranges).containsExactly(
                new HolidaySeasonManager.DateRange(LocalDate.of(2030, 1, 1), LocalDate.of(2030, 1, 3)),
                new HolidaySeasonManager.DateRange(LocalDate.of(2030, 1, 9), LocalDate.of(2030, 1, 9)));
    }
}
