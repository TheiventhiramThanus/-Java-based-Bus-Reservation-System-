/*
 * Bus Reservation System
 */
package busreservation;

import java.util.*;
import java.io.*;
import java.time.*;
import java.time.format.*;

class Customer {
    private String customerId;
    private String name;
    private String mobile;
    private String email;
    private String city;
    private int age;

    public Customer(String customerId, String name, String mobile, String email, String city, int age) {
        this.customerId = customerId;
        this.name = name;
        this.mobile = mobile;
        this.email = email;
        this.city = city;
        this.age = age;
    }

    // Getters
    public String getCustomerId() { return customerId; }
    public String getName() { return name; }
    public String getMobile() { return mobile; }
    public String getEmail() { return email; }
    public String getCity() { return city; }
    public int getAge() { return age; }

    // Setters
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public void setName(String name) { this.name = name; }
    public void setMobile(String mobile) { this.mobile = mobile; }
    public void setEmail(String email) { this.email = email; }
    public void setCity(String city) { this.city = city; }
    public void setAge(int age) { this.age = age; }

    @Override
    public String toString() {
        return customerId + "," + name + "," + mobile + "," + email + "," + city + "," + age;
    }
}

class Reservation {
    private Customer customer;
    private int seatNumber;

    public Reservation(Customer customer, int seatNumber) {
        this.customer = customer;
        this.seatNumber = seatNumber;
    }

    public Customer getCustomer() { return customer; }
    public int getSeatNumber() { return seatNumber; }

    @Override
    public String toString() {
        return "Seat " + seatNumber + " booked by " + customer.getName();
    }
}

class Notification {
    private final String customerId;
    private final String busId;
    private final int seatNumber;
    private final String message;

    public Notification(String customerId, String busId, int seatNumber, String message) {
        this.customerId = customerId;
        this.busId = busId;
        this.seatNumber = seatNumber;
        this.message = message;
    }

    public String getCustomerId() { return customerId; }
    public String getBusId() { return busId; }
    public int getSeatNumber() { return seatNumber; }
    public String getMessage() { return message; }

    @Override
    public String toString() {
        return customerId + "," + busId + "," + seatNumber + "," + message;
    }
}

class Bus {
    private String busId;
    private String startPoint;
    private String endPoint;
    private String startTime;
    private int totalSeats;
    private boolean isAC;
    private double ticketPrice;
    private LinkedList<Reservation> bookedSeats = new LinkedList<>();
    private static Stack<Customer> newestBookings = new Stack<>();

    // Static Queue for waitingQueue with fixed size 100
    Customer[] waitingQueue;
    int front;
    private int rear;
    int maxSize = 100;
    int currentSize;

    public Bus(String busId, int totalSeats, String startPoint, String endPoint, String startTime, boolean isAC, double ticketPrice) throws IllegalArgumentException {
        if (totalSeats <= 0) throw new IllegalArgumentException("Total seats must be positive.");
        if (ticketPrice <= 0) throw new IllegalArgumentException("Ticket price must be positive.");
        this.busId = busId;
        this.totalSeats = totalSeats;
        this.startPoint = startPoint;
        this.endPoint = endPoint;
        this.startTime = startTime;
        this.isAC = isAC;
        this.ticketPrice = ticketPrice;
        // Initialize static queue
        this.waitingQueue = new Customer[maxSize];
        this.front = 0;
        this.rear = -1;
        this.currentSize = 0;
    }

    public String getBusId() { return busId; }
    public String getStartPoint() { return startPoint; }
    public String getEndPoint() { return endPoint; }
    public String getStartTime() { return startTime; }
    public int getTotalSeats() { return totalSeats; }
    public boolean isAC() { return isAC; }
    public double getTicketPrice() { return ticketPrice; }
    public LinkedList<Reservation> getBookedSeats() { return bookedSeats; }
    public static Stack<Customer> getNewestBookings() { return newestBookings; }

    // Custom methods for static queue operations
    public void enqueue(Customer customer) {
        if (isFull()) {
            throw new IllegalStateException("Waiting queue is full.");
        }
        rear = (rear + 1) % maxSize;
        waitingQueue[rear] = customer;
        currentSize++;
    }

    public Customer dequeue() {
        if (isEmpty()) {
            throw new IllegalStateException("Waiting queue is empty.");
        }
        Customer customer = waitingQueue[front];
        waitingQueue[front] = null;
        front = (front + 1) % maxSize;
        currentSize--;
        return customer;
    }

    public boolean isEmpty() {
        return currentSize == 0;
    }

    public boolean isFull() {
        return currentSize == maxSize;
    }

    public void showBusDetails() {
        System.out.println("Bus ID: " + busId + " | Route: " + startPoint + " to " + endPoint +
                " | Time: " + startTime + " | Total Seats: " + totalSeats +
                " | Type: " + (isAC ? "AC" : "Non-AC") + " | Ticket Price: LKR " + ticketPrice);
        int available = totalSeats - bookedSeats.size();
        System.out.println("Seats Available: " + available + " | Booked: " + bookedSeats.size());
    }

    public void showSeatStatus() {
        System.out.println("Seat Status for Bus " + busId + ":");
        for (int i = 1; i <= totalSeats; i++) {
            boolean booked = false;
            for (Reservation r : bookedSeats) {
                if (r.getSeatNumber() == i) {
                    System.out.println("Seat " + i + ": Booked by " + r.getCustomer().getName());
                    booked = true;
                    break;
                }
            }
            if (!booked) {
                System.out.println("Seat " + i + ": Available");
            }
        }
    }

    public String toFileString() {
        return busId + "," + totalSeats + "," + startPoint + "," + endPoint + "," + startTime + "," + isAC + "," + ticketPrice;
    }

    public boolean isSeatAvailable(int seatNumber) {
        if (seatNumber < 1 || seatNumber > totalSeats) return false;
        for (Reservation r : bookedSeats) {
            if (r.getSeatNumber() == seatNumber) return false;
        }
        return true;
    }

    public void bookSeat(Customer customer, int seatNumber) throws IllegalStateException {
        if (!isSeatAvailable(seatNumber)) {
            throw new IllegalStateException("We apologize, but seat " + seatNumber + " is already booked.");
        }
        bookedSeats.add(new Reservation(customer, seatNumber));
        newestBookings.push(customer);
    }

    public void cancelSeat(int seatNumber, Customer customer) throws IllegalStateException {
        boolean found = false;
        Iterator<Reservation> iterator = bookedSeats.iterator();
        while (iterator.hasNext()) {
            Reservation r = iterator.next();
            if (r.getSeatNumber() == seatNumber && r.getCustomer().getCustomerId().equals(customer.getCustomerId())) {
                iterator.remove();
                found = true;
                break;
            }
        }
        if (!found) throw new IllegalStateException("We apologize, but no reservation was found for seat " + seatNumber + ".");
    }

    public Reservation findReservationBySeat(int seatNumber) {
        for (Reservation r : bookedSeats) {
            if (r.getSeatNumber() == seatNumber) return r;
        }
        return null;
    }

    public boolean hasCustomerBooking(Customer customer) {
        for (Reservation r : bookedSeats) {
            if (r.getCustomer().getCustomerId().equals(customer.getCustomerId())) {
                return true;
            }
        }
        return false;
    }
}

public class BusReservation {
    private static Scanner sc = new Scanner(System.in);
    private static LinkedList<Customer> customers = new LinkedList<>();
    private static LinkedList<Bus> buses = new LinkedList<>();
    private static LinkedList<Notification> notifications = new LinkedList<>();
    private static int customerIdCounter = 1;
    private static Queue<Customer> oldestBookings = new LinkedList<>();

    public static void main(String[] args) {
        try {
            loadCustomersFromFile();
            loadBusesFromFile();
            loadReservationsFromFile();
            loadWaitingListFromFile();
            loadNotificationsFromFile();
        } catch (FileNotFoundException e) {
            System.out.println("No previous data files found. Starting fresh: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Error loading data: " + e.getMessage());
        }

        int choice;
        do {
            System.out.println("\n=== Welcome to the Bus Reservation System ====");
            System.out.println("1. Register Customer");
            System.out.println("2. Register Bus");
            System.out.println("3. Search Buses");
            System.out.println("4. Book Seat");
            System.out.println("5. Cancel Booking");
            System.out.println("6. Request New Seat");
            System.out.println("7. View All Bookings");
            System.out.println("8. Manage Customers");
            System.out.println("9. View All Buses");
            System.out.println("10. View Waiting List");
            System.out.println("11. Customer Check");
            System.out.println("12. View Bus Schedule");
            System.out.println("0. Exit");
            System.out.print("Please choose an option: ");
            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("We apologize, but the input is invalid. Please enter a valid number.");
                choice = -1;
                continue;
            }

            try {
                switch (choice) {
                    case 1 -> registerCustomer();
                    case 2 -> registerBus();
                    case 3 -> searchBus();
                    case 4 -> bookSeat();
                    case 5 -> cancelBooking();
                    case 6 -> requestNewSeat();
                    case 7 -> viewAllBookings();
                    case 8 -> viewAllCustomers();
                    case 9 -> viewAllBuses();
                    case 10 -> viewWaitingList();
                    case 11 -> customerCheck();
                    case 12 -> viewBusSchedule();
                    case 0 -> {
                        saveCustomersToFile();
                        saveBusesToFile();
                        saveReservationsToFile();
                        saveWaitingListToFile();
                        saveNotificationsToFile();
                        System.out.println("Data saved successfully. Thank you for using our service!");
                    }
                    default -> System.out.println("We apologize, but the selected option is invalid. Please try again.");
                }
            } catch (IOException e) {
                System.out.println("Error: " + e.getMessage());
            }
        } while (choice != 0);

        sc.close();
    }

    private static void registerCustomer() {
        System.out.println("\n---- Registering Customer (Enter 0, 'back', or 'cancel' to return to the main menu) ----");
        while (true) {
            System.out.print("Please enter Name (e.g., Thanuja Perera): ");
            String name = sc.nextLine().trim();
            if (name.equalsIgnoreCase("0") || name.equalsIgnoreCase("cancel") || name.equalsIgnoreCase("back")) return;
            if (name.isEmpty()) {
                System.out.println("We apologize, but the name cannot be empty. Please try again, or enter 0, 'back', or 'cancel'.");
                continue;
            }

            System.out.print("Please enter Mobile (10 digits, e.g., 0771234567): ");
            String mobile = sc.nextLine().trim();
            if (mobile.equalsIgnoreCase("0") || mobile.equalsIgnoreCase("cancel") || mobile.equalsIgnoreCase("back")) return;
            if (!mobile.matches("\\d{10}")) {
                System.out.println("We apologize, but the mobile number must be exactly 10 digits. Please try again, or enter 0, 'back', or 'cancel'.");
                continue;
            }

            System.out.print("Please enter Email (e.g., thanuja.perera@example.com): ");
            String email = sc.nextLine().trim();
            if (email.equalsIgnoreCase("0") || email.equalsIgnoreCase("cancel") || email.equalsIgnoreCase("back")) return;
            if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
                System.out.println("We apologize, but the email format is invalid. Please try again, or enter 0, 'back', or 'cancel'.");
                continue;
            }

            System.out.print("Please enter City (e.g., Colombo): ");
            String city = sc.nextLine().trim();
            if (city.equalsIgnoreCase("0") || city.equalsIgnoreCase("cancel") || city.equalsIgnoreCase("back")) return;
            if (city.isEmpty()) {
                System.out.println("We apologize, but the city cannot be empty. Please try again, or enter 0, 'back', or 'cancel'.");
                continue;
            }

            System.out.print("Please enter Age (e.g., 30): ");
            String ageInput = sc.nextLine().trim();
            if (ageInput.equalsIgnoreCase("0") || ageInput.equalsIgnoreCase("cancel") || ageInput.equalsIgnoreCase("back")) return;
            try {
                int age = Integer.parseInt(ageInput);
                if (age <= 0) {
                    System.out.println("We apologize, but the age must be a positive number. Please try again, or enter 0, 'back', or 'cancel'.");
                    continue;
                }
                String customerId = "C" + String.format("%03d", customerIdCounter++);
                Customer newCustomer = new Customer(customerId, name, mobile, email, city, age);
                customers.add(newCustomer);
                oldestBookings.add(newCustomer);
                System.out.println("Customer " + customerId + " successfully registered. Thank you for registering!");
                saveCustomersToFile();
                return;
            } catch (NumberFormatException e) {
                System.out.println("We apologize, but the age format is invalid. Please try again, or enter 0, 'back', or 'cancel'.");
            } catch (IOException e) {
                System.out.println("Error saving customer data: " + e.getMessage());
                return;
            }
        }
    }

    private static void registerBus() {
        System.out.println("\n---- Registering Bus (Enter 0, 'back', or 'cancel' to return to the main menu) ----");
        while (true) {
            System.out.print("Please enter Bus ID (e.g., B001): ");
            String busId = sc.nextLine().trim();
            if (busId.equalsIgnoreCase("0") || busId.equalsIgnoreCase("cancel") || busId.equalsIgnoreCase("back")) return;
            if (busId.isEmpty()) {
                System.out.println("We apologize, but the Bus ID cannot be empty. Please try again, or enter 0, 'back', or 'cancel'.");
                continue;
            }
            if (findBus(busId) != null) {
                System.out.println("We apologize, but the Bus ID already exists. Please try again, or enter 0, 'back', or 'cancel'.");
                continue;
            }

            System.out.print("Please enter Total Seats (e.g., 40): ");
            String seatsInput = sc.nextLine().trim();
            if (seatsInput.equalsIgnoreCase("0") || seatsInput.equalsIgnoreCase("cancel") || seatsInput.equalsIgnoreCase("back")) return;
            int seats;
            try {
                seats = Integer.parseInt(seatsInput);
                if (seats <= 0) {
                    System.out.println("We apologize, but the total seats must be positive. Please try again, or enter 0, 'back', or 'cancel'.");
                    continue;
                }
            } catch (NumberFormatException e) {
                System.out.println("We apologize, but the seat number format is invalid. Please try again, or enter 0, 'back', or 'cancel'.");
                continue;
            }

            System.out.print("Please enter Starting Point (e.g., Colombo): ");
            String start = sc.nextLine().trim();
            if (start.equalsIgnoreCase("0") || start.equalsIgnoreCase("cancel") || start.equalsIgnoreCase("back")) return;
            if (start.isEmpty()) {
                System.out.println("We apologize, but the starting point cannot be empty. Please try again, or enter 0, 'back', or 'cancel'.");
                continue;
            }

            System.out.print("Please enter Ending Point (e.g., Kandy): ");
            String end = sc.nextLine().trim();
            if (end.equalsIgnoreCase("0") || end.equalsIgnoreCase("cancel") || end.equalsIgnoreCase("back")) return;
            if (end.isEmpty()) {
                System.out.println("We apologize, but the ending point cannot be empty. Please try again, or enter 0, 'back', or 'cancel'.");
                continue;
            }

            System.out.print("Please enter Starting Time (e.g., 7, 7.00, or 7:30): ");
            String timeInput = sc.nextLine().trim();
            if (timeInput.equalsIgnoreCase("0") || timeInput.equalsIgnoreCase("cancel") || timeInput.equalsIgnoreCase("back")) return;
            String formattedTime;
            if (timeInput.matches("^(\\d{1,2})(\\.|\\:)?(\\d{0,2})$")) {
                String[] parts = timeInput.split("[\\.:]");
                int hour = Integer.parseInt(parts[0]);
                String minutes = parts.length > 1 && !parts[1].isEmpty() ? parts[1] : "00";
                if (minutes.length() == 1) minutes = minutes + "0";
                try {
                    int min = Integer.parseInt(minutes);
                    if (hour < 1 || hour > 12 || min > 59) {
                        System.out.println("We apologize, but the time is invalid (hours 1-12, minutes 00-59). Please try again, or enter 0, 'back', or 'cancel'.");
                        continue;
                    }
                    formattedTime = String.format("%02d:%02d", hour, min);
                } catch (NumberFormatException e) {
                    System.out.println("We apologize, but the minute format is invalid. Please try again, or enter 0, 'back', or 'cancel'.");
                    continue;
                }
            } else {
                System.out.println("We apologize, but the time format is invalid. Please use HH, HH:MM, or HH.MM (e.g., 7, 7:30, 7.3). Try again, or enter 0, 'back', or 'cancel'.");
                continue;
            }

            System.out.print("Please enter AM/PM (e.g., AM or PM): ");
            String amPm = sc.nextLine().trim();
            if (amPm.equalsIgnoreCase("0") || amPm.equalsIgnoreCase("cancel") || amPm.equalsIgnoreCase("back")) return;
            if (!amPm.matches("(?i)^(AM|PM|am|pm|Am|Pm|aM|pM)$")) {
                System.out.println("We apologize, but AM/PM is invalid. Please enter AM or PM (case insensitive). Try again, or enter 0, 'back', or 'cancel'.");
                continue;
            }

            String time = formattedTime + " " + amPm.toUpperCase();
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.US);
                LocalTime parsedTime = LocalTime.parse(time, formatter);
                time = parsedTime.format(formatter);
            } catch (DateTimeParseException e) {
                System.out.println("We apologize, but the time is invalid. Please try again, or enter 0, 'back', or 'cancel'.");
                continue;
            }

            System.out.print("Is the bus AC? (yes/no): ");
            String acInput = sc.nextLine().trim().toLowerCase();
            if (acInput.equalsIgnoreCase("0") || acInput.equalsIgnoreCase("cancel") || acInput.equalsIgnoreCase("back")) return;
            boolean isAC;
            switch (acInput) {
                case "yes" -> isAC = true;
                case "no" -> isAC = false;
                default -> {
                    System.out.println("We apologize, but you must enter 'yes' or 'no'. Please try again, or enter 0, 'back', or 'cancel'.");
                    continue;
                }
            }

            System.out.print("Please enter Ticket Price per Person (e.g., 1500.00): ");
            String priceInput = sc.nextLine().trim();
            if (priceInput.equalsIgnoreCase("0") || priceInput.equalsIgnoreCase("cancel") || priceInput.equalsIgnoreCase("back")) return;
            double ticketPrice;
            try {
                ticketPrice = Double.parseDouble(priceInput);
                if (ticketPrice <= 0) {
                    System.out.println("We apologize, but the ticket price must be positive. Please try again, or enter 0, 'back', or 'cancel'.");
                    continue;
                }
            } catch (NumberFormatException e) {
                System.out.println("We apologize, but the price format is invalid. Please try again, or enter 0, 'back', or 'cancel'.");
                continue;
            }

            try {
                buses.add(new Bus(busId, seats, start, end, time, isAC, ticketPrice));
                System.out.println("Bus " + busId + " successfully registered. Thank you for adding a new bus to our service!");
                saveBusesToFile();
                return;
            } catch (IllegalArgumentException e) {
                System.out.println("We apologize, but an error occurred: " + e.getMessage() + " Please try again, or enter 0, 'back', or 'cancel'.");
            } catch (IOException e) {
                System.out.println("Error saving bus data: " + e.getMessage());
                return;
            }
        }
    }

    private static Bus findBus(String busId) {
        for (Bus b : buses) {
            if (b.getBusId().equalsIgnoreCase(busId)) return b;
        }
        return null;
    }

    private static Customer findCustomerByName(String name) {
        for (Customer c : customers) {
            if (c.getName().equalsIgnoreCase(name)) return c;
        }
        return null;
    }

    private static Customer findCustomerById(String customerId) {
        for (Customer c : customers) {
            if (c.getCustomerId().equalsIgnoreCase(customerId)) return c;
        }
        return null;
    }

    private static void searchBus() {
        System.out.println("\n---- Search Buses (Enter 0, 'back', or 'cancel' to return to the main menu) ----");
        System.out.print("Please enter your location (e.g., Colombo): ");
        String userLocation = sc.nextLine().trim();
        if (userLocation.equalsIgnoreCase("0") || userLocation.equalsIgnoreCase("back") || userLocation.equalsIgnoreCase("cancel")) return;
        if (userLocation.isEmpty()) {
            System.out.println("We apologize, but the location cannot be empty. Please try again, or enter 0, 'back', or 'cancel'.");
            return;
        }

        System.out.println("Please select search option: 1. Bus ID  2. Destination");
        try {
            String input = sc.nextLine().trim();
            if (input.equalsIgnoreCase("0") || input.equalsIgnoreCase("back") || input.equalsIgnoreCase("cancel")) return;
            int searchChoice = Integer.parseInt(input);
            switch (searchChoice) {
                case 1:
                    System.out.print("Please enter Bus ID (e.g., B001): ");
                    String busId = sc.nextLine().trim();
                    if (busId.equalsIgnoreCase("0") || busId.equalsIgnoreCase("back") || busId.equalsIgnoreCase("cancel")) return;
                    Bus bus = findBus(busId);
                    if (bus != null && bus.getStartPoint().equalsIgnoreCase(userLocation)) {
                        System.out.println("Route: " + bus.getStartPoint() + " to " + bus.getEndPoint());
                        bus.showBusDetails();
                    } else {
                        System.out.println("We apologize, but the bus was not found or does not start from " + userLocation + ".");
                    }
                    break;
                case 2:
                    System.out.print("Please enter Destination City (e.g., Galle): ");
                    String city = sc.nextLine().trim();
                    if (city.equalsIgnoreCase("0") || city.equalsIgnoreCase("back") || city.equalsIgnoreCase("cancel")) return;
                    boolean found = false;
                    for (Bus b : buses) {
                        if (b.getStartPoint().equalsIgnoreCase(userLocation) && b.getEndPoint().equalsIgnoreCase(city)) {
                            System.out.println("Route: " + b.getStartPoint() + " to " + b.getEndPoint());
                            b.showBusDetails();
                            found = true;
                        }
                    }
                    if (!found) System.out.println("We apologize, but no buses were found from " + userLocation + " to " + city + ".");
                    break;
                default:
                    System.out.println("We apologize, but the search option is invalid. Please try again, or enter 0, 'back', or 'cancel'.");
                    break;
            }
        } catch (NumberFormatException e) {
            System.out.println("We apologize, but the input is invalid. Please enter a valid number, or enter 0, 'back', or 'cancel'.");
        }
    }

    private static void bookSeat() throws IOException {
        System.out.println("\n---- Book Seat (Enter 0, 'back', or 'cancel' to return to the main menu) ----");
        System.out.println("Please select: 1. Registered Customer  2. New Customer");
        try {
            String input = sc.nextLine().trim();
            if (input.equalsIgnoreCase("0") || input.equalsIgnoreCase("back") || input.equalsIgnoreCase("cancel")) return;
            int bookChoice = Integer.parseInt(input);
            Customer customer;
            switch (bookChoice) {
                case 1:
                    System.out.print("Please enter Customer Name (e.g., Thanuja Perera): ");
                    String cname = sc.nextLine().trim();
                    if (cname.equalsIgnoreCase("0") || cname.equalsIgnoreCase("back") || cname.equalsIgnoreCase("cancel")) return;
                    customer = findCustomerByName(cname);
                    if (customer == null) {
                        System.out.println("We apologize, but the customer is not registered. Please register first or choose option 2 to register a new customer.");
                        return;
                    }
                    break;
                case 2:
                    registerCustomer();
                    if (customers.isEmpty() || customers.getLast() == null) return;
                    customer = customers.getLast();
                    break;
                default:
                    System.out.println("We apologize, but the option is invalid. Please try again, or enter 0, 'back', or 'cancel'.");
                    return;
            }

            System.out.print("Please enter Starting Point (e.g., Colombo): ");
            String startPoint = sc.nextLine().trim();
            if (startPoint.equalsIgnoreCase("0") || startPoint.equalsIgnoreCase("back") || startPoint.equalsIgnoreCase("cancel")) return;
            if (startPoint.isEmpty()) {
                System.out.println("We apologize, but the starting point cannot be empty. Please try again, or enter 0, 'back', or 'cancel'.");
                return;
            }

            System.out.print("Please enter Ending Point (e.g., Kandy): ");
            String endPoint = sc.nextLine().trim();
            if (endPoint.equalsIgnoreCase("0") || endPoint.equalsIgnoreCase("back") || endPoint.equalsIgnoreCase("cancel")) return;
            if (endPoint.isEmpty()) {
                System.out.println("We apologize, but the ending point cannot be empty. Please try again, or enter 0, 'back', or 'cancel'.");
                return;
            }

            LinkedList<Bus> matchingBuses = new LinkedList<>();
            for (Bus b : buses) {
                if (b.getStartPoint().equalsIgnoreCase(startPoint) && b.getEndPoint().equalsIgnoreCase(endPoint)) {
                    matchingBuses.add(b);
                }
            }

            if (matchingBuses.isEmpty()) {
                System.out.println("We apologize, but no buses were found for the route from " + startPoint + " to " + endPoint + ".");
                return;
            }

            System.out.println("\nAvailable Route: " + startPoint + " to " + endPoint);
            System.out.println("Available buses for this route:");
            int index = 1;
            for (Bus b : matchingBuses) {
                System.out.print(index++ + ". ");
                b.showBusDetails();
            }

            System.out.print("Please enter the bus number to book (1-" + matchingBuses.size() + "), or 0, 'back', 'cancel': ");
            String busChoice = sc.nextLine().trim();
            if (busChoice.equalsIgnoreCase("0") || busChoice.equalsIgnoreCase("back") || busChoice.equalsIgnoreCase("cancel")) return;
            int busIndex;
            try {
                busIndex = Integer.parseInt(busChoice) - 1;
                if (busIndex < 0 || busIndex >= matchingBuses.size()) {
                    System.out.println("We apologize, but the bus selection is invalid. Please try again, or enter 0, 'back', or 'cancel'.");
                    return;
                }
            } catch (NumberFormatException e) {
                System.out.println("We apologize, but the input is invalid. Please enter a valid number, or enter 0, 'back', or 'cancel'.");
                return;
            }

            Bus selectedBus = matchingBuses.get(busIndex);
            System.out.println("Ticket Price for this bus: LKR " + selectedBus.getTicketPrice());
            selectedBus.showSeatStatus();
            System.out.print("Please enter Seat Number (1-" + selectedBus.getTotalSeats() + "): ");
            String seatInput = sc.nextLine().trim();
            if (seatInput.equalsIgnoreCase("0") || seatInput.equalsIgnoreCase("back") || seatInput.equalsIgnoreCase("cancel")) return;
            int seatNumber;
            try {
                seatNumber = Integer.parseInt(seatInput);
                selectedBus.bookSeat(customer, seatNumber);
                oldestBookings.add(customer);
                System.out.println("Seat " + seatNumber + " successfully booked for " + customer.getName() + " at LKR " + selectedBus.getTicketPrice() + ". Thank you for choosing our service!");
                saveReservationsToFile();
            } catch (NumberFormatException e) {
                System.out.println("We apologize, but the seat number format is invalid. Please try again, or enter 0, 'back', or 'cancel'.");
            } catch (IllegalStateException e) {
                System.out.println(e.getMessage());
                System.out.print("Would you like to add " + customer.getName() + " to the waiting list for bus " + selectedBus.getBusId() + "? (yes/no): ");
                String waitChoice = sc.nextLine().trim().toLowerCase();
                if (waitChoice.equalsIgnoreCase("0") || waitChoice.equalsIgnoreCase("back") || waitChoice.equalsIgnoreCase("cancel")) return;
                if (waitChoice.equals("yes")) {
                    selectedBus.enqueue(customer);
                    System.out.println(customer.getName() + " has been added to the waiting list for bus " + selectedBus.getBusId() + ". Thank you for your patience!");
                    saveWaitingListToFile();
                }
            } catch (IOException e) {
                System.out.println("Error saving reservation data: " + e.getMessage());
            }
        } catch (NumberFormatException e) {
            System.out.println("We apologize, but the input is invalid. Please enter a valid number, or enter 0, 'back', or 'cancel'.");
        }
    }

    private static void cancelBooking() throws IOException {
        System.out.println("\n---- Cancel Booking (Enter 0, 'back', or 'cancel' to return to the main menu) ----");
        System.out.print("Please enter Customer Name (e.g., Thanuja Silva): ");
        String cname = sc.nextLine().trim();
        if (cname.equalsIgnoreCase("0") || cname.equalsIgnoreCase("back") || cname.equalsIgnoreCase("cancel")) return;
        Customer customer = findCustomerByName(cname);
        if (customer == null) {
            System.out.println("We apologize, but the customer was not found.");
            return;
        }

        LinkedList<Bus> bookedBuses = new LinkedList<>();
        LinkedList<Reservation> customerBookings = new LinkedList<>();
        for (Bus b : buses) {
            for (Reservation r : b.getBookedSeats()) {
                if (r.getCustomer().getCustomerId().equals(customer.getCustomerId())) {
                    bookedBuses.add(b);
                    customerBookings.add(r);
                }
            }
        }

        if (bookedBuses.isEmpty()) {
            System.out.println("We apologize, but no bookings were found for " + customer.getName() + ".");
            return;
        }

        System.out.println("\nBookings for " + customer.getName() + ":");
        for (Bus b : bookedBuses) {
            for (Reservation r : b.getBookedSeats()) {
                if (r.getCustomer().getCustomerId().equals(customer.getCustomerId())) {
                    System.out.println("Bus ID: " + b.getBusId() + ", Seat: " + r.getSeatNumber() + ", Route: " + b.getStartPoint() + " to " + b.getEndPoint() + ", Price: LKR " + b.getTicketPrice());
                }
            }
        }

        System.out.print("\nPlease enter Bus ID to cancel booking (e.g., B001): ");
        String busId = sc.nextLine().trim();
        if (busId.equalsIgnoreCase("0") || busId.equalsIgnoreCase("back") || busId.equalsIgnoreCase("cancel")) return;
        Bus bookedBus = findBus(busId);
        if (bookedBus == null || !bookedBuses.contains(bookedBus)) {
            System.out.println("We apologize, but no booking was found for this bus ID or the bus was not found.");
            return;
        }

        System.out.print("Please enter Seat Number to cancel: ");
        String seatInput = sc.nextLine().trim();
        if (seatInput.equalsIgnoreCase("0") || seatInput.equalsIgnoreCase("back") || seatInput.equalsIgnoreCase("cancel")) return;
        try {
            int seatNumber = Integer.parseInt(seatInput);
            bookedBus.cancelSeat(seatNumber, customer);
            System.out.println("Reservation successfully cancelled for " + customer.getName() + ". Thank you!");
            notifications.add(new Notification(customer.getCustomerId(), bookedBus.getBusId(), seatNumber,
                    "We apologize, but your booking for seat " + seatNumber + " on bus " + bookedBus.getBusId() + " was canceled. Thank you for your understanding!"));
            if (!bookedBus.isEmpty()) {
                Customer next = bookedBus.dequeue();
                bookedBus.bookSeat(next, seatNumber);
                oldestBookings.add(next);
                System.out.println("Seat " + seatNumber + " successfully assigned to " + next.getName() + " from the waiting list at LKR " + bookedBus.getTicketPrice() + ". Thank you for your patience!");
                saveReservationsToFile();
                saveWaitingListToFile();
            }
            saveReservationsToFile();
            saveNotificationsToFile();
        } catch (NumberFormatException e) {
            System.out.println("We apologize, but the seat number format is invalid. Please try again, or enter 0, 'back', or 'cancel'.");
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        } catch (IOException e) {
            System.out.println("Error saving data after cancellation: " + e.getMessage());
        }
    }

    private static void requestNewSeat() throws IOException {
        System.out.println("\n---- Request New Seat (Enter 0, 'back', or 'cancel' to return to the main menu) ----");
        System.out.print("Please enter Customer ID (e.g., C001): ");
        String customerId = sc.nextLine().trim();
        if (customerId.equalsIgnoreCase("0") || customerId.equalsIgnoreCase("back") || customerId.equalsIgnoreCase("cancel")) return;

        Customer customer = findCustomerById(customerId);
        if (customer == null) {
            System.out.println("We apologize, but the customer is not registered. Please register first using option 1 (Register Customer).");
            return;
        }

        LinkedList<Bus> bookedBuses = new LinkedList<>();
        for (Bus b : buses) {
            if (b.hasCustomerBooking(customer)) {
                bookedBuses.add(b);
            }
        }

        if (bookedBuses.isEmpty()) {
            System.out.println("We apologize, but you have no bookings. Please book a seat first using option 4 (Book Seat).");
            return;
        }

        System.out.println("\nYour bookings:");
        int index = 1;
        for (Bus b : bookedBuses) {
            System.out.println(index++ + ". Bus ID: " + b.getBusId() + ", Route: " + b.getStartPoint() + " to " + b.getEndPoint() + ", Time: " + b.getStartTime() + ", Type: " + (b.isAC() ? "AC" : "Non-AC") + ", Price: LKR " + b.getTicketPrice());
        }

        System.out.print("Please select a bus number (1-" + bookedBuses.size() + ") to request an additional seat, or 0, 'back', 'cancel': ");
        String busChoice = sc.nextLine().trim();
        if (busChoice.equalsIgnoreCase("0") || busChoice.equalsIgnoreCase("back") || busChoice.equalsIgnoreCase("cancel")) return;

        int busIndex;
        try {
            busIndex = Integer.parseInt(busChoice) - 1;
            if (busIndex < 0 || busIndex >= bookedBuses.size()) {
                System.out.println("We apologize, but the bus selection is invalid. Please try again, or enter 0, 'back', or 'cancel'.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("We apologize, but the input is invalid. Please enter a valid number, or enter 0, 'back', or 'cancel'.");
            return;
        }

        Bus selectedBus = bookedBuses.get(busIndex);
        System.out.println("\nSelected Bus: " + selectedBus.getBusId() + ", Route: " + selectedBus.getStartPoint() + " to " + selectedBus.getEndPoint());
        selectedBus.enqueue(customer);
        System.out.println(customer.getName() + " has been added to the waiting list for bus " + selectedBus.getBusId() + " for an additional seat. Thank you for your patience!");
        saveWaitingListToFile();
    }

    private static void viewAllBookings() {
        System.out.println("\n---- View All Bookings (Enter 0, 'back', or 'cancel' to return to the main menu) ----");
        boolean hasBookings = false;
        for (Bus b : buses) {
            if (!b.getBookedSeats().isEmpty()) {
                System.out.println("\nBus: " + b.getBusId());
                for (Reservation r : b.getBookedSeats()) {
                    System.out.println(r + " at LKR " + b.getTicketPrice());
                }
                hasBookings = true;
            }
        }
        if (!hasBookings) {
            System.out.println("We apologize, but there are no reservations across all buses.");
        }

        System.out.println("\nView Booking History:");
        System.out.println("1. Oldest Bookings (Queue)");
        System.out.println("2. Newest Bookings (Stack)");
        System.out.println("0. Back to Main Menu");
        System.out.print("Please choose an option: ");

        try {
            String input = sc.nextLine().trim();
            if (input.equalsIgnoreCase("0") || input.equalsIgnoreCase("back") || input.equalsIgnoreCase("cancel")) return;
            int choice = Integer.parseInt(input);

            switch (choice) {
                case 1:
                    System.out.println("\nOldest Bookings (Queue):");
                    if (oldestBookings.isEmpty()) {
                        System.out.println("No bookings found.");
                    } else {
                        int index = 1;
                        for (Customer c : oldestBookings) {
                            System.out.println(index++ + ". " + c.getName() + " (ID: " + c.getCustomerId() + ")");
                        }
                    }
                    break;
                case 2:
                    System.out.println("\nNewest Bookings (Stack):");
                    if (Bus.getNewestBookings().isEmpty()) {
                        System.out.println("No recent bookings found.");
                    } else {
                        int index = 1;
                        for (Customer c : Bus.getNewestBookings()) {
                            System.out.println(index++ + ". " + c.getName() + " (ID: " + c.getCustomerId() + ")");
                        }
                    }
                    break;
                case 0:
                    System.out.println("Returning to main menu.");
                    break;
                default:
                    System.out.println("We apologize, but the option is invalid. Returning to main menu.");
                    break;
            }
        } catch (NumberFormatException e) {
            System.out.println("We apologize, but the input is invalid. Please enter a valid number (0-2), 'back', or 'cancel'.");
        }
    }

    private static void viewAllCustomers() {
        System.out.println("\n---- View Registered Customers (Enter 0, 'back', or 'cancel' to return to the main menu) ----");
        if (customers.isEmpty()) {
            System.out.println("We apologize, but no customers are registered yet.");
            return;
        }

        while (true) {
            System.out.println("\nCustomer Options:");
            System.out.println("1. View All Customers");
            System.out.println("2. View All Customers (Newest to Oldest)");
            System.out.println("0. Back to Main Menu");
            System.out.print("Please choose an option: ");

            try {
                String subInput = sc.nextLine().trim();
                if (subInput.equalsIgnoreCase("0") || subInput.equalsIgnoreCase("back") || subInput.equalsIgnoreCase("cancel")) return;
                int choice = Integer.parseInt(subInput);

                switch (choice) {
                    case 1 -> {
                        System.out.println("\nAll Registered Customers:");
                        System.out.println("------------------------------------------------");
                        for (Customer c : customers) {
                            System.out.println("Customer ID: " + c.getCustomerId());
                            System.out.println("Name: " + c.getName());
                            System.out.println("Mobile: " + c.getMobile());
                            System.out.println("Email: " + c.getEmail());
                            System.out.println("City: " + c.getCity());
                            System.out.println("Age: " + c.getAge());
                            System.out.println("------------------------------------------------");
                        }
                    }
                    case 2 -> {
                        System.out.println("\nAll Customers (Newest to Oldest):");
                        System.out.println("------------------------------------------------");
                        Stack<Customer> tempStack = new Stack<>();
                        while (!Bus.getNewestBookings().isEmpty()) {
                            Customer c = Bus.getNewestBookings().pop();
                            System.out.println("Customer ID: " + c.getCustomerId());
                            System.out.println("Name: " + c.getName());
                            System.out.println("Mobile: " + c.getMobile());
                            System.out.println("Email: " + c.getEmail());
                            System.out.println("City: " + c.getCity());
                            System.out.println("Age: " + c.getAge());
                            System.out.println("------------------------------------------------");
                            tempStack.push(c);
                        }
                        while (!tempStack.isEmpty()) {
                            Bus.getNewestBookings().push(tempStack.pop());
                        }
                    }
                    case 0 -> {
                        System.out.println("Returning to main menu.");
                        return;
                    }
                    default -> System.out.println("We apologize, but the option is invalid. Please try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("We apologize, but the input is invalid. Please enter a valid number (0-2), 'back', or 'cancel'.");
            }
        }
    }

    private static void viewAllBuses() {
        System.out.println("\n---- View Registered Buses (Enter 0, 'back', or 'cancel' to return to the main menu) ----");
        if (buses.isEmpty()) {
            System.out.println("We apologize, but no buses are registered yet.");
            return;
        }
        for (Bus b : buses) {
            b.showBusDetails();
            System.out.println("Waiting Queue Length: " + b.currentSize);
            System.out.println("----------------------");
        }
    }

    private static void viewBusSchedule() {
        System.out.println("\n---- Bus Schedule for Today (July 10, 2025) (Enter 0, 'back', or 'cancel' to return to the main menu) ----");
        if (buses.isEmpty()) {
            System.out.println("We apologize, but no buses are scheduled for today.");
            return;
        }

        LinkedList<Bus> sortedBuses = new LinkedList<>(buses);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.US);
        sortedBuses.sort((b1, b2) -> {
            try {
                LocalTime t1 = LocalTime.parse(b1.getStartTime(), formatter);
                LocalTime t2 = LocalTime.parse(b2.getStartTime(), formatter);
                return t2.compareTo(t1);
            } catch (DateTimeParseException e) {
                return 0;
            }
        });

        System.out.println("Bus ID | Route | Start Time | Type | Ticket Price");
        System.out.println("------------------------------------------------");
        boolean hasBuses = false;
        for (Bus b : sortedBuses) {
            System.out.printf("%-6s | %s to %s | %s | %-6s | LKR %.2f%n",
                    b.getBusId(), b.getStartPoint(), b.getEndPoint(), b.getStartTime(),
                    b.isAC() ? "AC" : "Non-AC", b.getTicketPrice());
            hasBuses = true;
        }
        if (!hasBuses) {
            System.out.println("We apologize, but no buses are scheduled for today.");
        }
        System.out.println("------------------------------------------------");

        System.out.print("Please enter 0, 'back', or 'cancel' to return to the main menu: ");
        String input = sc.nextLine().trim();
        if (!input.equalsIgnoreCase("0") && !input.equalsIgnoreCase("back") && !input.equalsIgnoreCase("cancel")) {
            System.out.println("We apologize, but the input is invalid. Returning to main menu.");
        }
    }

    private static void viewWaitingList() {
        System.out.println("\n---- View Waiting List (Enter 0, 'back', or 'cancel' to return to the main menu) ----");
        boolean hasWaitingCustomers = false;
        for (Bus b : buses) {
            if (!b.isEmpty()) {
                hasWaitingCustomers = true;
                System.out.println("\nWaiting List for Bus " + b.getBusId() + " (" + b.getStartPoint() + " to " + b.getEndPoint() + "):");
                int index = 0;
                int current = b.front;
                while (index < b.currentSize) {
                    System.out.println((index + 1) + ". " + b.waitingQueue[current].getName() + " (ID: " + b.waitingQueue[current].getCustomerId() + ")");
                    current = (current + 1) % b.maxSize;
                    index++;
                }
            }
        }
        if (!hasWaitingCustomers) {
            System.out.println("We apologize, but there are no customers in the waiting list for any bus.");
        }
    }

    private static void customerCheck() {
        System.out.println("\n---- Customer Check (Enter 0, 'back', or 'cancel' to return to the main menu) ----");
        System.out.print("Please enter Customer ID or Name (e.g., C001 or Thanuja Perera): ");
        String input = sc.nextLine().trim();
        if (input.equalsIgnoreCase("0") || input.equalsIgnoreCase("back") || input.equalsIgnoreCase("cancel")) return;
        Customer customer = findCustomerById(input);
        if (customer == null) {
            customer = findCustomerByName(input);
        }
        if (customer == null) {
            System.out.println("We apologize, but the customer was not found.");
            return;
        }

        System.out.println("\nCustomer Details:");
        System.out.println("Customer ID: " + customer.getCustomerId());
        System.out.println("Name: " + customer.getName());
        System.out.println("Mobile: " + customer.getMobile());
        System.out.println("Email: " + customer.getEmail());
        System.out.println("City: " + customer.getCity());
        System.out.println("Age: " + customer.getAge());

        System.out.println("\nBookings by " + customer.getName() + ":");
        boolean hasBookings = false;
        for (Bus b : buses) {
            for (Reservation r : b.getBookedSeats()) {
                if (r.getCustomer().getCustomerId().equals(customer.getCustomerId())) {
                    System.out.println("Bus ID: " + b.getBusId() + ", Seat: " + r.getSeatNumber() + ", Price: LKR " + b.getTicketPrice());
                    hasBookings = true;
                }
            }
        }
        if (!hasBookings) {
            System.out.println("No bookings found.");
        }

        System.out.println("\nNotifications (Adjacent Seat Bookings and Cancellations):");
        boolean hasNotifications = false;
        for (Bus b : buses) {
            for (Reservation r : b.getBookedSeats()) {
                if (r.getCustomer().getCustomerId().equals(customer.getCustomerId())) {
                    int seat = r.getSeatNumber();
                    if (seat > 1) {
                        Reservation prev = b.findReservationBySeat(seat - 1);
                        if (prev != null) {
                            System.out.println("Bus " + b.getBusId() + ": Seat " + (seat - 1) + " (before your seat " + seat + ") booked by " + prev.getCustomer().getName());
                            hasNotifications = true;
                        }
                    }
                    if (seat < b.getTotalSeats()) {
                        Reservation next = b.findReservationBySeat(seat + 1);
                        if (next != null) {
                            System.out.println("Bus " + b.getBusId() + ": Seat " + (seat + 1) + " (after your seat " + seat + ") booked by " + next.getCustomer().getName());
                            hasNotifications = true;
                        }
                    }
                }
            }
        }
        for (Notification n : notifications) {
            if (n.getCustomerId().equals(customer.getCustomerId())) {
                System.out.println(n.getMessage());
                hasNotifications = true;
            }
        }
        if (!hasNotifications) {
            System.out.println("No notifications found.");
        }
    }

    private static void saveCustomersToFile() throws IOException {
        File file = new File("customers.txt");
        try (PrintWriter pw = new PrintWriter(new FileWriter(file, false))) {
            for (Customer c : customers) {
                pw.println(c);
            }
            System.out.println("Customers successfully saved to " + file.getAbsolutePath());
        } catch (IOException e) {
            System.err.println("Failed to save customers to " + file.getAbsolutePath() + ": " + e.getMessage());
            throw e;
        }
    }

    private static void loadCustomersFromFile() throws IOException {
        File file = new File("customers.txt");
        if (!file.exists()) {
            System.out.println("No customer file found at " + file.getAbsolutePath());
            return;
        }
        try (Scanner fs = new Scanner(file)) {
            while (fs.hasNextLine()) {
                String line = fs.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] d = line.split(",");
                if (d.length == 6) {
                    try {
                        Customer customer = new Customer(d[0], d[1], d[2], d[3], d[4], Integer.parseInt(d[5]));
                        customers.add(customer);
                        oldestBookings.add(customer);
                        Bus.getNewestBookings().push(customer);
                        int idNum = Integer.parseInt(d[0].substring(1));
                        if (idNum >= customerIdCounter) customerIdCounter = idNum + 1;
                    } catch (NumberFormatException e) {
                        System.err.println("Invalid data format in customers.txt for line: " + line);
                    }
                } else {
                    System.err.println("Invalid data format in customers.txt for line: " + line);
                }
            }
            System.out.println("Successfully loaded " + customers.size() + " customers from " + file.getAbsolutePath());
        }
    }

    private static void saveBusesToFile() throws IOException {
        File file = new File("buses.txt");
        try (PrintWriter pw = new PrintWriter(new FileWriter(file, false))) {
            for (Bus b : buses) {
                pw.println(b.toFileString());
            }
            System.out.println("Buses successfully saved to " + file.getAbsolutePath());
        } catch (IOException e) {
            System.err.println("Failed to save buses to " + file.getAbsolutePath() + ": " + e.getMessage());
            throw e;
        }
    }

    private static void loadBusesFromFile() throws IOException {
        File file = new File("buses.txt");
        if (!file.exists()) {
            System.out.println("No bus file found at " + file.getAbsolutePath());
            return;
        }
        try (Scanner fs = new Scanner(file)) {
            while (fs.hasNextLine()) {
                String line = fs.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] d = line.split(",");
                if (d.length == 7) {
                    try {
                        buses.add(new Bus(d[0], Integer.parseInt(d[1]), d[2], d[3], d[4], Boolean.parseBoolean(d[5]), Double.parseDouble(d[6])));
                    } catch (NumberFormatException e) {
                        System.err.println("Invalid data format in buses.txt for line: " + line);
                    }
                } else {
                    System.err.println("Invalid data format in buses.txt for line: " + line);
                }
            }
            System.out.println("Successfully loaded " + buses.size() + " buses from " + file.getAbsolutePath());
        }
    }

    private static void saveReservationsToFile() throws IOException {
        File file = new File("reservations.txt");
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            for (Bus b : buses) {
                for (Reservation r : b.getBookedSeats()) {
                    pw.println(b.getBusId() + "," + r.getCustomer().getCustomerId() + "," + r.getSeatNumber());
                }
            }
            System.out.println("Reservations successfully saved to " + file.getAbsolutePath());
        } catch (IOException e) {
            System.err.println("Failed to save reservations to " + file.getAbsolutePath() + ": " + e.getMessage());
            throw e;
        }
    }

    private static void loadReservationsFromFile() throws IOException {
        File file = new File("reservations.txt");
        if (!file.exists()) {
            System.out.println("No reservations file found at " + file.getAbsolutePath());
            return;
        }
        try (Scanner fs = new Scanner(file)) {
            while (fs.hasNextLine()) {
                String line = fs.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] d = line.split(",");
                if (d.length == 3) {
                    Bus bus = findBus(d[0]);
                    Customer cust = findCustomerById(d[1]);
                    if (bus != null && cust != null) {
                        try {
                            int seat = Integer.parseInt(d[2]);
                            bus.bookSeat(cust, seat);
                            oldestBookings.add(cust);
                        } catch (NumberFormatException e) {
                            System.err.println("Invalid seat number in reservations.txt for line: " + line);
                        }
                    } else {
                        System.err.println("Invalid bus or customer in reservations.txt for line: " + line);
                    }
                } else {
                    System.err.println("Invalid data format in reservations.txt for line: " + line);
                }
            }
            System.out.println("Reservations successfully loaded from " + file.getAbsolutePath());
        }
    }

    private static void saveWaitingListToFile() throws IOException {
        File file = new File("waitinglist.txt");
        try (PrintWriter pw = new PrintWriter(new FileWriter(file, false))) {
            for (Bus b : buses) {
                int index = 0;
                int current = b.front;
                while (index < b.currentSize) {
                    pw.println(b.getBusId() + "," + b.waitingQueue[current].getCustomerId());
                    current = (current + 1) % b.maxSize;
                    index++;
                }
            }
            System.out.println("Waiting list successfully saved to " + file.getAbsolutePath());
        } catch (IOException e) {
            System.err.println("Failed to save waiting list to " + file.getAbsolutePath() + ": " + e.getMessage());
            throw e;
        }
    }

    private static void loadWaitingListFromFile() throws IOException {
        File file = new File("waitinglist.txt");
        if (!file.exists()) {
            System.out.println("No waiting list file found at " + file.getAbsolutePath());
            return;
        }
        try (Scanner fs = new Scanner(file)) {
            while (fs.hasNextLine()) {
                String line = fs.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] d = line.split(",");
                if (d.length == 2) {
                    Bus bus = findBus(d[0]);
                    Customer cust = findCustomerById(d[1]);
                    if (bus != null && cust != null) {
                        bus.enqueue(cust);
                    } else {
                        System.err.println("Invalid bus or customer in waitinglist.txt for line: " + line);
                    }
                } else {
                    System.err.println("Invalid data format in waitinglist.txt for line: " + line);
                }
            }
            System.out.println("Waiting list successfully loaded from " + file.getAbsolutePath());
        }
    }

    private static void saveNotificationsToFile() throws IOException {
        File file = new File("notifications.txt");
        try (PrintWriter pw = new PrintWriter(new FileWriter(file, false))) {
            for (Notification n : notifications) {
                pw.println(n);
            }
            System.out.println("Notifications successfully saved to " + file.getAbsolutePath());
        } catch (IOException e) {
            System.err.println("Failed to save notifications to " + file.getAbsolutePath() + ": " + e.getMessage());
            throw e;
        }
    }

    private static void loadNotificationsFromFile() throws IOException {
        File file = new File("notifications.txt");
        if (!file.exists()) {
            System.out.println("No notifications file found at " + file.getAbsolutePath());
            return;
        }
        try (Scanner fs = new Scanner(file)) {
            while (fs.hasNextLine()) {
                String line = fs.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] d = line.split(",", 4);
                if (d.length == 4) {
                    try {
                        notifications.add(new Notification(d[0], d[1], Integer.parseInt(d[2]), d[3]));
                    } catch (NumberFormatException e) {
                        System.err.println("Invalid seat number in notifications.txt for line: " + line);
                    }
                } else {
                    System.err.println("Invalid data format in notifications.txt for line: " + line);
                }
            }
            System.out.println("Successfully loaded " + notifications.size() + " notifications from " + file.getAbsolutePath());
        }
    }
}