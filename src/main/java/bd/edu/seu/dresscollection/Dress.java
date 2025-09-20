package bd.edu.seu.dresscollection;

public class Dress {
    // আগের সব ভ্যারিয়েবল ঠিক থাকবে
    private String name;
    private String type;
    private String size;
    private String color;
    private double price; // double ব্যবহার করা ভালো, কারণ Double.parseDouble ব্যবহার করা হচ্ছিলো
    private String details;
    private String date;
    private int quantity;
    private String discount;
    private String gender;
    private boolean checkBox;
    private String imagePath;

    // ডাটাবেজের প্রাইমারি কী (id) রাখার জন্য নতুন ভ্যারিয়েবল
    private int id;

    public Dress() {

    }

    // কনস্ট্রাক্টর আগের মতোই থাকবে, কারণ id ডাটাবেজ থেকে সেট হবে
    public Dress(String name, String type, String color, String gender, double price, String size, String discount, int quantity, String date, String details, boolean checkBox, String imagePath) {
        this.name = name;
        this.type = type;
        this.size = size;
        this.color = color;
        this.price = price;
        this.details = details;
        this.date = date;
        this.quantity = quantity;
        this.discount = discount;
        this.gender = gender;
        this.checkBox = checkBox;
        this.imagePath = imagePath;
    }

    // --- আগের সব Getter এবং Setter এখানে থাকবে ---

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getDiscount() {
        return discount;
    }

    public void setDiscount(String discount) {
        this.discount = discount;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public boolean isCheckBox() {
        return checkBox;
    }

    public void setCheckBox(boolean checkBox) {
        this.checkBox = checkBox;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    // --- নতুন যোগ করা Getter এবং Setter ---

    /**
     * ডাটাবেজ থেকে পাওয়া ইউনিক আইডি রিটার্ন করে।
     * @return a unique id for the dress
     */
    public int getId() {
        return id;
    }

    /**
     * ডাটাবেজ থেকে পড়ার সময় ড্রেসের আইডি সেট করার জন্য ব্যবহৃত হয়।
     * @param id the unique id for the dress
     */
    public void setId(int id) {
        this.id = id;
    }
}