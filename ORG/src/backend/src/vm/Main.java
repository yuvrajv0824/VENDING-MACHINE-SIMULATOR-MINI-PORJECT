package vm;

import com.sun.net.httpserver.HttpServer;
import connection.WebServer;
import java.util.Scanner;

// beginner-style console menu + web server launcher
public class Main {
    public static void main(String[] args) {
        VendMach vm = new VendMach(); // create vending machine instance with default stock
        // web-only mode: java -cp out vm.Main --web
        if (args.length > 0 && args[0].equalsIgnoreCase("--web")) {
            int port = (args.length > 1) ? Integer.parseInt(args[1]) : 8080; // use custom port if passed, else 8080
            HttpServer srv = WebServer.start(vm, port);                      // start built-in HTTP server
            if (srv == null) return;                                         // exit if no port in range was free
            Scanner sc = new Scanner(System.in);                             // read stdin to wait for Enter key
            if (sc.hasNextLine()) { sc.nextLine(); srv.stop(0); }            // stop server when user presses Enter
            else { try { Thread.currentThread().join(); } catch (InterruptedException ignored) {} } // keep alive if no stdin
            return;
        }

        Scanner sc = new Scanner(System.in); // scanner for console menu input
        HttpServer srv = null;               // holds optional web server started from menu
        int ch = -1;                         // current menu choice

        // console menu loop (0 = exit)
        do {
            System.out.println("\nBal: Rs." + vm.getBal() + " | Items: " + vm.getItemCount() + " | Sales: Rs." + vm.getSales()); // print status bar
            System.out.println("1.Items  2.Coin  3.Buy  4.Refund  5.Restock  6.Add  7.Web  8.Sort A-Z  0.Exit"); // print menu options
            System.out.print("Choice: ");
            try {
                ch = Integer.parseInt(sc.nextLine().trim()); // parse menu number
                if (ch == 1) { // show all items
                    ItemInfo[] list = vm.getItems(); // fetch active item slots
                    for (int i = 0; i < list.length; i++) {
                        ItemInfo it = list[i]; // current item
                        System.out.printf("%-3s %-13s Rs.%-2d (x%d)%n", it.getId(), it.getName(), it.getPrice(), it.getQty()); // print formatted row
                    }
                } else if (ch == 2) { // insert coin
                    System.out.print("Coin (1/2/5/10/20): ");
                    int coin = Integer.parseInt(sc.nextLine().trim()); // read coin value
                    System.out.println("Bal: Rs." + vm.insertCoin(coin)); // add coin and print new balance
                } else if (ch == 3) { // buy item(s)
                    System.out.print("Slot or cart (A1 or A1:2,B4:1): ");
                    String cart = sc.nextLine().trim(); // read cart string
                    System.out.print("Pay (CASH / UPI / CARD): ");
                    Payment pay = new Payment(sc.nextLine().trim()); // create Payment mode
                    System.out.println(vm.buyCart(cart, pay).msg);   // run purchase and print receipt
                } else if (ch == 4) { // refund coins
                    String s = WebServer.formatCoins(vm.refund()); // refund inserted coins and format text
                    System.out.println(s.isEmpty() ? "No balance" : "Refunded: " + s); // print refund result
                } else if (ch == 5) { // restock slot
                    System.out.print("Code & qty: ");
                    vm.restock(sc.next(), Integer.parseInt(sc.next())); // add qty to slot
                    sc.nextLine(); // consume trailing newline
                } else if (ch == 6) { // add new item
                    System.out.print("Code Name Price Qty Emoji: ");
                    vm.addItem(sc.next(), sc.next(), Integer.parseInt(sc.next()), Integer.parseInt(sc.next()), sc.next()); // add/overwrite slot
                    sc.nextLine(); // consume trailing newline
                } else if (ch == 7 && srv == null) { // start web UI
                    srv = WebServer.start(vm, 8080); // launch HTTP server on port 8080+
                } else if (ch == 8) { // sort items A-Z
                    vm.sortByName(); // bubble-sort items alphabetically
                    System.out.println("Sorted " + vm.getItemCount() + " items A-Z");
                } else if (ch != 0) {
                    System.out.println("Invalid choice."); // warn on unknown option
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Enter a valid number"); // handle non-numeric input
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage()); // print vending/validation error
            }
        } while (ch != 0);

        if (srv != null) srv.stop(0); // stop web server if it was started
        sc.close();                   // close console scanner
    }
}
