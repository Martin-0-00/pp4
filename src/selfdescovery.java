import java.util.Scanner;

public class selfdescovery {

    static Scanner input = new Scanner(System.in);

    // Progress tracking
    static boolean journalDone = false;
    static boolean tvDone = false;
    static boolean basementDone = false;

    // TRUE growth tracking
    static boolean acceptedJournal = false;
    static boolean acceptedTV = false;
    static boolean acceptedBasement = false;

    public static void main(String[] args) {
        startGame();
    }

    public static void startGame() {
        System.out.println("You wake up in your old home...");
        System.out.println("It feels quiet... heavy...");
        System.out.println("'You cannot leave until you face yourself.'");

        System.out.println("\nPress Enter to continue...");
        input.nextLine();

        hallway();
    }

    // MAIN HUB
    public static void hallway() {
        System.out.println("\n--- Hallway ---");
        System.out.println("1. Bedroom");
        System.out.println("2. Living Room");
        System.out.println("3. Basement");
        System.out.println("4. Try to Leave");
        System.out.print("> ");

        String choice = input.nextLine();

        switch (choice) {
            case "1":
                bedroom();
                break;
            case "2":
                livingRoom();
                break;
            case "3":
                basement();
                break;
            case "4":
                tryLeave();
                break;
            default:
                hallway();
        }
    }

    // BEDROOM
    public static void bedroom() {
        System.out.println("\n--- Bedroom ---");

        if (!journalDone) {
            System.out.println("You see your old journal.");
            System.out.println("Do you open it? (yes/no)");
            String choice = input.nextLine();

            if (choice.equalsIgnoreCase("yes")) {
                System.out.println("\nYou read about a moment you avoided a big opportunity.");
                System.out.println("You were afraid... so you did nothing.");

                System.out.println("\nDo you accept this part of yourself? (yes/no)");
                choice = input.nextLine();

                if (choice.equalsIgnoreCase("yes")) {
                    System.out.println("You accept your fear... and learn from it.");
                    acceptedJournal = true;
                } else {
                    System.out.println("You close it... but the feeling stays.");
                }

                journalDone = true;
            }
        } else {
            System.out.println("You already faced this memory.");
        }

        hallway();
    }

    // LIVING ROOM
    public static void livingRoom() {
        System.out.println("\n--- Living Room ---");

        if (!tvDone) {
            System.out.println("A TV turns on...");
            System.out.println("It shows a failure you never moved on from.");

            System.out.println("Do you watch it? (yes/no)");
            String choice = input.nextLine();

            if (choice.equalsIgnoreCase("yes")) {
                System.out.println("\nYou relive the moment...");
                System.out.println("You realize it helped shape who you are.");

                System.out.println("\nDo you accept it? (yes/no)");
                choice = input.nextLine();

                if (choice.equalsIgnoreCase("yes")) {
                    System.out.println("You forgive yourself.");
                    acceptedTV = true;
                } else {
                    System.out.println("You still blame yourself.");
                }

            } else {
                System.out.println("\nYou turn away... but it keeps playing in your mind.");
            }

            tvDone = true;
        } else {
            System.out.println("The TV is now silent.");
        }

        hallway();
    }

    // BASEMENT (FEAR PUZZLE)
    public static void basement() {
        System.out.println("\n--- Basement ---");

        if (!basementDone) {
            System.out.println("It’s dark...");
            System.out.println("A locked box sits in front of you.");
            System.out.println("A message appears:");
            System.out.println("'Say your fear out loud.'");

            System.out.print("> ");
            String fear = input.nextLine();

            if (fear.length() > 2) {
                System.out.println("\nThe box unlocks.");
                System.out.println("Inside is a memory of a risk you never took.");

                System.out.println("\nDo you accept that fear held you back? (yes/no)");
                String choice = input.nextLine();

                if (choice.equalsIgnoreCase("yes")) {
                    System.out.println("You face it... and take control.");
                    acceptedBasement = true;
                } else {
                    System.out.println("You hesitate... still unsure.");
                }

                basementDone = true;
            } else {
                System.out.println("Nothing happens...");
            }
        } else {
            System.out.println("There is nothing left here.");
        }

        hallway();
    }

    // TRY TO LEAVE
    public static void tryLeave() {
        if (!journalDone || !tvDone || !basementDone) {
            System.out.println("\nThe door won't open.");
            System.out.println("'You are not done yet.'");
            hallway();
        } else {
            ending();
        }
    }

    // TRUE ENDING SYSTEM
    public static void ending() {
        System.out.println("\nYou stand at the door...");
        System.out.println("This time... it opens.");

        // TRUE GROWTH ENDING
        if (acceptedJournal && acceptedTV && acceptedBasement) {
            System.out.println("\nYou stop before stepping out.");
            System.out.println("You think about everything you've faced...");

            System.out.println("\nThe fear...");
            System.out.println("The regret...");
            System.out.println("The missed chances...");

            System.out.println("\nYou no longer run from them.");
            System.out.println("You understand them.");
            System.out.println("They are part of you... but they do not control you.");

            System.out.println("\nYou forgive yourself.");
            System.out.println("You accept yourself.");

            System.out.println("\nYou step outside... free.");
            System.out.println("For the first time, you have truly grown.");

        } else {
            System.out.println("\nYou step outside...");
            System.out.println("But something still feels unfinished.");
            System.out.println("There are parts of yourself you couldn't face.");

            System.out.println("\nMaybe one day... you will return.");
        }

        System.out.println("\nTHE END");
    }
}