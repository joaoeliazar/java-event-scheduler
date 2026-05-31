import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class EventScheduler {
    private List<Event> events;
    private Scanner scanner;

    // Events list and scanner initialized
    public EventScheduler() {
        this.events = new ArrayList<>();
        this.scanner = new Scanner(System.in);
    }

    public void run() {
        boolean running = true;
        while (running) {
            // Display menu options
            System.out.println("\n=== Event Scheduler ===");
            System.out.println("1. Add Event");
            System.out.println("2. Display All Events");
            System.out.println("3. Show Time Until Event");
            System.out.println("4. Convert Event Time to Different Timezone");
            System.out.println("5. Find Upcoming Events");
            System.out.println("6. Exit");
            System.out.print("Enter your choice: ");

            try {
                int choice = Integer.parseInt(scanner.nextLine());

                // Menu choices
                switch (choice) {
                    case 1:
                        addEvent();
                        break;
                    case 2:
                        displayAllEvents();
                        break;
                    case 3:
                        showTimeUntilEvent();
                        break;
                    case 4:
                        convertEventTime();
                        break;
                    case 5:
                        findUpcomingEvents();
                        break;
                    case 6:
                        running = false;
                        scanner.close();
                        System.out.println("Exiting the Event Scheduler. Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    // Method to get event details from user and create a new Event
    private void addEvent() {
        try {
            // Get event name from user
            System.out.print("Enter event name: ");
            String name = scanner.nextLine();

            // Get and parse event date
            System.out.print("Enter date (yyyy-MM-dd): ");
            String dateStr = scanner.nextLine();
            LocalDate date = LocalDate.parse(dateStr);

            // Get and parse event time
            System.out.print("Enter time (HH:mm): ");
            String timeStr = scanner.nextLine();
            LocalTime time = LocalTime.parse(timeStr);

            // Combine date and time into a LocalDateTime
            LocalDateTime dateTime = LocalDateTime.of(date, time);

            // Get and parse timezone
            System.out.print("Enter timezone (e.g., America/New_York, Europe/London): ");
            String timezone = scanner.nextLine();
            ZoneId zoneId = ZoneId.of(timezone);

            // Creates ZonedDateTime from LocalDateTime and timezone
            ZonedDateTime zonedDateTime = ZonedDateTime.of(dateTime, zoneId);

            // Gets event duration in hours and minutes
            System.out.print("Enter duration in hours: ");
            int hours = Integer.parseInt(scanner.nextLine());

            System.out.print("Enter additional minutes: ");
            int minutes = Integer.parseInt(scanner.nextLine());

            // Creates Duration object from hours and minutes
            Duration duration = Duration.ofHours(hours).plusMinutes(minutes);

            // Creates and add the event to the list
            Event event = new Event(name, zonedDateTime, duration);
            events.add(event);

            System.out.println("Event added successfully!");
        } catch (DateTimeParseException e) {
            System.out.println("Error: Invalid date or time format. Please try again.");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // Method to display all events
    private void displayAllEvents() {
        if (events.isEmpty()) {
            System.out.println("No events to display.");
            return;
        }

        // Ask user to choose a display format
        System.out.println("Choose a date format:");
        System.out.println("1. yyyy-MM-dd HH:mm z  (e.g. 2026-06-01 11:00 EDT)");
        System.out.println("2. dd/MM/yyyy hh:mm a  (e.g. 01/06/2026 11:00 AM)");
        System.out.print("Enter your choice: ");

        String pattern;
        try {
            int formatChoice = Integer.parseInt(scanner.nextLine());
            switch (formatChoice) {
                case 1:
                    pattern = "yyyy-MM-dd HH:mm z";
                    break;
                case 2:
                    pattern = "dd/MM/yyyy hh:mm a";
                    break;
                default:
                    System.out.println("Invalid choice. Using default format.");
                    pattern = "yyyy-MM-dd HH:mm z";
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Using default format.");
            pattern = "yyyy-MM-dd HH:mm z";
        }

        System.out.println("\nAll Events:");
        for (int i = 0; i < events.size(); i++) {
            Event event = events.get(i);
            System.out.println((i + 1) + ". " + event.getName() + " - " +
                    event.formatDateTime(pattern) + " (Duration: " +
                    event.getDuration().toHours() + "h " +
                    event.getDuration().toMinutesPart() + "m)");
        }
    }

    // Method to calculate and display time until a specific event
    private void showTimeUntilEvent() {
        if (events.isEmpty()) {
            System.out.println("No events available.");
            return;
        }

        // Displays list of events for selection
        System.out.println("\nSelect an event:");
        for (int i = 0; i < events.size(); i++) {
            System.out.println((i + 1) + ". " + events.get(i).getName());
        }

        try {
            System.out.print("Enter event number: ");
            int eventNumber = Integer.parseInt(scanner.nextLine()) - 1;

            if (eventNumber >= 0 && eventNumber < events.size()) {
                Event event = events.get(eventNumber);

                // Check if the event has already occurred
                if (!ZonedDateTime.now().isBefore(event.getDateTime())) {
                    System.out.println("This event has already occurred.");
                    return;
                }

                // Calculate and display the time remaining
                Duration timeUntil = event.timeUntilEvent();
                long days    = timeUntil.toDays();
                long hours   = timeUntil.toHoursPart();
                long minutes = timeUntil.toMinutesPart();
                long seconds = timeUntil.toSecondsPart();

                System.out.println("Time until " + event.getName() + ": " +
                        days + " days, " + hours + " hours, " +
                        minutes + " minutes, " + seconds + " seconds");
            } else {
                System.out.println("Invalid event number.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }
    }

    // Method to convert event time to a different timezone
    private void convertEventTime() {
        if (events.isEmpty()) {
            System.out.println("No events available.");
            return;
        }

        // Display list of events for selection
        System.out.println("\nSelect an event:");
        for (int i = 0; i < events.size(); i++) {
            System.out.println((i + 1) + ". " + events.get(i).getName());
        }

        try {
            System.out.print("Enter event number: ");
            int eventNumber = Integer.parseInt(scanner.nextLine()) - 1;

            if (eventNumber >= 0 && eventNumber < events.size()) {
                Event event = events.get(eventNumber);

                // Get target timezone from user
                System.out.print("Enter target timezone (e.g., America/New_York, Europe/London): ");
                String targetTimezone = scanner.nextLine();

                try {
                    // Convert and display event time in the target timezone
                    ZonedDateTime convertedTime = event.convertToTimezone(targetTimezone);
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm z");
                    System.out.println("Event in " + targetTimezone + ": " + convertedTime.format(formatter));
                } catch (Exception e) {
                    System.out.println("Invalid timezone. Please try again.");
                }
            } else {
                System.out.println("Invalid event number.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }
    }

    // Method to find events within a specific number of days from now
    private void findUpcomingEvents() {
        if (events.isEmpty()) {
            System.out.println("No events available.");
            return;
        }

        try {
            System.out.print("Enter number of days to look ahead: ");
            int days = Integer.parseInt(scanner.nextLine());

            // Define the time window
            ZonedDateTime now     = ZonedDateTime.now();
            ZonedDateTime endDate = now.plusDays(days);

            System.out.println("\nEvents in the next " + days + " days:");
            boolean found = false;

            // Check each event if it falls within the time window
            for (Event event : events) {
                ZonedDateTime eventTime = event.getDateTime();
                if (eventTime.isAfter(now) && eventTime.isBefore(endDate)) {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm z");
                    System.out.println("- " + event.getName() + " - " + eventTime.format(formatter));
                    found = true;
                }
            }

            if (!found) {
                System.out.println("No events found in the next " + days + " days.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }
    }
}