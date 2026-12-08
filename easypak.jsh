import java.io.FileInputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

class Easypak {
    static Scanner scanner;

    static void printHelp() {
        System.out.println("Easypak - Tiny JShell Flatpak Manager\n");
        System.out.println("Usage:");
        System.out.println("  easypak                 Open the interactive menu");
        System.out.println("  easypak <app name>      Search Flathub and install an app");
        System.out.println("  easypak remove          List and uninstall installed Flatpaks");
        System.out.println("  easypak -he             Show this help message\n");
        System.out.println("Examples:");
        System.out.println("  easypak vlc");
        System.out.println("  easypak video editor");
        System.out.println("  easypak remove");
    }

    static void installApp(String query) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        String jsonBody = "{\"query\":\"" + query.replace("\"", "") + "\"}";
        String apiUrl = "https://flathub.org" + "/api/v2/search";
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(apiUrl))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
            .build();

        String response = client.send(request, HttpResponse.BodyHandlers.ofString()).body();
        Matcher matcher = Pattern.compile("\"name\":\"([^\"]+)\".*?\"app_id\":\"([^\"]+)\"").matcher(response);
        List<String[]> apps = new ArrayList<>();

        while (matcher.find() && apps.size() < 8) {
            apps.add(new String[]{matcher.group(1), matcher.group(2)});
        }

        if (apps.isEmpty()) {
            System.out.println("No Flatpaks found for: " + query);
            return;
        }

        for (int i = 0; i < apps.size(); i++) {
            System.out.printf("[%d] %s (%s)%n", i + 1, apps.get(i)[0], apps.get(i)[1]);
        }

        System.out.print("\nSelect number to install (or Enter to cancel): ");
        String input = scanner.nextLine().trim();

        if (input.matches("\\d+")) {
            int idx = Integer.parseInt(input) - 1;
            if (idx >= 0 && idx < apps.size()) {
                String appId = apps.get(idx)[1];
                System.out.println("\nInstalling " + appId + "...");
                new ProcessBuilder("flatpak", "install", "-y", "flathub", appId)
                    .inheritIO().start().waitFor();
            }
        }
    }

    static void removeApp() throws Exception {
        Process process = new ProcessBuilder("flatpak", "list", "--app", "--columns=name,application").start();
        String output = new String(process.getInputStream().readAllBytes()).trim();

        if (output.isEmpty()) {
            System.out.println("No Flatpak apps installed.");
            return;
        }

        String[] lines = output.split("\n");
        for (int i = 0; i < lines.length; i++) {
            String[] parts = lines[i].split("\t");
            String name = parts.length > 0 ? parts[0] : "Unknown";
            String id = parts.length > 1 ? parts[1] : lines[i];
            System.out.printf("[%d] %s (%s)%n", i + 1, name, id);
        }

        System.out.print("\nSelect number to remove (or Enter to cancel): ");
        String input = scanner.nextLine().trim();

        if (input.matches("\\d+")) {
            int idx = Integer.parseInt(input) - 1;
            if (idx >= 0 && idx < lines.length) {
                String[] parts = lines[idx].split("\t");
                String appId = parts.length > 1 ? parts[1] : lines[idx];
                System.out.println("\nRemoving " + appId + "...");
                new ProcessBuilder("flatpak", "uninstall", "-y", appId)
                    .inheritIO().start().waitFor();
            }
        }
    }

    static void start() throws Exception {
        scanner = new Scanner(new FileInputStream("/dev/tty"));
        String args = System.getProperty("easypak.args", "").trim();

        if (!args.isEmpty()) {
            if (args.equalsIgnoreCase("-he")) {
                printHelp();
            } else if (args.equalsIgnoreCase("remove") || args.equalsIgnoreCase("uninstall")) {
                removeApp();
            } else {
                installApp(args);
            }
            return;
        }

        System.out.println("=== Easypak ===");
        System.out.println("[1] Install an app");
        System.out.println("[2] Remove an app");
        System.out.println("[3] Help");
        System.out.print("Choose an option: ");

        String choice = scanner.nextLine().trim();
        if (choice.equals("1")) {
            System.out.print("Search Flathub: ");
            String query = scanner.nextLine().trim();
            if (!query.isEmpty()) installApp(query);
        } else if (choice.equals("2")) {
            removeApp();
        } else if (choice.equals("3")) {
            printHelp();
        }
    }
}

Easypak.start();
/exit
