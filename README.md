# Personal Library Manager

**Author:** Ezekiel Gabriel Tito S. Aguilar  
**Section:** G8

Personal Library Manager is a desktop app that organize a personal collection of books and magazines. Users can add new items, edit existing entries, delete items with a confirmation dialog, search by title or author, sort columns by clicking table headers, borrow and return items with borrower tracking, and save or load the collection using CSV files.

## Application Preview
![Application Screenshot](docs/screenshot.png)

## UML Class Diagram
![UML Class Diagram](docs/uml.png)

## How to Run
1. Clone this repository in your terminal or Command Prompt:
   ```bash
   git clone https://github.com/ezekielaguilar657-gif/LibraryManager.git
   ```
2. Open the `LibraryManager` folder in **IntelliJ IDEA** (JDK 17 or newer).
3. Run `src/com/library/Main.java` to launch the graphical interface.

## Reflection
Building Personal Library Manager honestly helped me understand how OOP actually works in a real app. At first, I wanted to put almost everything straight into the button actions in `MainFrame`, but splitting the data models (`com.library.model`), the library service (`com.library.service`), and the GUI (`com.library.ui`) kept things from getting messy and made fixing bugs way easier. Seeing all five OOP principles work together in one project really made the concepts click for me: `LibraryItem` handles abstraction as the base blueprint, `Book` and `Magazine` use inheritance to share common fields while adding their own attributes, private fields with checks inside the setters handle encapsulation, `Borrowable` acts as the interface for borrowing and returning items, and double-clicking a table row demonstrates polymorphism by calling `getDetails()` through a `LibraryItem` reference.

The hardest parts were dealing with all the edge cases in a Swing interface and keeping data consistent when saving or loading files. I had to figure out how to catch bad inputs (like someone typing letters or years outside 1450 to 2026) so the program wouldn't crash, make sure sorting the table columns still edited or deleted the right item using its ID instead of its visual row position, and keep the auto-increment IDs from breaking after loading items back from a CSV file. Debugging those issues taught me how important defensive input validation and separation of concerns are when building a GUI. Overall, working through this project from scratch gave me a much better feel for Java Swing, event handling, and structuring a complete Java application properly.