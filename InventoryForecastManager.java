import java.io.*;
import java.util.*;

public class InventoryForecastManager {

    private static final String SALES_HISTORY_FILE = "sales_history.csv";
    private static final String FORECAST_FILE = "forecast.csv";
    private static final int DEFAULT_THRESHOLD = 50;

    private Map<Product, List<Sales>> salesByProduct;
    private Forecaster forecaster;
    private int threshold;

    public InventoryForecastManager() {
        this.salesByProduct = new HashMap<>();
        this.forecaster = new LinearTrendForecaster();
        this.threshold = DEFAULT_THRESHOLD;
    }

    public void readSalesHistory(String filename) throws IOException {
        salesByProduct.clear();

        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            boolean isHeader = true;

            while ((line = br.readLine()) != null) {
                if (isHeader) {
                    isHeader = false;
                    continue; // Skip header
                }

                String[] parts = line.split(",");
                if (parts.length >= 5) {
                    String itemId = parts[0].trim();
                    String itemName = parts[1].trim();
                    String category = parts[2].trim();
                    int month = Integer.parseInt(parts[3].trim());
                    int quantity = Integer.parseInt(parts[4].trim());
                    double revenue = parts.length > 5 ? Double.parseDouble(parts[5].trim()) : 0.0;

                    Product product = new Product(itemId, itemName, category);
                    Sales sale = new Sales(product, month, quantity, revenue);

                    salesByProduct.computeIfAbsent(product, k -> new ArrayList<>()).add(sale);
                }
            }
        }

        System.out.println("Loaded sales history for " + salesByProduct.size() + " products.");
    }

    public Map<Product, Double> generateForecasts(int forecastPeriod) {
        Map<Product, Double> forecasts = new HashMap<>();

        salesByProduct.entrySet().stream()
                .forEach(entry -> {
                    Product product = entry.getKey();
                    List<Sales> history = entry.getValue();

                    try {
                        double forecastValue = forecaster.forecast(history, forecastPeriod);
                        forecasts.put(product, forecastValue);

                        // Alert if forecast is below threshold
                        if (forecastValue < threshold) {
                            System.out.println("⚠ ALERT: Low forecast for " + product.getItemName() +
                                    " - Forecasted: " + String.format("%.2f", forecastValue) +
                                    " (Threshold: " + threshold + ")");
                        }
                    } catch (InsufficientDataException e) {
                        System.out.println("⚠ Warning: " + e.getMessage() + " for product: " + product.getItemName());
                    }
                });

        return forecasts;
    }

    /**
     * Write forecasts to CSV file
     */
    public void writeForecast(Map<Product, Double> forecasts, String filename, int forecastPeriod) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            // Write header
            pw.println("ItemID,ItemName,Category,ForecastMonth,ForecastedQuantity,Method");

            // Write forecast data
            forecasts.entrySet().stream()
                    .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                    .forEach(entry -> {
                        Product product = entry.getKey();
                        double forecast = entry.getValue();

                        pw.println(String.format("%s,%s,%s,%d,%.2f,%s",
                                product.getItemId(),
                                product.getItemName(),
                                product.getCategory(),
                                forecastPeriod,
                                forecast,
                                forecaster.getMethodName()));
                    });

            // Write summary section
            pw.println();
            pw.println("========== FORECAST SUMMARY ==========");
            pw.println("Total Products," + forecasts.size());

            double totalForecast = forecasts.values().stream()
                    .mapToDouble(Double::doubleValue)
                    .sum();
            pw.println("Total Forecasted Quantity," + Math.round(totalForecast));

            long lowStockCount = forecasts.values().stream()
                    .filter(f -> f < threshold)
                    .count();
            pw.println("Products Below Threshold," + lowStockCount);
            pw.println("Alert Threshold," + threshold);
            pw.println("======================================");
        }

        System.out.println("Forecast written to " + filename);
    }

    /**
     * Display forecast summary
     */
    public void displaySummary(Map<Product, Double> forecasts) {
        System.out.println("\n========== FORECAST SUMMARY ==========");
        System.out.println("Total Products: " + forecasts.size());

        double totalForecast = forecasts.values().stream()
                .mapToDouble(Double::doubleValue)
                .sum();
        System.out.println("Total Forecasted Quantity: " + Math.round(totalForecast));

        long lowStockCount = forecasts.values().stream()
                .filter(f -> f < threshold)
                .count();
        System.out.println("Products Below Threshold: " + lowStockCount);

        System.out.println("======================================\n");
    }

    public void setThreshold(int threshold) {
        this.threshold = threshold;
    }

    /**
     * Search for a specific item and display its forecast
     * 
     * @param forecasts      Map of product forecasts
     * @param itemName       Name of the item to search (case-insensitive)
     * @param forecastPeriod The forecast period
     */
    public void searchAndDisplayItem(Map<Product, Double> forecasts, String itemName, int forecastPeriod) {
        System.out.println("\n========== ITEM FORECAST SEARCH ==========");
        System.out.println("Searching for: " + itemName);
        System.out.println("==========================================\n");

        boolean found = false;

        for (Map.Entry<Product, Double> entry : forecasts.entrySet()) {
            Product product = entry.getKey();

            // Case-insensitive comparison
            if (product.getItemName().equalsIgnoreCase(itemName.trim())) {
                found = true;
                double forecast = entry.getValue();

                System.out.println("✓ Item Found!");
                System.out.println("------------------------------------------");
                System.out.println("Item ID       : " + product.getItemId());
                System.out.println("Item Name     : " + product.getItemName());
                System.out.println("Category      : " + product.getCategory());
                System.out.println("Forecast Month: " + forecastPeriod);
                System.out.println("Forecasted Qty: " + String.format("%.2f", forecast));
                System.out.println("Method Used   : " + forecaster.getMethodName());
                System.out.println("------------------------------------------");

                // Check threshold and display alert
                if (forecast < threshold) {
                    System.out.println("⚠ ALERT: Low forecast for " + product.getItemName());
                    System.out.println("   Forecasted: " + String.format("%.2f", forecast));
                    System.out.println("   Threshold : " + threshold);
                    System.out.println("   Status    : BELOW THRESHOLD - Consider restocking!");
                } else {
                    System.out.println("✓ Status: Above threshold (" + threshold + ")");
                    System.out.println("   Inventory level is healthy.");
                }
                System.out.println("==========================================\n");
                break;
            }
        }

        if (!found) {
            System.out.println("✗ Item not found: \"" + itemName + "\"");
            System.out.println("Available items:");
            forecasts.keySet().stream()
                    .map(Product::getItemName)
                    .sorted()
                    .forEach(name -> System.out.println("  - " + name));
            System.out.println("==========================================\n");
        }
    }
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        InventoryForecastManager manager = new InventoryForecastManager();

        try {
            System.out.println("========================================");
            System.out.println("   INVENTORY FORECAST MANAGER");
            System.out.println("========================================\n");

            // Read sales history
            System.out.println("Reading sales history from " + SALES_HISTORY_FILE + "...");
            manager.readSalesHistory(SALES_HISTORY_FILE);

            // Get forecast period from user
            System.out.print("\nEnter forecast period (month number): ");
            int forecastPeriod = scanner.nextInt();

            // Optional: Set custom threshold
            System.out.print("Enter alert threshold (default " + DEFAULT_THRESHOLD + "): ");
            scanner.nextLine(); // consu1me newline
            String thresholdInput = scanner.nextLine().trim();
            if (!thresholdInput.isEmpty()) {
                manager.setThreshold(Integer.parseInt(thresholdInput));
            }

            System.out.println("\nGenerating forecasts using " + manager.forecaster.getMethodName() + "...\n");

            // Generate forecasts
            Map<Product, Double> forecasts = manager.generateForecasts(forecastPeriod);

            // Display summary
            manager.displaySummary(forecasts);

            // Write to file
            manager.writeForecast(forecasts, FORECAST_FILE, forecastPeriod);

            System.out.println("✓ Forecast generation completed successfully!");

            // Optional: Search for specific item
            System.out.print("\nDo you want to search for a specific item? (yes/no): ");
            String searchChoice = scanner.nextLine().trim().toLowerCase();

            if (searchChoice.equals("yes") || searchChoice.equals("y")) {
                boolean continueSearch = true;

                while (continueSearch) {
                    System.out.print("\nEnter item name to search (case-insensitive): ");
                    String itemName = scanner.nextLine().trim();

                    if (!itemName.isEmpty()) {
                        manager.searchAndDisplayItem(forecasts, itemName, forecastPeriod);
                    } else {
                        System.out.println("⚠ Item name cannot be empty.");
                    }

                    System.out.print("Search for another item? (yes/no): ");
                    String continueChoice = scanner.nextLine().trim().toLowerCase();
                    continueSearch = continueChoice.equals("yes") || continueChoice.equals("y");
                }
            }

            System.out.println("\n✓ Program completed. Thank you for using Inventory Forecast Manager!");

        } catch (IOException e) {
            System.err.println("Error reading/writing files: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }
}
