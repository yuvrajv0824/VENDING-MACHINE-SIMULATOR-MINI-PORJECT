Snack Box - Smart Vending Machine Simulator
==========================================

1. Project Info
---------------
A mini-project vending machine simulator with both a console menu and a web UI.
It manages product stock, multi-item cart, Cash/UPI/Card payments, greedy coin change, refunds, and A-Z sorting.
Frontend: HTML, CSS, JavaScript
Backend: Core Java (OOP, arrays, exceptions, built-in HttpServer)
Database: None (in-memory)

2. Project Structure
--------------------
exp/
  backend/src/vm/ItemInfo.java       - Snack model (id, name, price, qty, icon)
  backend/src/vm/Restock.java        - Stock array, default 20 items, add/edit/move/restock, A-Z bubble sort
  backend/src/vm/Payment.java        - Payment mode check (Cash, UPI, Card)
  backend/src/vm/VendMach.java       - Coin balance, cart checkout, refund, greedy coin change
  backend/src/vm/Main.java           - Console menu (do-while) and web launcher
  backend/src/connection/WebServer.java - Built-in HTTP server and JSON API bridge
  frontend/index.html                - Snack Box web UI (HTML, CSS, JS)

3. How to Run
-------------
Compile:
  javac -encoding UTF-8 -d exp/out -sourcepath exp/backend/src exp/backend/src/vm/*.java exp/backend/src/connection/*.java

Run Web UI:
  java -cp exp/out vm.Main --web
  Open http://localhost:8080 in your browser.

Run Console CLI:
  java -cp exp/out vm.Main

4. Run in IntelliJ IDEA
-----------------------
1. Open File -> Project Structure (Ctrl + Alt + Shift + S) and select your JDK (e.g. JDK 24).
2. Right-click ORG/src/backend/src (or backend/src) -> Mark Directory as -> Sources Root.
3. Go to Run -> Edit Configurations... -> + -> Application:
   - Name: Main
   - Main class: vm.Main
   - Program arguments: --web   (leave blank for Console CLI)
   - Working directory: <project-root>\ORG\src
   - Leave "Store as project file" unchecked.
4. Click Apply -> OK, then click the green Run button.

Note on *.iml / .idea/:
  IntelliJ creates a local *.iml module file (and .idea/ folder) to store your
  Sources Root and JDK settings. Both are ignored by .gitignore so they stay
  out of GitHub; you can safely delete them anytime, though IntelliJ will need
  Sources Root re-marked if you reopen the project.
