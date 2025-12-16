import java.util.List;

/**
 * Interface for different forecasting strategies
 */
public interface Forecaster {
    
    /**
     * Forecast future sales quantity for a product
     * @param salesHistory Historical sales data
     * @param forecastPeriod Number of periods to forecast ahead
     * @return Forecasted quantity
     * @throws InsufficientDataException if there's not enough data
     */
    double forecast(List<Sales> salesHistory, int forecastPeriod) throws InsufficientDataException;
    
    /**
     * Get the name of the forecasting method
     * @return Method name
     */
    String getMethodName();
}
