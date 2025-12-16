import java.util.List;

/**
 * Abstract base class for sales analysis
 */
public abstract class SalesAnalyzer {
    
    /**
     * Calculate average sales from historical data
     * @param salesHistory List of sales records
     * @return Average sales quantity
     */
    public double calculateAverage(List<Sales> salesHistory) {
        if (salesHistory == null || salesHistory.isEmpty()) {
            return 0.0;
        }
        
        int total = 0;
        for (Sales sale : salesHistory) {
            total += sale.getQuantity();
        }
        
        return (double) total / salesHistory.size();
    }
    
    /**
     * Calculate total sales from historical data
     * @param salesHistory List of sales records
     * @return Total sales quantity
     */
    public int calculateTotal(List<Sales> salesHistory) {
        if (salesHistory == null || salesHistory.isEmpty()) {
            return 0;
        }
        
        int total = 0;
        for (Sales sale : salesHistory) {
            total += sale.getQuantity();
        }
        
        return total;
    }
    
    /**
     * Abstract method to be implemented by subclasses for specific analysis
     * @param salesHistory List of sales records
     * @return Analysis result
     */
    public abstract double analyze(List<Sales> salesHistory);
}
