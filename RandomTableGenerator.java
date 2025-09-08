import java.util.Random;
import java.util.List;
import java.util.ArrayList;

public class RandomTableGenerator implements TableGenerator {

	private static final Random random = new Random();

	@Override
	public List<List<Cell>> generateTable(int rows, int minCols, int maxCols) {
		List<List<Cell>> table = new ArrayList<>();
		for (int i = 0; i < rows; i++) {
			int cols = random.nextInt(maxCols - minCols + 1) + minCols;
			List<Cell> row = new ArrayList<>();
			for (int j = 0; j < cols; j++) {
				String key = generateRandomString(3);
				String value = generateRandomString(3);
				row.add(new Cell(key, value));
			}
			table.add(row);
		}
		return table;
	}
	
	public static List<List<Cell>> generateRandomTable(int rows, int minCols, int maxCols) {
        TableGenerator generator = new RandomTableGenerator();
        return generator.generateTable(rows, minCols, maxCols);
    }

	public static String generateRandomString(int length) {
		int minAscii = 33;
        int maxAscii = 126;
        int range = maxAscii - minAscii + 1;
		StringBuilder randomValue = new StringBuilder();
		for (int i = 0; i < length; i++){
			int randomAsciiValue = minAscii + random.nextInt(range);
			randomValue.append((char) randomAsciiValue);
		}
		return randomValue.toString();
	}
}