# RouteMate — Campus Carpool Coordination System

**RouteMate** is a Java Swing and SQLite JDBC desktop application built for students of **BMS College of Engineering (BMSCE)** to coordinate daily campus carpools across Bengaluru.

## Key Features

* **9:16 Mobile Portrait Dark UI:** Built with Java Swing, custom `Graphics2D` rounded cards, pill tabs, borderless rounded tables, and an animated slide-in navigation drawer.
* **BMSCE Area Map + Mapbox Support:** Centered around BMSCE (`77.5655, 12.9410`), supporting dark Mapbox static map tiles (`mapbox/dark-v11`) when configured via `mapbox.properties` or `MAPBOX_TOKEN`, with an interactive offline vector map fallback.
* **Carpool Discovery & Driver Contact Popup:** Filter available rides by pickup or drop-off location, tap a driver's name (or double-click a row) to view their contact details popup (name, mobile number, email, vehicle, route), and request a seat.
* **Profile, Created Carpools & Request Approval:** Edit locked profile and vehicle details, remove created rides, and accept or decline incoming seat requests directly under **My Created Carpools** with transactional seat updates in SQLite.
* **Booking Info, Trip History, Safety Reports & Exports:** Track booked rides, rate accepted trips (`1-5`), submit safety reports, export `.TXT`/`.CSV` summaries, and manage records from the Admin view.

## Local Setup

1. Clone the repository:

   ```powershell
   git clone https://github.com/DhanushVeerappa/RouteMate.git
   cd RouteMate
   ```

2. Place `sqlite-jdbc-3.45.3.0.jar` and `slf4j-api-1.7.36.jar` inside `lib/`.
3. *(Optional)* Copy `mapbox.properties.example` to `mapbox.properties` and add your Mapbox public token (`pk...`). Do not commit `mapbox.properties` or `routemate.db`.
4. Run the project in PowerShell (`Ctrl + ~` in VS Code):

   ```powershell
   powershell -NoProfile -ExecutionPolicy Bypass -File .\run.ps1
   ```