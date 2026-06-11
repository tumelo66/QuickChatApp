import java.util.Scanner;

public class UserSession {
    private static String currentUser = null;

    public static boolean login(Scanner scanner) {
        System.out.print("Username: ");
        String user = scanner.nextLine();
        System.out.print("Password: ");
        String pass = scanner.nextLine();

        if ("user".equals(user) && "pass".equals(pass)) {
            currentUser = user;
            System.out.println("Login successful. Welcome " + user);
            return true;
        } else {
            System.out.println("Invalid credentials. Access denied.");
            return false;
        }
    }

    public static String getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }
}