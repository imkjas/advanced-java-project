import java.util.List;
@FunctionalInterface
public interface TableGenerator{
	List<List<Cell>> generateTable(int rows, int minCols, int maxCols);
}