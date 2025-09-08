import java.util.List;
import java.util.ArrayList;
import java.util.Random;
import java.util.Collections;
import java.util.Comparator;
import java.util.Scanner;
import java.io.IOException;

public class TableService{ 
	public static final String CELL_ARROW = "\u21D4";
	public static final String CHANGE_ARROW = "\u2192";

	private List<List<Cell>> table;
    private FileHandler fileHandler;
    Scanner scanner = new Scanner(System.in);

    public TableService(List<List<Cell>> table, FileHandler fileHandler) {
        this.table = table;
        this.fileHandler = fileHandler;
    }

    public static List<List<Cell>> generateRandomTable() {
    	Random rand = new Random();
    	int rows = rand.nextInt(2) + 9;
    	int minCols = 2;
    	int maxCols = 10;

    	TableGenerator generator = new RandomTableGenerator();
    	return generator.generateTable(rows, minCols, maxCols);
    }

    public static List<List<Cell>> generateRandomTable(int rows, int minCols, int maxCols) {
        TableGenerator generator = new RandomTableGenerator();
        return generator.generateTable(rows, minCols, maxCols);
    }

	public void searchTable() {
		System.out.print("Search: ");
		String searchValue = scanner.nextLine().trim();

		if (searchValue.length() < 1 || searchValue.length() > 3) {
			System.out.println("Search value must be 1 to 3 characters.");
			return;
		}

		boolean found = false;
		int rowIndex = 0;

		for (List<Cell> row : table) {
			int colIndex = 0;
			for (Cell cell : row) {
				int keyOccurrences = countOccurrences(cell.getKey(), searchValue);
				int valueOccurrences = countOccurrences(cell.getValue(), searchValue);
				int totalOccurrences = keyOccurrences	+ valueOccurrences;

				if (totalOccurrences	> 0) {
					System.out.println(totalOccurrences + " occurrence/s at [" + rowIndex + "," + colIndex + "] "
						+ "(Key: " + cell.getKey() + ", Value: " + cell.getValue() + ")");
					found = true;
				}
				colIndex++;
			}
			rowIndex++;
		}

		if (!found) {
			System.out.println("No occurrences found.");
		}

	}

	private int countOccurrences(String text, String pattern) {
		int count = 0;
		for (int i = 0; i <= text.length() - pattern.length(); i++) {
			if (text.substring(i, i + pattern.length()).equals(pattern)) {
				count++;
			}
		}
		return count;
	}

	public void editTable() {
		int rowIndex = -1;
		int colIndex = -1;

		while (true) {
			System.out.print("Edit (e.g. 2x3): ");
			String editIndex = scanner.nextLine().trim();

			if(!editIndex.matches("\\d+x\\d+")) {
				System.out.println("Invalid format.");
				continue;
			}

			String[] parts = editIndex.split("x");

			try {
				rowIndex = Integer.parseInt(parts[0]) - 1;
				colIndex = Integer.parseInt(parts[1]) - 1;

				if (rowIndex < 0 || colIndex < 0 || 
					rowIndex >= table.size() || colIndex >= table.get(rowIndex).size()) {
					System.out.println("Out of bounds. Please enter valid row and column.");
					continue;
				}
				break;
			} catch (NumberFormatException e) {
				System.out.println("Invalid numbers. Please enter positive integers.");
			}
		}

		Cell targetCell = table.get(rowIndex).get(colIndex);
		System.out.println("Current Cell: [ " + targetCell.getKey() + " " + CELL_ARROW + " " + targetCell.getValue() + " ]");


		while (true) {
	        System.out.println("What do you want to edit?");
	        System.out.println("1. Key");
	        System.out.println("2. Value");
	        System.out.println("3. Both");
	        System.out.print("Choice: ");
	        String choice = scanner.nextLine().trim();

        	switch (choice) {
	            case "1" -> {
	                String newKey = promptAsciiString(scanner, "New Key: ");

	                if (newKey.equals(targetCell.getKey())) {
	                	System.out.println("New key is the same as the current key. No changes made.");
	                	return;
	                }

	                System.out.println("Key updated: " + targetCell.getKey() + " " + CHANGE_ARROW + " " + newKey);
	                targetCell.setKey(newKey);
	                saveChanges();
	                return;
	            }
	            case "2" -> {
	                String newValue = promptAsciiString(scanner, "New Value: ");
	                
	                if (newValue.equals(targetCell.getValue())) {
	                	System.out.println("New value is the same as the current value. No changes made.");
	                	return;
	                }

	                System.out.println("Value updated: " + targetCell.getValue() + " " + CHANGE_ARROW + " " + newValue);
	                targetCell.setValue(newValue);
	                saveChanges();
	                return;
	            }
	            case "3" -> {
	                String newKey = promptAsciiString(scanner, "New Key: ");
	                String newValue = promptAsciiString(scanner, "New Value: ");

	                if (newKey.equals(targetCell.getKey()) && newValue.equals(targetCell.getValue())) {
	                	System.out.println("Both key and value is the same as the current key and value. No changes made.");
	                	return;
	                }

	                System.out.print("Cell updated: ");
	                System.out.print(targetCell.getKey() + " " + CELL_ARROW + " " + targetCell.getValue());
	                System.out.print(" " + CHANGE_ARROW + " " + newKey + " " + CELL_ARROW + " " + newValue + "\n");
	                targetCell.setKey(newKey);
	                targetCell.setValue(newValue);
	                saveChanges();
	                return;
	            }
	            default -> System.out.println("Invalid choice. Try again.");
        	}
    	}

	}

	private String promptAsciiString(Scanner scanner, String label) {
    	while (true) {
	        System.out.print(label);
	        String input = scanner.nextLine().trim();
	        if (Cell.isValidAscii(input)) {
	        	return input;
	        } 

	        System.out.println("Invalid input. Must be exactly 3 character.");
    	}
	}

	public void addRow() {
		int insertIndex;
		while (true) {
			System.out.print("Enter row number to insert the new row at : ");

			try {
				insertIndex = Integer.parseInt(scanner.nextLine()) -1;

				if (insertIndex < 0 || insertIndex > table.size()) {
					System.out.println("Invalid row number. Must be 1 to " + table.size() + ". "); 
					continue;
				}
				break;
			} catch (NumberFormatException e) {
				System.out.println("Invalid input. Enter a number.");
			}
		}

		int cellCount;

		while (true) {
			System.out.print("Enter the number of cells to add in the new row: ");

			try {
				cellCount = Integer.parseInt(scanner.nextLine());
				if (cellCount <= 0) {
					System.out.println("Number of cells must be greater than 0. ");
					continue;
				}
				break;
			} catch (NumberFormatException e) {
				System.out.println("Invalid input. Enter a number.");
			}
		}

		List<Cell> newRow = new ArrayList<>();
		for (int i = 0; i < cellCount; i++) {
			String key = RandomTableGenerator.generateRandomString(3);
			String value = RandomTableGenerator.generateRandomString(3);
			newRow.add(new Cell(key, value));
		}

		table.add(insertIndex, newRow);

		System.out.println("New row inserted at position " + (insertIndex + 1));
		printTable();
		saveChanges();

	}

	public void sortTable() {
		int rowIndex;
		while (true) {
			System.out.print("Enter row number to sort: ");

			try {
				rowIndex = Integer.parseInt(scanner.nextLine()) - 1;

				if (rowIndex < 0 || rowIndex >= table.size()) {
					System.out.println("Invalid row number.");
					continue;
				}

				break;

			} catch (NumberFormatException e) {
				System.out.println("Invalid input. Enter a valid row number.");
			}
		}

		final boolean ascending;
		while (true) {
			System.out.print("Sort order (asc/desc): ");
			String order = scanner.nextLine().trim().toLowerCase();

			if (order.equals("asc")) {
				ascending = true;
				break;
			} else if (order.equals("desc")) {
				ascending = false;
				break;
			} else {
				System.out.println("Invalid input. Type 'asc' or 'desc'. ");
			}
		}

		List<Cell> rowToSort = table.get(rowIndex);

		Collections.sort(rowToSort, new Comparator<Cell>() {
		    @Override
		    public int compare(Cell c1, Cell c2) {
		        String s1 = c1.getKey() + c1.getValue();
		        String s2 = c2.getKey() + c2.getValue();
		        if (ascending) {
		            return s1.compareTo(s2);
		        } else {
		            return s2.compareTo(s1);
		        }
		    }
		});
		System.out.println("Row " + (rowIndex + 1) + " sorted in " +
			(ascending ? "ascending" : "descending") + " order.");
		printTable();
		saveChanges();

	}

	public void printTable() {
		int rowIndex = 0;
    	System.out.println();
        for (List<Cell> row : table) {
        	System.out.print("Row " + (rowIndex + 1) + ": ");
            for (Cell cell : row) {
                System.out.print("[ " + cell.getKey() + " " + CELL_ARROW + " " + cell.getValue() + " ]");
            }
            System.out.println();
            rowIndex++;
        }
	}

	public void resetTable() {
		System.out.println("This is reset");

		while (true) {
			try {
			    System.out.print("Enter number of rows: ");
			    int rows = Integer.parseInt(scanner.nextLine());

			    System.out.print("Enter minimum number of columns: ");
			    int minCols = Integer.parseInt(scanner.nextLine());
	
			    System.out.print("Enter maximum number of columns: ");
			    int maxCols = Integer.parseInt(scanner.nextLine());

			    if (rows <= 0 || minCols <= 0 || maxCols <= 0) {
		            System.out.println("Rows and columns must be positive integers.");
		            continue;
		        }

			    if (minCols > maxCols) {
			        System.out.println("Minimum columns cannot be greater than maximum.");
			        continue;
			    }

			    this.table = generateRandomTable(rows, minCols, maxCols);
			    saveChanges();
			    System.out.println("Table has been reset.");
			    printTable();
			    break;

			} catch (NumberFormatException e) {
			    System.out.println("Invalid input. Please enter integers only.");
			}
		}
	}

	private void saveChanges() {
	    try {
    		fileHandler.saveTable(table);
    		System.out.println("Changes saved to file.");
		} catch (IOException e) {
    		System.out.println("Failed to save changes: " + e.getMessage());
		}
	}

}