# POS Invoice Application

A Java Swing desktop application for managing a Point of Sale (POS) system with invoice creation, item management, and history tracking.

## Features
- **Item Management**: Add, edit, delete, and search items (name, code, prices, category, status, image path).
- **Invoice Creation**: Search items, add to invoice, select billing type (Retail/Wholesale), calculate totals, and save.
- **Invoice History**: View, search, and cancel invoices; display details in a printable preview.
- **Bonus Features**:
  - Light/Dark theme toggle.
  - Printable invoice preview.
  - MVC architecture.
  - Keyboard shortcuts (F2: new item/invoice, F5: save invoice).
  - Simple login system (username: admin, password: password).

## Setup
1. **Install JDK 17+**: Download from [Oracle](https://www.oracle.com/java/technologies/downloads/) or [Adoptium](https://adoptium.net/). Set `JAVA_HOME` and add `%JAVA_HOME%\bin` to `PATH`.
2. **Install VS Code**: Download from [code.visualstudio.com](https://code.visualstudio.com/). Install the Java Extension Pack.
3. **Download SQLite JDBC**: Place `sqlite-jdbc.jar` (e.g., v3.46.1.3) in `lib/` from [GitHub](https://github.com/xerial/sqlite-jdbc/releases).
4. **Open Project**: Open `POSInvoiceApp` in VS Code (File > Open Folder).
5. **Configure VS Code**:
   - Set `src/main/java` as source root (right-click > Add to Java Source Path).
   - Create `.vscode/settings.json`:
     ```json
     {
         "java.project.sourcePaths": ["src/main/java"],
         "java.project.referencedLibraries": ["lib/sqlite-jdbc.jar"]
     }