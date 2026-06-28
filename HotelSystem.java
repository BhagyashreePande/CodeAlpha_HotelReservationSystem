import java.io.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;

// ==========================================
// 1. ROOM CLASS
// ==========================================
class Room implements Serializable {
    private int roomNumber;
    private String category; 
    private double pricePerNight;
    private boolean isAvailable;

    public Room(int roomNumber, String category, double pricePerNight) {
        this.roomNumber = roomNumber;
        this.category = category;
        this.pricePerNight = pricePerNight;
        this.isAvailable = true;
    }

    public int getRoomNumber() { return roomNumber; }
    public String getCategory() { return category; }
    public double getPricePerNight() { return pricePerNight; }
    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }

    @Override
    public String toString() {
        String statusStr = isAvailable ? " AVAILABLE" : " BOOKED";
        return String.format("|   %-8d | %-12s | Rs %-14.2f | %-13s |", 
                roomNumber, category, pricePerNight, statusStr);
    }

    public String toFileString() {
        return roomNumber + "," + category + "," + pricePerNight + "," + isAvailable;
    }

    public static Room fromFileString(String line) {
        String[] parts = line.split(",");
        Room room = new Room(Integer.parseInt(parts[0].trim()), parts[1].trim(), Double.parseDouble(parts[2].trim()));
        room.setAvailable(Boolean.parseBoolean(parts[3].trim()));
        return room;
    }
}

// ==========================================
// 2. RESERVATION CLASS
// ==========================================
class Reservation {
    private String reservationId;
    private String guestName;
    private int roomNumber;
    private String checkInDate;
    private String checkOutDate;
    private double totalAmount;
    private boolean isPaid;

    public Reservation(String guestName, int roomNumber, String checkInDate, String checkOutDate, double totalAmount, boolean isPaid) {
        this.reservationId = "RES" + (1000 + new Random().nextInt(9000));
        this.guestName = guestName;
        this.roomNumber = roomNumber;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.totalAmount = totalAmount;
        this.isPaid = isPaid;
    }

    public Reservation(String reservationId, String guestName, int roomNumber, String checkInDate, String checkOutDate, double totalAmount, boolean isPaid) {
        this.reservationId = reservationId;
        this.guestName = guestName;
        this.roomNumber = roomNumber;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.totalAmount = totalAmount;
        this.isPaid = isPaid;
    }

    public String getReservationId() { return reservationId; }
    public int getRoomNumber() { return roomNumber; }
    public double getTotalAmount() { return totalAmount; }

    @Override
    public String toString() {
        return String.format("| %-7s | %-16s | %-8d | %-10s | %-10s | Rs %-9.2f |", 
                reservationId, guestName, roomNumber, checkInDate, checkOutDate, totalAmount);
    }

    public String toFileString() {
        return reservationId + "," + guestName + "," + roomNumber + "," + checkInDate + "," + checkOutDate + "," + totalAmount + "," + isPaid;
    }

    public static Reservation fromFileString(String line) {
        String[] parts = line.split(",");
        return new Reservation(parts[0].trim(), parts[1].trim(), Integer.parseInt(parts[2].trim()), parts[3].trim(), parts[4].trim(), Double.parseDouble(parts[5].trim()), Boolean.parseBoolean(parts[6].trim()));
    }
}

// ==========================================
// 3. HOTEL MANAGER (BUSINESS LOGIC & I/O)
// ==========================================
class HotelManager {
    private List<Room> rooms = new ArrayList<>();
    private List<Reservation> reservations = new ArrayList<>();
    private final String ROOMS_FILE = "rooms.txt";
    private final String BOOKINGS_FILE = "bookings.txt";

    public HotelManager() {
        loadRooms();
        loadReservations();
    }

    private void loadRooms() {
        File file = new File(ROOMS_FILE);
        if (!file.exists()) {
            rooms.add(new Room(101, "Standard", 2500.00));
            rooms.add(new Room(102, "Standard", 2500.00));
            rooms.add(new Room(201, "Deluxe", 4500.00));
            rooms.add(new Room(202, "Deluxe", 4500.00));
            rooms.add(new Room(301, "Suite", 8000.00));
            rooms.add(new Room(302, "Suite", 8000.00));
            rooms.add(new Room(303, "Suite", 8000.00));
            saveRooms();
        } else {
            try (BufferedReader reader = new BufferedReader(new FileReader(ROOMS_FILE))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if(!line.trim().isEmpty()) {
                        rooms.add(Room.fromFileString(line));
                    }
                }
            } catch (IOException e) {
                System.out.println("Error loading rooms: " + e.getMessage());
            }
        }
    }

    public void loadReservations() {
        File file = new File(BOOKINGS_FILE);
        if (!file.exists()) return;
        reservations.clear(); 
        try (BufferedReader reader = new BufferedReader(new FileReader(BOOKINGS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if(!line.trim().isEmpty()) {
                    reservations.add(Reservation.fromFileString(line));
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading reservations: " + e.getMessage());
        }
    }

    public void saveRooms() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(ROOMS_FILE))) {
            for (Room room : rooms) {
                writer.println(room.toFileString());
            }
        } catch (IOException e) {
            System.out.println("Error saving rooms: " + e.getMessage());
        }
    }

    public void saveReservations() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(BOOKINGS_FILE))) {
            for (Reservation res : reservations) {
                writer.println(res.toFileString());
            }
        } catch (IOException e) {
            System.out.println("Error saving reservations: " + e.getMessage());
        }
    }

    public void displayAvailableRooms(String category) {
        System.out.println("\n+------------+--------------+-------------------+---------------+");
        System.out.println("| Room No.   | Category     |    Price          |   Status      |");
        boolean found = false;
        for (Room room : rooms) {
            if (room.isAvailable() && room.getCategory().trim().equalsIgnoreCase(category.trim())) {
                System.out.println(room);
                found = true;
            }
        }
        System.out.println("+------------+--------------+-------------------+---------------+");
        if (!found) System.out.println("No available rooms found in the '" + category + "' category.");
    }

    public void displayAllRooms() {
        System.out.println("\n=================================================================");
        System.out.println("               HOTEL ROOM LIVE STATUS DASHBOARD             ");
        System.out.println("=================================================================");
        System.out.println("+------------+--------------+-------------------+---------------+");
        System.out.println("| Room No.   | Category     | Price             |  Status       |");
        System.out.println("+------------+--------------+-------------------+---------------+");
        for (Room room : rooms) {
            System.out.println(room);
        }
        System.out.println("+------------+--------------+-------------------+---------------+");
        System.out.println("=================================================================\n");
    }

    public void displayAllReservations() {
        loadReservations(); 
        System.out.println("\n==================================================================================");
        System.out.println("                      MASTER GUEST RESERVATION LOG                       ");
        System.out.println("==================================================================================");
        System.out.println("+---------+------------------+----------+------------+------------+--------------+");
        System.out.println("| Book ID | Guest Name       | Room No. | Check-In   | Check-Out  | Total Paid   |");
        System.out.println("+---------+------------------+----------+------------+------------+--------------+");
        
        if (reservations.isEmpty()) {
            System.out.println("|                No reservations recorded in the database file.          |");
        } else {
            for (Reservation res : reservations) {
                System.out.println(res);
            }
        }
        System.out.println("+---------+------------------+----------+------------+------------+--------------+");
        System.out.println("==================================================================================\n");
    }

    public Room validateAndGetRoom(int roomNumber, String category) {
        for (Room room : rooms) {
            if (room.getRoomNumber() == roomNumber && room.isAvailable() && room.getCategory().trim().equalsIgnoreCase(category.trim())) {
                return room;
            }
        }
        return null;
    }

    public void createBooking(Reservation res, Room room) {
        reservations.add(res);
        room.setAvailable(false);
        saveRooms();
        saveReservations();
    }

    public boolean cancelBooking(String id) {
        loadReservations();
        Reservation target = null;
        for (Reservation res : reservations) {
            if (res.getReservationId().equalsIgnoreCase(id.trim())) {
                target = res;
                break;
            }
        }
        if (target != null) {
            for (Room room : rooms) {
                if (room.getRoomNumber() == target.getRoomNumber()) {
                    room.setAvailable(true);
                    break;
                }
            }
            reservations.remove(target);
            saveRooms();
            saveReservations();
            return true;
        }
        return false;
    }
}

// ==========================================
// 4. MAIN INTERACTIVE APPLICATION
// ==========================================
public class HotelSystem {
    private static final Scanner scanner = new Scanner(System.in);
    private static final HotelManager manager = new HotelManager();
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

    public static void main(String[] args) {
        dateFormat.setLenient(false);
        while (true) {
            System.out.println("========= GRAND HORIZON HOTEL =========");
            System.out.println("1. Search Available Rooms By Category");
            System.out.println("2. Book a Room (With Payment Simulation)");
            System.out.println("3. View All Booking Details"); 
            System.out.println("4. Cancel a Reservation");
            System.out.println("5. View Full Room Status Report");
            System.out.println("6. Exit Application");
            System.out.print("Please choose an option (1-6): ");

            String choice = scanner.nextLine().trim();
            if (choice.isEmpty()) continue;

            switch (choice) {
                case "1": searchRooms(); break;
                case "2": bookRoom(); break;
                case "3": manager.displayAllReservations(); break; 
                case "4": cancelBooking(); break;
                case "5": manager.displayAllRooms(); break;
                case "6":
                    System.out.println("Thank you for using Grand Horizon System!");
                    System.exit(0);
                default:
                    System.out.println(" Invalid entry. Please choose an option from 1 to 6.");
            }
            
            System.out.println("\nPress ENTER to return to Main Menu...");
            scanner.nextLine();
        }
    }

    private static void searchRooms() {
        System.out.print("Enter room category (Standard / Deluxe / Suite): ");
        String cat = scanner.nextLine().trim();
        
        if (!cat.equalsIgnoreCase("Standard") && !cat.equalsIgnoreCase("Deluxe") && !cat.equalsIgnoreCase("Suite")) {
            System.out.println(" Invalid category selected! Please enter Standard, Deluxe, or Suite.");
            return;
        }
        manager.displayAvailableRooms(cat);
    }

    private static void bookRoom() {
        System.out.print("Enter target Category (Standard/Deluxe/Suite): ");
        String category = scanner.nextLine().trim();
        
        if (!category.equalsIgnoreCase("Standard") && !category.equalsIgnoreCase("Deluxe") && !category.equalsIgnoreCase("Suite")) {
            System.out.println(" Invalid category selected!");
            return;
        }
        
        manager.displayAvailableRooms(category);

        System.out.print("\nEnter Room Number you wish to book: ");
        int roomNum;
        try {
            roomNum = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid room layout digits.");
            return;
        }

        Room selectedRoom = manager.validateAndGetRoom(roomNum, category);
        if (selectedRoom == null) {
            System.out.println("Error: Room is either occupied or doesn't match the selected category!");
            return;
        }

        System.out.print("Enter Guest Full Name: ");
        String guestName = scanner.nextLine().trim();

        System.out.print("Enter Check-in Date (YYYY-MM-DD): ");
        String checkIn = scanner.nextLine().trim();
        System.out.print("Enter Check-out Date (YYYY-MM-DD): ");
        String checkOut = scanner.nextLine().trim();

        try {
            Date d1 = dateFormat.parse(checkIn);
            Date d2 = dateFormat.parse(checkOut);
            long difference = d2.getTime() - d1.getTime();
            long days = TimeUnit.DAYS.convert(difference, TimeUnit.MILLISECONDS);

            if (days <= 0) {
                System.out.println("Error: Check-out date must be after check-in date!");
                return;
            }

            double totalCost = days * selectedRoom.getPricePerNight();
            System.out.printf("Total Stay duration: %d days. Total Due: Rs %.2f\n", days, totalCost);

            System.out.println("\n--- Gateway Payment Simulation ---");
            System.out.print("Enter UPI ID or Card Number: ");
            String billingDetails = scanner.nextLine().trim();
            System.out.print("Processing deposit funds... Press enter to authorize transaction");
            scanner.nextLine();

            System.out.println("Payment Approved successfully.");
            Reservation confirmation = new Reservation(guestName, roomNum, checkIn, checkOut, totalCost, true);
            manager.createBooking(confirmation, selectedRoom);

            System.out.println("\nBooking Confirmed successfully!");
            System.out.println("YOUR RESERVATION ID IS: " + confirmation.getReservationId());

        } catch (ParseException e) {
            System.out.println("Error: Invalid date layout formatting.");
        }
    }

    private static void cancelBooking() {
        System.out.print("Enter your Reservation ID to cancel: ");
        String id = scanner.nextLine().trim();
        boolean success = manager.cancelBooking(id);
        if (success) {
            System.out.println("Reservation cancelled successfully! Room is now available again.");
        } else {
            System.out.println("Reservation ID not found.");
        }
    }
}