package ticketbooking;

import java.sql.*;
import java.util.Scanner;

public class busticketbooking 
{

    static final String DB_URL = "jdbc:mysql://localhost:3306/bus_booking";
    static final String DB_USER = "root";
    static final String DB_PASS = "0419";

    static Scanner sc = new Scanner(System.in);

    static Connection getConnection() throws Exception 
    {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    static void saveBookingToDB(String name, String phone, String email, String gender,
                                int seatNumber, String busName, String from, String to) 
    {
        try (Connection con = getConnection()) 
        {
            String sql = "INSERT INTO bookings (passenger_name, phone_number, email, gender, seat_number, bus_name, from_route, to_route) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, phone);
            ps.setString(3, email);
            ps.setString(4, gender);
            ps.setInt(5, seatNumber);
            ps.setString(6, busName);
            ps.setString(7, from);
            ps.setString(8, to);
            ps.executeUpdate();
        } 
        catch (Exception e) 
        {
            System.out.println("DB Error: " + e.getMessage());
        }
    }

    static void viewBookings() 
    {
        try (Connection con = getConnection()) 
        {
            String sql = "SELECT * FROM bookings";
            ResultSet rs = con.createStatement().executeQuery(sql);
            System.out.println("\n--- ALL BOOKINGS ---");
            while (rs.next()) 
            {
                System.out.println("ID: " + rs.getInt("id") +
                        " | Name: " + rs.getString("passenger_name") +
                        " | Seat: " + rs.getInt("seat_number") +
                        " | Bus: " + rs.getString("bus_name") +
                        " | Route: " + rs.getString("from_route") + " -> " + rs.getString("to_route"));
            }
        } 
        catch (Exception e) 
        {
            System.out.println("DB Error: " + e.getMessage());
        }
    }

    static void cancelBooking() 
    {
        System.out.print("Enter booking ID to cancel: ");
        int id = readInt();
        try (Connection con = getConnection()) 
        {
            PreparedStatement ps = con.prepareStatement("DELETE FROM bookings WHERE id=?");
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows > 0) System.out.println("Booking cancelled successfully");
            else System.out.println("Booking ID not found");
        } 
        catch (Exception e) 
        {
            System.out.println("DB Error: " + e.getMessage());
        }
    }

    static class Seat 
    {
        String name, gender;
        boolean empty = true;

        void book(String n, String g) 
        {
            name = n;
            gender = g;
            empty = false;
        }

        public String toString() 
        {
            return empty ? "[Empty]" : "[" + name + ":" + gender + "]";
        }
    }

    static class Route 
    {
        String from, to, busName;
        Seat[] seats;
        int price;

        Route(String f, String t, int count, int p, String bus) 
        {
            from = f;
            to = t;
            price = p;
            busName = bus;
            seats = new Seat[count];
            for (int i = 0; i < count; i++) seats[i] = new Seat();
        }

        void showSeats() 
        {
            for (int i = 0; i < seats.length; i++) 
            {
                System.out.printf("%2d %s\t", i + 1, seats[i]);
                if ((i + 1) % 2 == 0) System.out.println();
            }
        }

        boolean canBook(int i, String g) 
        {
            int n = (i % 2 == 0) ? i + 1 : i - 1;
            return n < 0 || n >= seats.length || seats[n].empty || seats[n].gender.equalsIgnoreCase(g);
        }

        void bookSeat() 
        {
            showSeats();
            System.out.print("Seat number: ");
            int s = readInt() - 1;
            if (s < 0 || s >= seats.length || !seats[s].empty) return;

            System.out.print("Name: ");
            String name = sc.nextLine();
            System.out.print("Phone: ");
            String phone = sc.nextLine();
            System.out.print("Email: ");
            String email = sc.nextLine();
            System.out.print("Gender(M/F): ");
            String gender = sc.nextLine().toUpperCase();

            if (!canBook(s, gender)) 
            {
                System.out.println("Adjacent gender rule violated");
                return;
            }

            System.out.print("Type pay to confirm: ");
            if (sc.nextLine().equalsIgnoreCase("pay")) 
            {
                seats[s].book(name, gender);
                saveBookingToDB(name, phone, email, gender, s + 1, busName, from, to);
                System.out.println("Booked successfully");
            }
        }
    }

    static class Bus 
    {
        String name;
        Route[] routes;

        Bus(String n, int seats, int price) 
        {
            name = n;
            routes = new Route[]
            		{
                    new Route("Vijayawada", "Hyderabad", seats, price, n),
                    new Route("Vijayawada", "Bangalore", seats, price, n),
                    new Route("Hyderabad", "Chennai", seats, price, n),
                    new Route("Chennai", "Bangalore", seats, price, n)
            };
        }
    }

    public static void main(String[] args) 
    {
        Bus[] buses = { new Bus("Orange Travels", 20, 500), new Bus("InterCity", 20, 600) };

        while (true) 
        {
            System.out.println("\n1.Book Ticket  2.View Bookings  3.Cancel Booking  4.Exit");
            int ch = readInt();
            if (ch == 4) break;

            switch (ch) {
                case 1:
                    System.out.println("Choose Bus: 1.Orange 2.InterCity");
                    Bus b = buses[readInt() - 1];
                    System.out.println("Choose Route (1-4): 1.vja to hyd 2.vja to bnglr 3.hyd to chni 4.chni to bnglr");
                    b.routes[readInt() - 1].bookSeat();
                    break;
                case 2:
                    viewBookings();
                    break;
                case 3:
                    cancelBooking();
                    break;
            }
        }
        System.out.println("Thank you");
    }

    static int readInt() 
    {
        try 
        { 
        	return Integer.parseInt(sc.nextLine()); 
        	}
        catch (Exception e) { return -1; }
    }
}
