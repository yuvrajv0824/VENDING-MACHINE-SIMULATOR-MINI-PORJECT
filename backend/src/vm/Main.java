package vm;

import com.sun.net.httpserver.HttpServer;
import connection.WebServer;
import java.util.Scanner;

// beginner-style console menu + web server launcher
public class Main {
    public static void main(String[] args) {
        VendMach vm = new VendMach();
        // web-only mode: java -cp exp/out vm.Main --web
        if (args.length > 0 && args[0].equalsIgnoreCase("--web")) {
            int port = (args.length > 1) ? Integer.parseInt(args[1]) : 8080;
            HttpServer srv = WebServer.start(vm, port);
            if (srv == null) return;
            Scanner sc = new Scanner(System.in);
            if (sc.hasNextLine()) { sc.nextLine(); srv.stop(0); }
            else { try { Thread.currentThread().join(); } catch (InterruptedException ignored) {} }
            return;
        }

        Scanner sc = new Scanner(System.in);
        HttpServer srv = null;
        int ch = -1;

        // console menu loop (0 = exit)
        do {
            System.out.println("\nBal: Rs." + vm.getBal() + " | Items: " + vm.getItemCount() + " | Sales: Rs." + vm.getSales());
            System.out.println("1.Items  2.Coin  3.Buy  4.Refund  5.Restock  6.Add  7.Web  8.Sort A-Z  0.Exit");
            System.out.print("Choice: ");
            try {
                ch = Integer.parseInt(sc.nextLine().trim());
                if (ch == 1) { // show all items
                    ItemInfo[] list = vm.getItems();
                    for (int i = 0; i < list.length; i++) {
                        ItemInfo it = list[i];
                        System.out.printf("%-3s %-13s Rs.%-2d (x%d)%n", it.getId(), it.getName(), it.getPrice(), it.getQty());
                    }
                } else if (ch == 2) { // insert coin
                    System.out.print("Coin (1/2/5/10/20): ");
                    int coin = Integer.parseInt(sc.nextLine().trim());
                    System.out.println("Bal: Rs." + vm.insertCoin(coin));
                } else if (ch == 3) { // buy item(s)
                    System.out.print("Slot or cart (A1 or A1:2,B4:1): ");
                    String cart = sc.nextLine().trim();
                    System.out.print("Pay (CASH / UPI / CARD): ");
                    Payment pay = new Payment(sc.nextLine().trim());
                    System.out.println(vm.buyCart(cart, pay).msg);
                } else if (ch == 4) { // refund coins
                    String s = WebServer.formatCoins(vm.refund());
                    System.out.println(s.isEmpty() ? "No balance" : "Refunded: " + s);
                } else if (ch == 5) { // restock slot
                    System.out.print("Code & qty: ");
                    vm.restock(sc.next(), Integer.parseInt(sc.next()));
                    sc.nextLine();
                } else if (ch == 6) { // add new item
                    System.out.print("Code Name Price Qty Emoji: ");
                    vm.addItem(sc.next(), sc.next(), Integer.parseInt(sc.next()), Integer.parseInt(sc.next()), sc.next());
                    sc.nextLine();
                } else if (ch == 7 && srv == null) { // start web UI
                    srv = WebServer.start(vm, 8080);
                } else if (ch == 8) { // sort items A-Z
                    vm.sortByName();
                    System.out.println("Sorted " + vm.getItemCount() + " items A-Z");
                } else if (ch != 0) {
                    System.out.println("Invalid choice.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Enter a valid number");
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        } while (ch != 0);

        if (srv != null) srv.stop(0);
        sc.close();
    }
}
