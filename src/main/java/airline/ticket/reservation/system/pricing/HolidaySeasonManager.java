package airline.ticket.reservation.system.pricing;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Season calendar read from a CSV file with the columns {@code date,type,name,notes}.
 *
 * <p>Changes from the original: the file path is no longer hard-coded to {@code E:\Java\Holidays},
 * the data can be read from any {@link Reader} (so it can be tested), a missing file gives an empty
 * calendar (every date "Regular", which is what happened before when loading failed), and the
 * season priority is a single ordered map instead of four copied loops.
 */
public final class HolidaySeasonManager implements SeasonCalendar {

    public static final String REGULAR = "Regular";

    /** Season labels in priority order: when ranges overlap, the first one wins. */
    private static final Map<String, String> SEASON_LABELS = new LinkedHashMap<>();

    static {
        SEASON_LABELS.put("peak", "Peak");
        SEASON_LABELS.put("high", "High");
        SEASON_LABELS.put("off-peak", "Off-Peak");
        SEASON_LABELS.put("regular", REGULAR);
    }

    private final Set<LocalDate> publicHolidays = new HashSet<>();
    private final List<DateRange> schoolVacations = new ArrayList<>();
    private final Map<String, List<DateRange>> seasons = new LinkedHashMap<>();

    public HolidaySeasonManager() {
        SEASON_LABELS.values().forEach(label -> seasons.put(label, new ArrayList<>()));
    }

    /** Loads the calendar from a file; returns an empty calendar if the file does not exist. */
    public static HolidaySeasonManager fromFile(Path csv) {
        HolidaySeasonManager calendar = new HolidaySeasonManager();
        if (Files.isRegularFile(csv)) {
            try (Reader reader = Files.newBufferedReader(csv, StandardCharsets.UTF_8)) {
                calendar.load(reader);
            } catch (IOException e) {
                throw new UncheckedIOException("Could not read " + csv, e);
            }
        }
        return calendar;
    }

    public void load(Reader source) throws IOException {
        BufferedReader reader = new BufferedReader(source);
        reader.readLine(); // header
        OpenRange schoolVacation = null;
        OpenRange season = null;
        Map<String, List<LocalDate>> inferredDays = new LinkedHashMap<>();

        String line;
        while ((line = reader.readLine()) != null) {
            String[] parts = line.split(",", 4);
            if (parts.length < 4) {
                continue;
            }
            LocalDate date;
            try {
                date = LocalDate.parse(parts[0].trim());
            } catch (DateTimeParseException e) {
                continue;
            }
            String type = parts[1].trim();
            String name = parts[2].trim().toLowerCase(Locale.ROOT);
            String notes = parts[3].trim();

            switch (type) {
                case "Public Holiday" -> publicHolidays.add(date);
                case "School Holiday" -> {
                    if (name.contains("start")) {
                        schoolVacation = new OpenRange(date, notes);
                    } else if (name.contains("end") && schoolVacation != null) {
                        schoolVacations.add(new DateRange(schoolVacation.start, date));
                        schoolVacation = null;
                    }
                }
                case "Season" -> {
                    if (name.contains("start")) {
                        season = new OpenRange(date, notes);
                    } else if (name.contains("end") && season != null) {
                        addSeason(season.notes, new DateRange(season.start, date));
                        season = null;
                    }
                }
                case "Inferred" -> inferredDays.computeIfAbsent(notes.toLowerCase(Locale.ROOT), k -> new ArrayList<>())
                        .add(date);
                default -> {
                    // unknown row type: ignored, as before
                }
            }
        }
        inferredDays.forEach((notes, days) -> groupIntoRanges(days).forEach(range -> addSeason(notes, range)));
    }

    @Override
    public String seasonOf(LocalDate date) {
        return seasons.entrySet().stream()
                .filter(entry -> entry.getValue().stream().anyMatch(range -> range.contains(date)))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(REGULAR);
    }

    public boolean isPublicHoliday(LocalDate date) {
        return publicHolidays.contains(date);
    }

    public boolean isSchoolHoliday(LocalDate date) {
        return schoolVacations.stream().anyMatch(range -> range.contains(date));
    }

    private void addSeason(String notes, DateRange range) {
        String label = SEASON_LABELS.get(notes.toLowerCase(Locale.ROOT));
        if (label != null) {
            seasons.get(label).add(range);
        }
    }

    /** Groups dates into ranges of consecutive days. */
    static List<DateRange> groupIntoRanges(List<LocalDate> dates) {
        List<LocalDate> sorted = new ArrayList<>(dates);
        Collections.sort(sorted);
        List<DateRange> ranges = new ArrayList<>();
        LocalDate start = null;
        LocalDate previous = null;
        for (LocalDate date : sorted) {
            if (start == null) {
                start = date;
            } else if (!date.equals(previous.plusDays(1))) {
                ranges.add(new DateRange(start, previous));
                start = date;
            }
            previous = date;
        }
        if (start != null) {
            ranges.add(new DateRange(start, previous));
        }
        return ranges;
    }

    /** Inclusive date range. */
    record DateRange(LocalDate start, LocalDate end) {
        boolean contains(LocalDate date) {
            return !date.isBefore(start) && !date.isAfter(end);
        }
    }

    private record OpenRange(LocalDate start, String notes) {
    }
}
