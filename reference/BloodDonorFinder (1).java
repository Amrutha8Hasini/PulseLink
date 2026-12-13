
import java.util.*;

// ============================================================
// MEMBER 1 - Donor class, constructor and display
// ============================================================
class Donor {
    int id;
    String name;
    int age;
    String bloodGroup;
    String location;
    String phone;
    boolean available;

    Donor(int id, String name, int age, String bloodGroup,
          String location, String phone) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.bloodGroup = bloodGroup;
        this.location = location;
        this.phone = phone;
        this.available = true;
    }

    void display() {
        System.out.println("\n----------------------------");
        System.out.println("Donor ID     : " + id);
        System.out.println("Name         : " + name);
        System.out.println("Age          : " + age);
        System.out.println("Blood Group  : " + bloodGroup);
        System.out.println("Location     : " + location);
        System.out.println("Phone        : " + phone);
        System.out.println("Availability : " +
                (available ? "Available" : "Not Available"));
        System.out.println("----------------------------");
    }
}

// ============================================================
// MEMBER 2 - Data storage, helper methods and input validation
// ============================================================
public class BloodDonorFinder {

    static ArrayList<Donor> donors = new ArrayList<>();
    static Scanner sc = new Scanner(System.in);

    static String[] bloodGroups = {
        "A+", "A-", "B+", "B-",
        "AB+", "AB-", "O+", "O-"
    };

    // Find donor using ID
    static Donor findDonor(int id) {
        for (Donor d : donors) {
            if (d.id == id) {
                return d;
            }
        }
        return null;
    }

    // Read a non-empty string
    static String readText(String message) {
        while (true) {
            System.out.print(message);
            String value = sc.nextLine().trim();

            if (!value.isEmpty()) {
                return value;
            }

            System.out.println("Input cannot be empty!");
        }
    }

    // Read a valid integer
    static int readInteger(String message) {
        while (true) {
            System.out.print(message);
            String input = sc.nextLine().trim();

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number!");
            }
        }
    }

    // Validate blood group
    static String readBloodGroup() {
        while (true) {
            String group = readText("Enter Blood Group: ")
                    .toUpperCase();

            for (String bg : bloodGroups) {
                if (bg.equals(group)) {
                    return group;
                }
            }

            System.out.println("Invalid Blood Group!");
            System.out.println("Valid groups: A+, A-, B+, B-, AB+, AB-, O+, O-");
        }
    }

    // Validate age
    static int readAge() {
        while (true) {
            int age = readInteger("Enter Age: ");

            if (age >= 18 && age <= 65) {
                return age;
            }

            System.out.println("Age must be between 18 and 65!");
        }
    }

    // Validate phone number
    static String readPhone() {
        while (true) {
            String phone = readText("Enter Phone Number: ");

            if (!phone.matches("[0-9]{10}")) {
                System.out.println("Enter a valid 10-digit phone number!");
                continue;
            }

            boolean duplicate = false;

            for (Donor d : donors) {
                if (d.phone.equals(phone)) {
                    duplicate = true;
                    break;
                }
            }

            if (duplicate) {
                System.out.println("Phone number already registered!");
            } else {
                return phone;
            }
        }
    }

// ============================================================
// MEMBER 3 - Donor registration
// ============================================================
    // Register donor
    static void registerDonor() {

        System.out.println("\n--- DONOR REGISTRATION ---");

        int id;

        while (true) {
            id = readInteger("Enter Donor ID: ");

            if (id <= 0) {
                System.out.println("Donor ID must be positive!");
            } else if (findDonor(id) != null) {
                System.out.println("Donor ID already exists!");
            } else {
                break;
            }
        }

        String name = readText("Enter Name: ");
        int age = readAge();
        String group = readBloodGroup();
        String location = readText("Enter Location: ");
        String phone = readPhone();

        Donor d = new Donor(id, name, age, group,
                location, phone);

        donors.add(d);

        System.out.println("\nDonor registered successfully!");
    }

// ============================================================
// MEMBER 4 - DONOR SEARCH  - START
// ============================================================
    // Search using blood group and location
    static void searchByBloodGroupAndLocation() {

        if (donors.isEmpty()) {
            System.out.println("No donor records available.");
            return;
        }

        System.out.println("\n--- SEARCH BY BLOOD GROUP AND LOCATION ---");

        String group = readBloodGroup();
        String location = readText("Enter Location: ");

        boolean found = false;

        for (Donor d : donors) {
            if (d.bloodGroup.equals(group)
                    && d.location.equalsIgnoreCase(location)
                    && d.available) {

                d.display();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No available donors found!");
        }
    }

    // Search using blood group only
    static void searchByBloodGroup() {

        if (donors.isEmpty()) {
            System.out.println("No donor records available.");
            return;
        }

        System.out.println("\n--- SEARCH BY BLOOD GROUP ---");

        String group = readBloodGroup();
        boolean found = false;

        for (Donor d : donors) {
            if (d.bloodGroup.equals(group) && d.available) {
                d.display();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No available donors found!");
        }
    }

// ============================================================
//  MEMBER 5 - Availability and donor management
// ============================================================
    // Update availability
    static void updateAvailability() {

        System.out.println("\n--- UPDATE AVAILABILITY ---");

        int id = readInteger("Enter Donor ID: ");

        Donor d = findDonor(id);

        if (d == null) {
            System.out.println("Donor not found!");
            return;
        }

        while (true) {
            System.out.println("1. Available");
            System.out.println("2. Not Available");

            int choice = readInteger("Enter choice: ");

            if (choice == 1) {
                d.available = true;
                break;
            } else if (choice == 2) {
                d.available = false;
                break;
            } else {
                System.out.println("Invalid choice!");
            }
        }

        System.out.println("Availability updated successfully!");
    }

    // Display all donors
    static void displayAllDonors() {

        System.out.println("\n--- ALL DONOR DETAILS ---");

        if (donors.isEmpty()) {
            System.out.println("No donor records available.");
            return;
        }

        for (Donor d : donors) {
            d.display();
        }

        System.out.println("Total Donors: " + donors.size());

        int count = 0;

        for (Donor d : donors) {
            if (d.available) {
                count++;
            }
        }

        System.out.println("Available Donors: " + count);
    }

    // Update donor details
    static void updateDonorDetails() {

        System.out.println("\n--- UPDATE DONOR DETAILS ---");

        int id = readInteger("Enter Donor ID: ");

        Donor d = findDonor(id);

        if (d == null) {
            System.out.println("Donor not found!");
            return;
        }

        while (true) {
            System.out.println("\n1. Update Name");
            System.out.println("2. Update Age");
            System.out.println("3. Update Blood Group");
            System.out.println("4. Update Location");
            System.out.println("5. Update Phone Number");
            System.out.println("6. Finish Updating");

            int choice = readInteger("Enter choice: ");

            switch (choice) {
                case 1:
                    d.name = readText("Enter New Name: ");
                    break;

                case 2:
                    d.age = readAge();
                    break;

                case 3:
                    d.bloodGroup = readBloodGroup();
                    break;

                case 4:
                    d.location = readText("Enter New Location: ");
                    break;

                case 5:
                    String phone;

                    while (true) {
                        phone = readText("Enter New Phone Number: ");

                        if (!phone.matches("[0-9]{10}")) {
                            System.out.println("Enter a valid 10-digit number!");
                            continue;
                        }

                        boolean duplicate = false;

                        for (Donor other : donors) {
                            if (other != d && other.phone.equals(phone)) {
                                duplicate = true;
                                break;
                            }
                        }

                        if (duplicate) {
                            System.out.println("Phone number already registered!");
                        } else {
                            break;
                        }
                    }

                    d.phone = phone;
                    break;

                case 6:
                    System.out.println("Donor details updated successfully!");
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    // Delete donor
    static void deleteDonor() {

        System.out.println("\n--- DELETE DONOR ---");

        int id = readInteger("Enter Donor ID: ");

        Donor d = findDonor(id);

        if (d == null) {
            System.out.println("Donor not found!");
            return;
        }

        donors.remove(d);

        System.out.println("Donor deleted successfully!");
    }

// ============================================================
// MEMBER 6 - Sorting and main menu
// ============================================================
    // Sort donors by name
    static void sortDonors() {

        if (donors.isEmpty()) {
            System.out.println("No donor records available.");
            return;
        }

        donors.sort(Comparator.comparing(
                d -> d.name.toLowerCase()));

        System.out.println("\nDonors sorted by name:");

        for (Donor d : donors) {
            d.display();
        }
    }

    // Main method
    public static void main(String[] args) {

        int choice;

        do {
            System.out.println("\n==================================");
            System.out.println("   EMERGENCY BLOOD DONOR FINDER");
            System.out.println("==================================");

            System.out.println("1. Register Donor");
            System.out.println("2. Search by Blood Group and Location");
            System.out.println("3. Search by Blood Group Only");
            System.out.println("4. Update Donor Availability");
            System.out.println("5. Display All Donors");
            System.out.println("6. Update Donor Details");
            System.out.println("7. Delete Donor");
            System.out.println("8. Sort Donors by Name");
            System.out.println("9. Exit");

            choice = readInteger("Enter Your Choice: ");

            switch (choice) {

                case 1:
                    registerDonor();
                    break;

                case 2: // Member 4 - Search by blood group and location
                    searchByBloodGroupAndLocation();
                    break;

                case 3: // Member 4 - Search by blood group only
                    searchByBloodGroup();
                    break;

                case 4:
                    updateAvailability();
                    break;

                case 5:
                    displayAllDonors();
                    break;

                case 6:
                    updateDonorDetails();
                    break;

                case 7:
                    deleteDonor();
                    break;

                case 8:
                    sortDonors();
                    break;

                case 9:
                    System.out.println("Thank you for using Blood Donor Finder!");
                    break;

                default:
                    System.out.println("Invalid choice! Please try again.");
            }

        } while (choice != 9);

        sc.close();
    }
}
