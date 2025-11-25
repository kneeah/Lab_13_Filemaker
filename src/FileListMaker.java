import java.io.*;
import java.nio.file.*;
import java.util.*;

public class FileListMaker {

    private static ArrayList<String> myList = new ArrayList<>();
    private static Scanner scanner = new Scanner(System.in);
    private static boolean needsToBeSaved = false;
    private static String currentFileName = "";

    public static void main(String[] args) {
        boolean quit = false;
        String menuChoice;

        while (!quit) {
            displayList();
            displayMenu();

            menuChoice = SafeInput.getRegExString(scanner, "Enter your choice", "[AaDdIiMmOoSsCcVvQq]");

            try {
                switch (menuChoice.toUpperCase()) {
                    case "A":
                        addItem();
                        break;
                    case "D":
                        deleteItem();
                        break;
                    case "I":
                        insertItem();
                        break;
                    case "M":
                        moveItem();
                        break;
                    case "O":
                        openList();
                        break;
                    case "S":
                        saveList();
                        break;
                    case "C":
                        clearList();
                        break;
                    case "V":
                        viewList();
                        break;
                    case "Q":
                        quit = quitProgram();
                        break;
                }
            } catch (IOException e) {
                System.out.println("File error: " + e.getMessage());
            }
        }

        System.out.println("Exiting program.");
        scanner.close();
    }

    private static void displayMenu() {
        System.out.println("\nA - Add an item to the list");
        System.out.println("D - Delete an item from the list");
        System.out.println("I - Insert an item into the list");
        System.out.println("M - Move an item");
        System.out.println("O - Open a list file from disk");
        System.out.println("S - Save the current list to disk");
        System.out.println("C - Clear the list");
        System.out.println("V - View the list");
        System.out.println("Q - Quit");
    }

    private static void displayList() {
        System.out.println("\nCurrent List:");
        if (myList.isEmpty()) {
            System.out.println("[Empty]");
        } else {
            for (int i = 0; i < myList.size(); i++) {
                System.out.println((i + 1) + ". " + myList.get(i));
            }
        }
    }

    private static void displayNumberedList() {
        for (int i = 0; i < myList.size(); i++) {
            System.out.println((i + 1) + ". " + myList.get(i));
        }
    }

    private static void addItem() {
        String newItem = SafeInput.getNonZeroLenString(scanner, "Enter the item to add");
        myList.add(newItem);
        System.out.println("Item added.");
        needsToBeSaved = true;
    }

    private static void deleteItem() {
        if (myList.isEmpty()) {
            System.out.println("The list is empty. Nothing to delete.");
            return;
        }

        displayNumberedList();
        int itemNumber = SafeInput.getRangedInt(scanner, "Enter the number of the item to delete", 1, myList.size());

        myList.remove(itemNumber - 1);
        System.out.println("Item deleted.");
        needsToBeSaved = true;
    }

    private static void insertItem() {
        if (myList.isEmpty()) {
            System.out.println("List is empty. Adding item to the list.");
            addItem();
            return;
        }

        displayNumberedList();
        int position = SafeInput.getRangedInt(scanner, "Enter the position to insert at", 1, myList.size() + 1);
        String newItem = SafeInput.getNonZeroLenString(scanner, "Enter the item to insert");

        myList.add(position - 1, newItem);
        System.out.println("Item inserted.");
        needsToBeSaved = true;
    }

    private static void moveItem() {
        if (myList.isEmpty()) {
            System.out.println("The list is empty. Nothing to move.");
            return;
        }

        if (myList.size() == 1) {
            System.out.println("Only one item in the list. Nothing to move.");
            return;
        }

        displayNumberedList();

        int fromPosition = SafeInput.getRangedInt(scanner, "Enter the number of the item to move", 1, myList.size());
        int toPosition = SafeInput.getRangedInt(scanner, "Enter the new position for the item", 1, myList.size());

        String itemToMove = myList.remove(fromPosition - 1);
        myList.add(toPosition - 1, itemToMove);

        System.out.println("Item moved.");
        needsToBeSaved = true;
    }

    private static void openList() throws IOException {
        if (needsToBeSaved) {
            System.out.println("You have unsaved changes!");
            boolean saveFirst = SafeInput.getYNConfirm(scanner, "Do you want to save the current list before loading a new one?");

            if (saveFirst) {
                if (currentFileName.isEmpty()) {
                    currentFileName = SafeInput.getNonZeroLenString(scanner, "Enter filename to save (without .txt extension)");
                }
                saveListToFile(currentFileName);
                needsToBeSaved = false;
            }
        }

        String fileToLoad = SafeInput.getNonZeroLenString(scanner, "Enter filename to load (without .txt extension)");
        loadListFromFile(fileToLoad);
        currentFileName = fileToLoad;
        needsToBeSaved = false;
    }

    private static void loadListFromFile(String fileName) throws IOException {
        if (!fileName.endsWith(".txt")) {
            fileName = fileName + ".txt";
        }

        Path filePath = Paths.get("src/" + fileName);
        myList = new ArrayList<>(Files.readAllLines(filePath));

        System.out.println("List loaded.");
    }

    private static void saveList() throws IOException {
        if (myList.isEmpty()) {
            System.out.println("The list is empty. Nothing to save.");
            return;
        }

        if (currentFileName.isEmpty()) {
            currentFileName = SafeInput.getNonZeroLenString(scanner, "Enter filename to save (without .txt extension)");
        }

        saveListToFile(currentFileName);
        needsToBeSaved = false;
    }

    private static void saveListToFile(String fileName) throws IOException {
        if (!fileName.endsWith(".txt")) {
            fileName = fileName + ".txt";
        }

        Path filePath = Paths.get("src/" + fileName);
        Files.write(filePath, myList);

        System.out.println("List saved.");
    }

    private static void clearList() {
        if (myList.isEmpty()) {
            System.out.println("The list is already empty!");
            return;
        }

        boolean confirm = SafeInput.getYNConfirm(scanner, "Are you sure you want to clear all items?");

        if (confirm) {
            myList.clear();
            System.out.println("List cleared.");
            needsToBeSaved = true;
        }
    }

    private static void viewList() {
        System.out.println("\nCurrent List:");
        if (myList.isEmpty()) {
            System.out.println("[Empty]");
        } else {
            for (int i = 0; i < myList.size(); i++) {
                System.out.println((i + 1) + ". " + myList.get(i));
            }
        }
    }

    private static boolean quitProgram() throws IOException {
        if (needsToBeSaved) {
            System.out.println("You have unsaved changes!");
            boolean saveBeforeQuit = SafeInput.getYNConfirm(scanner, "Do you want to save before quitting?");

            if (saveBeforeQuit) {
                if (currentFileName.isEmpty()) {
                    currentFileName = SafeInput.getNonZeroLenString(scanner, "Enter filename to save (without .txt extension)");
                }
                saveListToFile(currentFileName);
            }
        }

        boolean confirmQuit = SafeInput.getYNConfirm(scanner, "Are you sure you want to quit?");

        if (confirmQuit) {
            return true;
        } else {
            return false;
        }
    }
}