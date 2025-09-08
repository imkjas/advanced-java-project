import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;

public class FileHandler{
	public static final String CELL_DELIMITER = "\u21D4"; // ⇔
	public static final String ROW_DELIMITER = "\u00B6"; // ¶

	private Path filePath;

	public FileHandler (Path filePath) {
		this.filePath = filePath;
	}

	public List<List<Cell>> readFromFile(Path filePath) throws IOException {
	    List<List<Cell>> table = new ArrayList<>();
	    List<String> lines = Files.readAllLines(filePath);

	    String delimiter = CELL_DELIMITER; 

	    for (String line : lines) {
	        if (line.trim().isEmpty()) continue;

	        String[] cellTokens = line.split(ROW_DELIMITER); 
	        List<Cell> row = new ArrayList<>();

	        for (String token : cellTokens) {
	            if (!token.contains(delimiter)) {
	                return null;
	            }

	            String[] parts = token.split(delimiter);
	            if (parts.length != 2) {
	                return null;
	            }

	            String key = parts[0].trim();
	            String value = parts[1].trim();

	            if (!Cell.isValidAscii(key) || !Cell.isValidAscii(value)) {
	                return null;
	            }

	            row.add(new Cell(key, value));
	        }

	        table.add(row);
	    }

	    return table;
	}

	public void writeToFile(Path filePath, List<List<Cell>> table) throws IOException {
	   	List<String> lines = new ArrayList<>();

	   	for (List<Cell> row : table) {
	   		List<String> cellStrings= new ArrayList<>();
	   		for (Cell cell : row) {
	   			cellStrings.add(cell.toString());
	   		}
    		lines.add(String.join(ROW_DELIMITER, cellStrings));
    	}
	    	Files.write(filePath, lines, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
	}

	public void saveTable(List<List<Cell>> table) throws IOException {
	    writeToFile(filePath, table);
	}

	public boolean fileExists() {
        return Files.exists(filePath);
    }

    public Path getPath() {
        return filePath;
    }
}