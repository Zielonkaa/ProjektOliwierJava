import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;


public class HeliosKaliszApp {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        Movie movie1 = new Movie("Gladiator II", 150, "Akcja/Dramat");
        Movie movie2 = new Movie("Listy do M. 6", 110, "Komedia Romantyczna");

        List<Screening> repertuar = new ArrayList<>();
        repertuar.add(new Screening(movie1, "17:30"));
        repertuar.add(new Screening(movie1, "20:45"));
        repertuar.add(new Screening(movie2, "16:00"));

        System.out.println("🎬 Witamy w systemie rezerwacji Kina Helios Kalisz! 🎬");

        while (true) {
            System.out.println("\nAktualny repertuar na dziś:");
            for (int i = 0; i < repertuar.size(); i++) {
                Screening s = repertuar.get(i);
                System.out.println((i + 1) + ". " + s.getMovie().getTitle() + " | Godzina: " + s.getTime());
            }
            System.out.println("0. Wyjście z programu");

            System.out.print("\nWybierz numer seansu (lub 0 żeby wyjść): ");
            int choice = scanner.nextInt();

            if (choice == 0) {
                System.out.println("Dziękujemy za skorzystanie z systemu Helios. Do zobaczenia w kinie!");
                break;
            }

            if (choice < 1 || choice > repertuar.size()) {
                System.out.println("❌ Niepoprawny wybór. Spróbuj ponownie.");
                continue;
            }

            Screening selectedScreening = repertuar.get(choice - 1);
            selectedScreening.displaySeatingChart();

            System.out.print("Wybierz rząd: ");
            int row = scanner.nextInt();
            System.out.print("Wybierz numer miejsca: ");
            int seatNum = scanner.nextInt();

            if (selectedScreening.bookSeat(row, seatNum)) {
                System.out.println("\nWybierz rodzaj biletu:");
                System.out.println("1. Normalny");
                System.out.println("2. Ulgowy (Szkolny/Studencki)");
                System.out.print("Twój wybór: ");
                int ticketChoice = scanner.nextInt();

                Ticket ticket;
                if (ticketChoice == 2) {
                    ticket = new DiscountedTicket();
                } else {
                    ticket = new RegularTicket();
                }

                Reservation reservation = new Reservation(selectedScreening, row, seatNum, ticket);
                reservation.printSummary();
            }
        }
        scanner.close();
    }
}


abstract class Ticket {
    protected double basePrice = 29.90;
    public abstract double getPrice();
    public abstract String getType();
}

class RegularTicket extends Ticket {
    @Override
    public double getPrice() { return basePrice; }
    @Override
    public String getType() { return "Normalny"; }
}

class DiscountedTicket extends Ticket {
    @Override
    public double getPrice() { return basePrice * 0.80; }
    @Override
    public String getType() { return "Ulgowy (Studencki/Szkolny)"; }
}

class Seat {
    private int row;
    private int number;
    private boolean isReserved;

    public Seat(int row, int number) {
        this.row = row;
        this.number = number;
        this.isReserved = false;
    }

    public int getRow() { return row; }
    public int getNumber() { return number; }
    public boolean isReserved() { return isReserved; }
    public void reserve() { this.isReserved = true; }
}

class Movie {
    private String title;
    private int durationMinutes;
    private String genre;

    public Movie(String title, int durationMinutes, String genre) {
        this.title = title;
        this.durationMinutes = durationMinutes;
        this.genre = genre;
    }

    public String getTitle() { return title; }
    public String getGenre() { return genre; }
    public int getDurationMinutes() { return durationMinutes; }
}

class Screening {
    private Movie movie;
    private String time;
    private Seat[][] seats;
    private int rows = 5;
    private int cols = 8;

    public Screening(Movie movie, String time) {
        this.movie = movie;
        this.time = time;
        this.seats = new Seat[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                seats[i][j] = new Seat(i + 1, j + 1);
            }
        }
    }

    public Movie getMovie() { return movie; }
    public String getTime() { return time; }

    public void displaySeatingChart() {
        System.out.println("\n====== EKRAN KINA HELIOS ======");
        for (int i = 0; i < rows; i++) {
            System.out.print("Rząd " + (i + 1) + " ->  ");
            for (int j = 0; j < cols; j++) {
                if (seats[i][j].isReserved()) {
                    System.out.print("[ X ] ");
                } else {
                    System.out.print("[" + (j + 1) + "] ");
                }
            }
            System.out.println();
        }
        System.out.println("===============================");
    }

    public boolean bookSeat(int row, int seatNumber) {
        if (row < 1 || row > rows || seatNumber < 1 || seatNumber > cols) {
            System.out.println("❌ Nieprawidłowy numer rzędu lub miejsca!");
            return false;
        }
        Seat selectedSeat = seats[row - 1][seatNumber - 1];
        if (selectedSeat.isReserved()) {
            System.out.println("❌ To miejsce jest już zajęte!");
            return false;
        }
        selectedSeat.reserve();
        return true;
    }
}

class Reservation {
    private static int idCounter = 1000;
    private int reservationId;
    private Screening screening;
    private int row;
    private int seatNumber;
    private Ticket ticket;

    public Reservation(Screening screening, int row, int seatNumber, Ticket ticket) {
        this.reservationId = idCounter++;
        this.screening = screening;
        this.row = row;
        this.seatNumber = seatNumber;
        this.ticket = ticket;
    }

    public void printSummary() {
        System.out.println("\n🎟️ --- POTWIERDZENIE REZERWACJI --- 🎟️");
        System.out.println("Numer rezerwacji: #" + reservationId);
        System.out.println("Kino: Helios Kalisz (Galeria Amber)");
        System.out.println("Film: " + screening.getMovie().getTitle() + " [" + screening.getMovie().getGenre() + "]");
        System.out.println("Godzina: " + screening.getTime());
        System.out.println("Miejsce: Rząd " + row + ", Miejsce " + seatNumber);
        System.out.println("Typ biletu: " + ticket.getType());
        System.out.printf("Do zapłaty: %.2f PLN\n", ticket.getPrice());
        System.out.println("----------------------------------------");
    }
}