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
