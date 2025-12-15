package ECOMMERCE_APP;
import java.util.*;
import java.io.*;

public class ECommerceApp {
    // === ALL DATA ===
    private static Map<String, Item> products = new HashMap<>();
    private static Map<String, Coupon> coupons = new HashMap<>();
    private static List<OrderItem> cart = new ArrayList<>();

    // === MAIN PROGRAM ===
    public static void main(String[] args) {
        System.out.println("🚀 Starting E-Commerce System...");
        loadData();
        runMenu();
    }

    // === LOAD CSV FILES (SKIP HEADERS) ===
    private static void loadData() {
        loadProducts();
        loadCoupons();
        System.out.println("✅ Data loaded! " + products.size() + " products, " + coupons.size() + " coupons");
    }

    private static void loadProducts() {
        try (BufferedReader br = new BufferedReader(new FileReader("products.csv"))) {
            br.readLine();  // Skip header
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                Item item = new Item(data[0], data[1], Double.parseDouble(data[2]), Integer.parseInt(data[3]), data[4]);
                products.put(item.getItemId(), item);
            }
        } catch (IOException e) {
            System.out.println("❌ products.csv not found! Create it first.");
        }
    }

    private static void loadCoupons() {
        try (BufferedReader br = new BufferedReader(new FileReader("coupons.csv"))) {
            br.readLine();  // Skip header
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                coupons.put(data[0], new Coupon(data[0], data[1], Double.parseDouble(data[2])));
            }
        } catch (IOException e) {
            System.out.println("❌ coupons.csv not found! Create it first.");
        }
    }

    // === DATA CLASSES ===
    static class Item {
        String itemId, name, category;
        double price;
        int stock;
        Item(String id, String n, double p, int s, String c) {
            itemId=id; name=n; price=p; stock=s; category=c;
        }
        public String getItemId() { return itemId; }
        public String getName() { return name; }
        public double getPrice() { return price; }
        public int getStock() { return stock; }
    }

    static class Coupon {
        String code, type;
        double value;
        Coupon(String c, String t, double v) { code=c; type=t; value=v; }
    }

    static class OrderItem {
        Item item;
        int qty;
        OrderItem(Item i, int q)
        {
            item=i;
            qty=q;
        }
        double getSubtotal()
        {
            return item.price * qty;
        }
    }

    // === BUSINESS LOGIC ===
    private static double calculateDiscount(double subtotal, String couponCode) {
        Coupon coupon = coupons.get(couponCode);
        if (coupon == null) return 0;
        if (coupon.type.equals("PERCENT")) return subtotal * coupon.value / 100;
        return Math.min(coupon.value, subtotal);
    }

    private static double calculateTax(double amount) {
        return amount * 0.18;  // 18% GST
    }

    // === MAIN MENU ===
    private static void runMenu() {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n" + "=".repeat(30));
            System.out.println("       E-COMMERCE SYSTEM");
            System.out.println("=".repeat(30));
            System.out.println("1. View Products");
            System.out.println("2. Add to Cart");
            System.out.println("3. View Cart (" + cart.size() + ")");
            System.out.println("4. Checkout");
            System.out.println("5. Exit");
            System.out.print("Enter choice: ");

            int choice;
            try {
                choice = sc.nextInt();
                sc.nextLine();
            } catch (InputMismatchException e) {
                System.out.println("❌ Enter a number 1-5!");
                sc.nextLine();
                continue;
            }

            switch(choice) {
                case 1: showProducts(); break;
                case 2: addToCart(sc); break;
                case 3: showCart(); break;
                case 4: checkout(sc); break;
                case 5:
                    System.out.println("👋 Thank you for shopping!");
                    sc.close();
                    return;
                default: System.out.println("❌ Invalid choice! Enter 1-5");
            }
        }
    }

    private static void showProducts() {
        System.out.println("\n📦 PRODUCTS (" + products.size() + ")");
        System.out.println("-".repeat(50));
        for (Item item : products.values()) {
            System.out.printf("[%s] %-25s ₹%8.2f | Stock: %3d | %s%n",
                    item.itemId, item.name, item.price, item.stock, item.category);
        }
        System.out.println();
    }

    private static void addToCart(Scanner sc) {
        showProducts();
        System.out.print("\nEnter itemId (e.g. P001): ");
        String id = sc.nextLine().trim().toUpperCase();

        Item item = products.get(id);
        if (item == null) {
            System.out.println("❌ Product '" + id + "' not found!");
            return;
        }

        System.out.print("Enter quantity: ");
        int qty;
        try {
            qty = sc.nextInt();
            sc.nextLine();
        } catch (InputMismatchException e) {
            System.out.println("❌ Enter valid number!");
            sc.nextLine();
            return;
        }

        if (qty <= 0) {
            System.out.println("❌ Quantity must be > 0!");
            return;
        }

        if (qty > item.stock) {
            System.out.println("❌ Only " + item.stock + " available!");
            return;
        }

        cart.add(new OrderItem(item, qty));
        System.out.println("✅ " + qty + "x " + item.name + " added to cart!");
    }

    private static void showCart() {
        if (cart.isEmpty()) {
            System.out.println("\n🛒 Cart is empty!");
            return;
        }

        System.out.println("\n🛒 CART (" + cart.size() + " items)");
        System.out.println("-".repeat(50));
        double subtotal = 0;
        for (OrderItem oi : cart) {
            System.out.printf("%-25s x%-3d = ₹%8.2f%n",
                    oi.item.name, oi.qty, oi.getSubtotal());
            subtotal += oi.getSubtotal();
        }
        System.out.println("-".repeat(50));
        System.out.printf("SUBTOTAL: ₹%10.2f%n", subtotal);
        System.out.println();
    }

    private static void checkout(Scanner sc) {
        if (cart.isEmpty()) {
            System.out.println("❌ Cart is empty! Add items first.");
            return;
        }

        double subtotal = cart.stream().mapToDouble(oi -> oi.getSubtotal()).sum();
        System.out.println("\n💳 CHECKOUT");
        System.out.println("-".repeat(30));
        System.out.printf("Subtotal: ₹%10.2f%n", subtotal);

        System.out.print("Enter coupon code (or Enter to skip): ");
        String couponCode = sc.nextLine().trim().toUpperCase();
        double discount = calculateDiscount(subtotal, couponCode);

        double taxable = subtotal - discount;
        double tax = calculateTax(taxable);
        double total = taxable + tax;

        System.out.println("-".repeat(30));
        System.out.printf("Discount (%s): -₹%9.2f%n", couponCode.isEmpty() ? "None" : couponCode, discount);
        System.out.printf("Taxable:     ₹%10.2f%n", taxable);
        System.out.printf("GST (18%%):  +₹%10.2f%n", tax);
        System.out.println("-".repeat(30));
        System.out.printf("TOTAL:       ₹%10.2f%n", total);

        System.out.print("Confirm order? (y/n): ");
        String confirm = sc.nextLine().trim().toLowerCase();
        if (confirm.equals("y")) {
            generateInvoice(total, subtotal, discount, tax);
            cart.clear();
            System.out.println("✅ Order confirmed! Check invoice file.");
        } else {
            System.out.println("❌ Order cancelled.");
        }
    }

    private static void generateInvoice(double total, double subtotal, double discount, double tax) {
        try (PrintWriter pw = new PrintWriter(new FileWriter("invoice_" + System.currentTimeMillis() + ".txt"))) {
            pw.println("=".repeat(40));
            pw.println("        E-COMMERCE INVOICE");
            pw.println("=".repeat(40));
            pw.println("Order ID: #" + System.currentTimeMillis());
            pw.println("Date: " + new Date());
            pw.println();

            double itemTotal = 0;
            for (OrderItem oi : cart) {
                pw.printf("%-25s x%-3d = ₹%8.2f%n", oi.item.name, oi.qty, oi.getSubtotal());
                itemTotal += oi.getSubtotal();
            }

            pw.println("-".repeat(40));
            pw.printf("Subtotal:     ₹%10.2f%n", subtotal);
            pw.printf("Discount:     -₹%10.2f%n", discount);
            pw.printf("GST (18%%):   +₹%10.2f%n", tax);
            pw.println("-".repeat(40));
            pw.printf("TOTAL:        ₹%10.2f%n", total);
            pw.println();
            pw.println("Thank you for shopping with us!");
            pw.println("=".repeat(40));

            System.out.println("📄 Invoice saved: invoice_" + System.currentTimeMillis() + ".txt");
        } catch (IOException e) {
            System.out.println("❌ Failed to save invoice!");
        }
    }
}