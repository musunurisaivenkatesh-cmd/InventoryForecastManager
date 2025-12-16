import java.util.List;

/**
 
 * Formula: slope = Σ(month × sales) / Σ(month²)
 */
public class LinearTrendForecaster extends SalesAnalyzer implements Forecaster {
    
    private static final int MIN_DATA_POINTS = 2;
    
    @Override
    public double forecast(List<Sales> salesHistory, int forecastPeriod) throws InsufficientDataException {
        if (salesHistory == null || salesHistory.size() < MIN_DATA_POINTS) {
            throw new InsufficientDataException(
                "Need at least " + MIN_DATA_POINTS + " data points for forecasting. Found: " + 
                (salesHistory == null ? 0 : salesHistory.size())
            );
        }
        
        // Calculate slope using linear trend formula
        double slope = calculateSlope(salesHistory);
        
        // Calculate intercept (average sales - slope * average month)
        double avgSales = calculateAverage(salesHistory);
        double avgMonth = calculateAverageMonth(salesHistory);
        double intercept = avgSales - (slope * avgMonth);
        
        // Predict future sales: y = intercept + slope * forecastPeriod
        double forecast = intercept + (slope * forecastPeriod);
        
        // Ensure forecast is not negative
        return Math.max(0, forecast);
    }
    
    /**
     * Calculate slope using formula: Σ(month × sales) / Σ(month²)
     */
    private double calculateSlope(List<Sales> salesHistory) {
        double sumMonthSales = 0;
        double sumMonthSquared = 0;
        double avgMonth = calculateAverageMonth(salesHistory);
        double avgSales = calculateAverage(salesHistory);
        
        for (Sales sale : salesHistory) {
            double monthDiff = sale.getMonth() - avgMonth;
            double salesDiff = sale.getQuantity() - avgSales;
            sumMonthSales += monthDiff * salesDiff;
            sumMonthSquared += monthDiff * monthDiff;
        }
        
        if (sumMonthSquared == 0) {
            return 0;
        }
        
        return sumMonthSales / sumMonthSquared;
    }
    
    /**
     * Calculate average month from sales history
     */
    private double calculateAverageMonth(List<Sales> salesHistory) {
        int total = 0;
        for (Sales sale : salesHistory) {
            total += sale.getMonth();
        }
        return (double) total / salesHistory.size();
    }
    
    @Override
    public String getMethodName() {
        return "Linear Trend Forecasting";
    }
    
    @Override
    public double analyze(List<Sales> salesHistory) {
        return calculateAverage(salesHistory);
    }
}
