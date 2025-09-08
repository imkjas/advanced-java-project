import java.util.Scanner;
import java.util.List;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.*;

public class Main {
    public static void main(String[] args) {

    	Scanner scanner = new Scanner(System.in);
    	String filename = getFilename(scanner, args);

		if (!filename.contains(".txt")) {
			filename += ".txt";
		} 

		Path filePath = Paths.get(filename);
		FileHandler fileHandler = new FileHandler(filePath);
		List<List<Cell>> table = null;

		if (fileHandler.fileExists()) {
			try {
				table = fileHandler.readFromFile(filePath);
				if (table == null || table.isEmpty()) {
					System.out.println("File is empty or invalid format.");
					return;
				}
				System.out.println("File loaded successfully.");
			} catch (Exception e) {
				System.out.println("Error reading this file. " + e.getMessage());
			}
		} else {
			System.out.println("File not found. Creating file ...");
        	table = TableService.generateRandomTable();

        	try {
        		fileHandler.writeToFile(filePath, table);
        		System.out.println("File created with generated table.");
        	} catch (IOException e) {
        		System.out.println("Failed to create file. " + e.getMessage());
        		return;
        	}
		}

	TableService service = new TableService(table, fileHandler);
	TableMenu menu = new TableMenu(table, fileHandler);

	service.printTable();
	menu.run();
    }

    private static String getFilename(Scanner scanner, String[] args) {
		if (args.length > 0) {
    		return args[0];
    	}
    	
    	String input = "";
    	while (input.trim().isEmpty()) {
    		System.out.print("Enter filename: ");
    		input = scanner.nextLine();
    		if (input.trim().isEmpty()) {
    			System.out.println("Filename cannot be empty. ");
    		}
    	}
    	return input;
	}
}

