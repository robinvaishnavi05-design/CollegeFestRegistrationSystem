
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n===== COLLEGE FEST REGISTRATION SYSTEM =====");
            System.out.println("1. View Fest Events");
            System.out.println("2. Register Participant");
            System.out.println("3. View Participants");
            System.out.println("4. Manage Volunteers");
            System.out.println("5. Exit");

            System.out.print("Enter your choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    EventManager.viewEvents();
                    break;

                case 2:
                    ParticipantManager.registerParticipant(sc);
                    break;

                case 3:
                    sc.nextLine();
                    ParticipantViewer.viewParticipants(sc);
                    break;

                case 4:
                    sc.nextLine();
                    VolunteerManager.manageVolunteers(sc);
                    break;

                case 5:
                    System.out.println("Thank you for using our system!");
                    break;

                default:
                    System.out.println("Invalid choice. Try again.");
            }

        } while (choice != 5);

        sc.close();
    }
}
