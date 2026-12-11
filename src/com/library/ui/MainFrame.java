package com.library.ui;

import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.model.Magazine;
import com.library.service.Library;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.util.List;

// main graphical window for the Personal Library Manager
public class MainFrame extends JFrame {
    private final Library library;

    // form components
    private JComboBox<String> typeCombo;
    private JTextField titleField;
    private JLabel authorOrIssueLabel;
    private JTextField authorOrIssueField;
    private JComboBox<String> genreCombo;
    private JTextField yearField;

    // search and table components
    private JTextField searchField;
    private JTable table;
    private DefaultTableModel tableModel;

    public MainFrame() {
        library = new Library();

        // basic window setup
        setTitle("Personal Library Manager");
        setSize(920, 580);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        setJMenuBar(createMenuBar());
        add(createTopPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createButtonPanel(), BorderLayout.SOUTH);

        // load initial items into the table
        refreshTable(library.getAll());
    }

    // builds the File menu bar for saving, loading, and exiting
    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");

        JMenuItem saveItem = new JMenuItem("Save to CSV...");
        JMenuItem loadItem = new JMenuItem("Load from CSV...");
        JMenuItem exitItem = new JMenuItem("Exit");

        saveItem.addActionListener(e -> handleSave());
        loadItem.addActionListener(e -> handleLoad());
        exitItem.addActionListener(e -> dispose());

        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);

        return menuBar;
    }

    // builds the search bar and input form at the top of the window
    private JPanel createTopPanel() {
        JPanel topContainer = new JPanel(new BorderLayout(8, 8));
        topContainer.setBorder(BorderFactory.createEmptyBorder(10, 12, 0, 12));

        // search bar panel using FlowLayout
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchPanel.add(new JLabel("Search (Title or Author):"));
        searchField = new JTextField(24);
        JButton searchButton = new JButton("Search");
        JButton clearSearchButton = new JButton("Show All");

        searchButton.addActionListener(e -> handleSearch());
        searchField.addActionListener(e -> handleSearch());
        clearSearchButton.addActionListener(e -> {
            searchField.setText("");
            refreshTable(library.getAll());
        });

        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(clearSearchButton);

        // input form panel using GridLayout
        JPanel formPanel = new JPanel(new GridLayout(3, 4, 10, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Book / Magazine Details"));

        typeCombo = new JComboBox<>(new String[]{"Book", "Magazine"});
        titleField = new JTextField();
        authorOrIssueLabel = new JLabel("Author:");
        authorOrIssueField = new JTextField();
        genreCombo = new JComboBox<>(new String[]{
                "Fiction", "Mystery", "Sci-Fi", "Fantasy",
                "Non-Fiction", "History", "Technology", "Biography"
        });
        yearField = new JTextField();

        // update labels when switching between Book and Magazine
        typeCombo.addActionListener(e -> updateFormForSelectedType());

        formPanel.add(new JLabel("Item Type:"));
        formPanel.add(typeCombo);
        formPanel.add(new JLabel("Title:"));
        formPanel.add(titleField);

        formPanel.add(authorOrIssueLabel);
        formPanel.add(authorOrIssueField);
        formPanel.add(new JLabel("Genre:"));
        formPanel.add(genreCombo);

        formPanel.add(new JLabel("Year (1450 - 2026):"));
        formPanel.add(yearField);
        formPanel.add(new JLabel(""));
        formPanel.add(new JLabel(""));

        topContainer.add(searchPanel, BorderLayout.NORTH);
        topContainer.add(formPanel, BorderLayout.CENTER);
        return topContainer;
    }

    // builds the center table inside a JScrollPane
    private JScrollPane createTablePanel() {
        String[] columns = {"ID", "Type", "Title", "Author / Issue #", "Genre", "Year", "Status"};

        // disable direct cell editing so double-click opens item details cleanly
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0 || columnIndex == 5) {
                    return Integer.class;
                }
                return String.class;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        table.setAutoCreateRowSorter(true);

        // keep the ID column compact
        table.getColumnModel().getColumn(0).setPreferredWidth(45);
        table.getColumnModel().getColumn(0).setMaxWidth(60);

        // fill form fields when a row is clicked
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFormFromSelection();
            }
        });

        // polymorphic call to getDetails() when a row is double-clicked
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() != -1) {
                    int modelRow = table.convertRowIndexToModel(table.getSelectedRow());
                    int id = (int) tableModel.getValueAt(modelRow, 0);
                    LibraryItem item = library.findById(id);
                    if (item != null) {
                        JOptionPane.showMessageDialog(
                                MainFrame.this,
                                item.getDetails(),
                                "Item Details",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        return scrollPane;
    }

    // builds the action buttons at the bottom using FlowLayout
    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));

        JButton addButton = new JButton("Add Item");
        JButton editButton = new JButton("Update Selected");
        JButton deleteButton = new JButton("Delete Selected");
        JButton borrowReturnButton = new JButton("Borrow / Return");
        JButton clearFormButton = new JButton("Clear Form");

        addButton.addActionListener(e -> handleAdd());
        editButton.addActionListener(e -> handleUpdate());
        deleteButton.addActionListener(e -> handleDelete());
        borrowReturnButton.addActionListener(e -> handleBorrowOrReturn());
        clearFormButton.addActionListener(e -> clearForm());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(borrowReturnButton);
        buttonPanel.add(clearFormButton);

        return buttonPanel;
    }

    // switches form labels based on whether Book or Magazine is selected
    private void updateFormForSelectedType() {
        String selectedType = (String) typeCombo.getSelectedItem();
        if ("Magazine".equals(selectedType)) {
            authorOrIssueLabel.setText("Issue Number:");
            genreCombo.setEnabled(false);
        } else {
            authorOrIssueLabel.setText("Author:");
            genreCombo.setEnabled(true);
        }
    }

    // reloads the table rows from the given list of library items
    private void refreshTable(List<LibraryItem> itemsToDisplay) {
        tableModel.setRowCount(0);

        for (LibraryItem item : itemsToDisplay) {
            String authorOrIssue;
            String genre;

            if (item instanceof Book) {
                Book book = (Book) item;
                authorOrIssue = book.getAuthor();
                genre = book.getGenre();
            } else if (item instanceof Magazine) {
                Magazine magazine = (Magazine) item;
                authorOrIssue = "Issue #" + magazine.getIssueNumber();
                genre = "Magazine";
            } else {
                authorOrIssue = "-";
                genre = "-";
            }

            String status = item.isBorrowed()
                    ? "Borrowed (" + item.getBorrowerName() + ")"
                    : "Available";

            tableModel.addRow(new Object[]{
                    item.getId(),
                    item instanceof Book ? "Book" : "Magazine",
                    item.getTitle(),
                    authorOrIssue,
                    genre,
                    item.getYear(),
                    status
            });
        }
    }

    // loads the selected table row values back into the form fields
    private void populateFormFromSelection() {
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) {
            return;
        }

        int modelRow = table.convertRowIndexToModel(viewRow);
        int id = (int) tableModel.getValueAt(modelRow, 0);
        LibraryItem item = library.findById(id);

        if (item instanceof Book) {
            Book book = (Book) item;
            typeCombo.setSelectedItem("Book");
            titleField.setText(book.getTitle());
            authorOrIssueField.setText(book.getAuthor());
            genreCombo.setSelectedItem(book.getGenre());
            yearField.setText(String.valueOf(book.getYear()));
        } else if (item instanceof Magazine) {
            Magazine magazine = (Magazine) item;
            typeCombo.setSelectedItem("Magazine");
            titleField.setText(magazine.getTitle());
            authorOrIssueField.setText(String.valueOf(magazine.getIssueNumber()));
            yearField.setText(String.valueOf(magazine.getYear()));
        }
    }

    // validates inputs and adds a new book or magazine
    private void handleAdd() {
        try {
            String selectedType = (String) typeCombo.getSelectedItem();
            String title = titleField.getText();
            int year = parseWholeNumber(yearField.getText(), "Year");

            if ("Magazine".equals(selectedType)) {
                int issueNumber = parseWholeNumber(authorOrIssueField.getText(), "Issue Number");
                library.addMagazine(title, issueNumber, year);
            } else {
                String author = authorOrIssueField.getText();
                String genre = (String) genreCombo.getSelectedItem();
                library.addBook(title, author, genre, year);
            }

            refreshTable(library.getAll());
            clearForm();
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    // updates the currently selected item in the table
    private void handleUpdate() {
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) {
            showError("Please select an item in the table to update.");
            return;
        }

        int modelRow = table.convertRowIndexToModel(viewRow);
        int id = (int) tableModel.getValueAt(modelRow, 0);
        LibraryItem existing = library.findById(id);

        try {
            String selectedType = (String) typeCombo.getSelectedItem();
            String title = titleField.getText();
            int year = parseWholeNumber(yearField.getText(), "Year");

            if (existing instanceof Book && "Book".equals(selectedType)) {
                String author = authorOrIssueField.getText();
                String genre = (String) genreCombo.getSelectedItem();
                library.updateBook(id, title, author, genre, year);
            } else if (existing instanceof Magazine && "Magazine".equals(selectedType)) {
                int issueNumber = parseWholeNumber(authorOrIssueField.getText(), "Issue Number");
                library.updateMagazine(id, title, issueNumber, year);
            } else {
                showError("You cannot change a Book into a Magazine (or vice versa) while editing.");
                return;
            }

            refreshTable(library.getAll());
            clearForm();
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    // confirms and deletes the selected item
    private void handleDelete() {
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) {
            showError("Please select an item in the table to delete.");
            return;
        }

        int modelRow = table.convertRowIndexToModel(viewRow);
        int id = (int) tableModel.getValueAt(modelRow, 0);
        String title = (String) tableModel.getValueAt(modelRow, 2);

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete \"" + title + "\"?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            library.remove(id);
            refreshTable(library.getAll());
            clearForm();
        }
    }

    // borrows an available item or returns a borrowed item
    private void handleBorrowOrReturn() {
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) {
            showError("Please select an item in the table first.");
            return;
        }

        int modelRow = table.convertRowIndexToModel(viewRow);
        int id = (int) tableModel.getValueAt(modelRow, 0);
        LibraryItem item = library.findById(id);

        if (item == null) {
            return;
        }

        try {
            if (item.isBorrowed()) {
                int confirm = JOptionPane.showConfirmDialog(
                        this,
                        "Return \"" + item.getTitle() + "\" borrowed by " + item.getBorrowerName() + "?",
                        "Return Item",
                        JOptionPane.YES_NO_OPTION
                );
                if (confirm == JOptionPane.YES_OPTION) {
                    library.returnItem(id);
                }
            } else {
                String borrower = JOptionPane.showInputDialog(
                        this,
                        "Enter borrower's name for \"" + item.getTitle() + "\":",
                        "Borrow Item",
                        JOptionPane.QUESTION_MESSAGE
                );
                if (borrower != null) {
                    library.borrowItem(id, borrower);
                }
            }
            refreshTable(library.getAll());
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(ex.getMessage());
        }
    }

    // filters the table using the search box keyword
    private void handleSearch() {
        String keyword = searchField.getText();
        refreshTable(library.search(keyword));
    }

    // opens a file chooser to save the library as a CSV file
    private void handleSave() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Library to CSV");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".csv")) {
                file = new File(file.getAbsolutePath() + ".csv");
            }
            try {
                library.saveToFile(file);
                JOptionPane.showMessageDialog(this, "Library saved to " + file.getName());
            } catch (IOException ex) {
                showError("Failed to save file: " + ex.getMessage());
            }
        }
    }

    // opens a file chooser to load items from a CSV file
    private void handleLoad() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Load Library from CSV");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try {
                library.loadFromFile(file);
                refreshTable(library.getAll());
                clearForm();
                JOptionPane.showMessageDialog(this, "Library loaded from " + file.getName());
            } catch (Exception ex) {
                showError("Failed to load file: " + ex.getMessage());
            }
        }
    }

    private int parseWholeNumber(String text, String fieldName) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldName + " must be a whole number.");
        }
    }

    private void clearForm() {
        titleField.setText("");
        authorOrIssueField.setText("");
        yearField.setText("");
        genreCombo.setSelectedIndex(0);
        table.clearSelection();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input Error", JOptionPane.ERROR_MESSAGE);
    }
}
