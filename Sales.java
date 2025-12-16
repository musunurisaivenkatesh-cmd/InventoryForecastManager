/**
 * Represents a sales record for a product in a specific month
 */
public class Sales {
    private Product product;
    private int month;
    private int quantity;
    private double revenue;
    
    public Sales(Product product, int month, int quantity, double revenue) {
        this.product = product;
        this.month = month;
        this.quantity = quantity;
        this.revenue = revenue;
    }
    
    public Product getProduct() {
        return product;
    }
    
    public void setProduct(Product product) {
        this.product = product;
    }
    
    public int getMonth() {
        return month;
    }
    
    public void setMonth(int month) {
        this.month = month;
    }
    
    public int getQuantity() {
        return quantity;
    }
    
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
    
    public double getRevenue() {
        return revenue;
    }
    
    public void setRevenue(double revenue) {
        this.revenue = revenue;
    }
    
    @Override
    public String toString() {
        return "Sales{" +
                "product=" + product.getItemName() +
                ", month=" + month +
                ", quantity=" + quantity +
                ", revenue=" + revenue +
                '}';
    }
}
