import java.util.*;

public class QuickChat {
    private static List<String> sentMessages = new ArrayList<>();
    private static List<String> disregardedMessages = new ArrayList<>();
    private static List<Message> storedMessages = new ArrayList<>();
    private static List<String> messageHashes = new ArrayList<>();
    private static List<String> messageIDs = new ArrayList<>();
    private static int totalSentCount = 0;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Welcome to QuickChat.");

        while (!UserSession.isLoggedIn()) {
            UserSession.login(scanner);
        }

        System.out.print("How many messages do you wish to enter? ");
        int numMessages = scanner.nextInt();
        scanner.nextLine();

        storedMessages = StorageManager.loadAllStoredMessages();

        for (int i = 0; i < numMessages; i++) {
            System.out.println("\n--- New Message " + (i + 1) + " ---");
            
            String recipient = "";
            boolean validRecipient = false;
            while (!validRecipient) {
                System.out.print("Recipient (max 10 chars, starts with +): ");
                recipient = scanner.nextLine();
                Message tempMsg = new Message(UserSession.getCurrentUser(), 0, recipient, "dummy");
                String result = tempMsg.checkRecipientCell();
                if (result.equals("Cell phone number successfully captured.")) {
                    validRecipient = true;
                } else {
                    System.out.println(result + " Please try again.");
                }
            }

            String messageText = "";
            boolean validMessage = false;
            while (!validMessage) {
                System.out.print("Message (max 250 characters): ");
                messageText = scanner.nextLine();
                if (messageText.length() > 250) {
                    int excess = messageText.length() - 250;
                    System.out.println("Message exceeds 250 characters by " + excess + "; please reduce the size.");
                } else {
                    validMessage = true;
                }
            }

            int msgNumber = ++Message.globalCounter;
            Message msg = new Message(UserSession.getCurrentUser(), msgNumber, recipient, messageText);
            int choice = msg.sentMessage(scanner);
            
            switch (choice) {
                case 1:
                    totalSentCount++;
                    sentMessages.add(msg.printMessages());
                    messageHashes.add(msg.getMessageHash());
                    messageIDs.add(msg.getMessageID());
                    System.out.println("Message successfully sent.");
                    System.out.println(msg.printMessages());
                    break;
                case 2:
                    disregardedMessages.add(msg.printMessages());
                    System.out.println("Press 0 to delete the message.");
                    break;
                case 3:
                    storedMessages.add(msg);
                    StorageManager.storeMessage(msg);
                    messageHashes.add(msg.getMessageHash());
                    messageIDs.add(msg.getMessageID());
                    System.out.println("Message successfully stored.");
                    break;
                default:
                    System.out.println("Invalid choice. Message discarded.");
                    disregardedMessages.add(msg.printMessages());
            }
        }

        System.out.println("\nTotal number of messages sent: " + totalSentCount);

        boolean running = true;
        while (running) {
            System.out.println("\n--- Main Menu ---");
            System.out.println("1. Send Messages (already created)");
            System.out.println("2. Show recently sent messages (Coming Soon)");
            System.out.println("3. Quit");
            System.out.println("4. Stored Messages (Part 3)");
            System.out.print("Choose option: ");
            int option = scanner.nextInt();
            scanner.nextLine();

            switch (option) {
                case 1:
                    System.out.println("You have already created all messages. To send more, restart the app.");
                    break;
                case 2:
                    System.out.println("Coming Soon.");
                    break;
                case 3:
                    System.out.println("Goodbye!");
                    running = false;
                    break;
                case 4:
                    storedMessagesMenu(scanner);
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
        scanner.close();
    }

    private static void storedMessagesMenu(Scanner scanner) {
        boolean back = false;
        while (!back) {
            System.out.println("\n=== Stored Messages Manager ===");
            System.out.println("a. Display sender and recipient of all stored messages");
            System.out.println("b. Display the longest stored message");
            System.out.println("c. Search for a message ID and display recipient and message");
            System.out.println("d. Search for all messages stored for a particular recipient");
            System.out.println("e. Delete a message using the message hash");
            System.out.println("f. Display report (full details) of all stored messages");
            System.out.println("g. Back to Main Menu");
            System.out.print("Your choice: ");
            String choice = scanner.nextLine();

            switch (choice.toLowerCase()) {
                case "a":
                    for (Message m : storedMessages) {
                        System.out.println("Sender: " + m.getSender() + ", Recipient: " + m.getRecipient());
                    }
                    break;
                case "b":
                    Message longest = null;
                    for (Message m : storedMessages) {
                        if (longest == null || m.getMessageText().length() > longest.getMessageText().length()) {
                            longest = m;
                        }
                    }
                    if (longest != null) {
                        System.out.println("Longest stored message:\n" + longest.printMessages());
                    } else {
                        System.out.println("No stored messages.");
                    }
                    break;
                case "c":
                    System.out.print("Enter Message ID: ");
                    String searchId = scanner.nextLine();
                    boolean found = false;
                    for (Message m : storedMessages) {
                        if (m.getMessageID().equals(searchId)) {
                            System.out.println("Recipient: " + m.getRecipient() + "\nMessage: " + m.getMessageText());
                            found = true;
                            break;
                        }
                    }
                    if (!found) System.out.println("Message ID not found.");
                    break;
                case "d":
                    System.out.print("Enter recipient number: ");
                    String recipient = scanner.nextLine();
                    boolean any = false;
                    for (Message m : storedMessages) {
                        if (m.getRecipient().equals(recipient)) {
                            System.out.println("Message: " + m.getMessageText());
                            any = true;
                        }
                    }
                    if (!any) System.out.println("No messages for that recipient.");
                    break;
                case "e":
                    System.out.print("Enter Message Hash: ");
                    String hash = scanner.nextLine();
                    Iterator<Message> iter = storedMessages.iterator();
                    boolean removed = false;
                    while (iter.hasNext()) {
                        if (iter.next().getMessageHash().equals(hash)) {
                            iter.remove();
                            removed = true;
                        }
                    }
                    if (removed) {
                        StorageManager.saveAllStoredMessages(storedMessages);
                        System.out.println("Message deleted.");
                    } else {
                        System.out.println("Hash not found.");
                    }
                    break;
                case "f":
                    for (Message m : storedMessages) {
                        System.out.println(m.printMessages() + "\n----------------------");
                    }
                    break;
                case "g":
                    back = true;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }
}