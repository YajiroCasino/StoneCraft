package Main;

public class Purchase {

    private CustomerAccount customerName;
    private Product product;
    private int quantity;
    private float price;
    private String purchaseDate;


    public Purchase(CustomerAccount customerName, Product product, int quantity, float price, String purchaseDate) {
        this.customerName = customerName;
        this.product = product;
        this.quantity = quantity;
        this.price = price;
        this.purchaseDate = purchaseDate;
    }

    public CustomerAccount getCustomerName() {
        return customerName;
    }

    public void setCustomerName(CustomerAccount customerName) {
        this.customerName = customerName;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public float getPrice() {
        return price;
    }

    public void setPrice(float price) {
        this.price = price;
    }
    public String getPurchaseDate(){
        return purchaseDate;
    }

    public void setPurchaseDate(String purchaseDate){
        this.purchaseDate = purchaseDate;
    }
}