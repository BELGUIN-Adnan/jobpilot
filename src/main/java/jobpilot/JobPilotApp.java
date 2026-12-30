package jobpilot;


import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;
import java.util.Scanner;
import java.util.List;

public class JobPilotApp {

    public static void main(String[] args) {
        int choice;
        Scanner scanner = new Scanner(System.in);
        InMemoryApplicationRepository memoRepo = new InMemoryApplicationRepository();
        ApplicationTracker tracker = new ApplicationTracker(memoRepo);
        ApplicationStore store = new ApplicationStore(Path.of("data/applications.json"));
        try {
            List<SavedApplication> savedApps = store.load();
            for (SavedApplication saved : savedApps) {
                memoRepo.restore(saved);
            }
        } catch (IOException e) {
            System.out.println("Could not load saved applications: " + e.getMessage());
            System.out.println("Fix or remove the file before starting JobPilot.");
            return;
        }
        do {
            menu();
            System.out.print("Choose: ");
            choice = choice(scanner);
            switch (choice) {
                case 1 -> {
                    try {
                        Application app = tracker.add(addJobOffer(scanner));
                        storeApplications(store, tracker);
                        System.out.printf("Added as #%d%n", app.getId());
                    } catch (DuplicateOfferException e) {
                        System.out.println("Not added. " + e.getMessage());
                    }
                }
                case 2 -> listAllApps(tracker);
                case 3 -> {
                    changeStatus(tracker, scanner);
                    storeApplications(store, tracker);
                }
                case 4 -> {
                    System.out.print("enter the status: ");
                    listAppsByStatus(tracker, scanner.nextLine());
                }
                case 5 -> statistics(tracker);
                case 6 -> {
                    System.out.print("Search for: ");
                    search(tracker, scanner);
                }
                case 7 -> {
                    System.out.print("enter the company: ");
                    companyReport(tracker, scanner);
                }
                case 0 -> System.out.println("Goodbye!");
                default -> System.out.println("Unknown choice. ");
            }
        } while (choice != 0);
    }

    public static void menu() {
        String menu = """
                === JobPilot v2 ===
                1. Add an application
                2. List all applications
                3. Change a status
                4. Filter by status
                5. Statistics
                6. Search
                7. Company report
                0. Quit
                """;
        System.out.print(menu);
    }

    public static JobOffer addJobOffer(Scanner input) {
        String title;
        String company;
        String city;
        int salary;
        System.out.print("enter the offer title : ");
        title = input.nextLine();
        System.out.print("enter the offer company : ");
        company = input.nextLine();
        System.out.print("enter the offer city : ");
        city = input.nextLine();
        System.out.print("enter the offer salary : ");
        salary = choice(input);
        return new JobOffer(title, company, city, salary);
    }

    public static void storeApplications(ApplicationStore store, ApplicationTracker tracker) {
        try {
            store.save(tracker.all());
        } catch (IOException e) {
            System.out.println("Could not save your applications: " + e.getMessage());
        }
    }

    public static int choice(Scanner scanner) {
        while (true) {
            if (scanner.hasNextInt()) {
                int choice = scanner.nextInt();
                scanner.nextLine();
                return choice;
            } else {
                System.out.println("Invalid input. Please enter a number.");
                scanner.nextLine();
            }
        }
    }

    public static void listAppsByStatus(ApplicationTracker tracker, String text) {
        Status status = Status.fromText(text);
        if (status == null) {
            System.out.println("Unknown status.");
            return;
        }
        List<Application> appByStatus = tracker.byStatus(status);
        if (appByStatus.isEmpty()) {
            System.out.println("No applications with status " + status + ".");
        } else {
            for (Application app : appByStatus) {
                System.out.println(app);
            }
        }
    }

    public static void listAllApps(ApplicationTracker tracker) {

        List<Application> apps = tracker.all();
        if (tracker.size() == 0) {
            System.out.println("No applications yet.");
        } else {
            for (Application app : apps) {
                System.out.println(app);
            }
        }
    }

    public static void changeStatus(ApplicationTracker tracker, Scanner scanner) {
        System.out.print("enter the id : ");
        int choice = choice(scanner);
        if (tracker.findById(choice).isEmpty()) {
            System.out.println("unknown id");
        } else {
            System.out.print("enter the status : ");
            String status = scanner.nextLine();
            Status nextStatus = Status.fromText(status);
            if (nextStatus == null) {
                System.out.println("unknown status.");
                return;
            }
            try {
                tracker.changeStatus(choice, nextStatus);
                System.out.println("done.");
            } catch (ApplicationNotFoundException | IllegalStateException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public static void statistics(ApplicationTracker tracker) {

        Map<Status, Integer> count = (tracker.countByStatus());
        for (Status status : Status.values()) {
            System.out.printf("%s: %d%n", status, count.get(status));
        }
        System.out.printf("Response rate: %.1f%%%n", tracker.responseRate());
        System.out.printf("Average known salary: %.2f MAD%n", tracker.averageSalary());
        String label = tracker.bestOffer()
                .map(app -> app.getOffer().label())
                .orElse("none yet");

        System.out.printf("Best offer: %s%n", label);
    }

    public static void search(ApplicationTracker tracker, Scanner scanner) {
        String choice = scanner.nextLine();
        if (choice.isBlank()) {
            System.out.println("Please type something to search for.");
            return;
        }
        List<Application> result = tracker.search(choice);
        if (result.isEmpty()) {
            System.out.printf("Nothing found for \"%s\".%n", choice.trim());
        } else {
            result.forEach(System.out::println);
        }
    }

    public static void companyReport(ApplicationTracker tracker, Scanner scanner) {
        String choice = scanner.nextLine().trim();
        if (choice.isBlank()) {
            System.out.println("Please type a company to search for.");
            return;
        }
        CompanyReport report = new CompanyReport(tracker.all());
        System.out.println(report.summary(choice));
    }
}