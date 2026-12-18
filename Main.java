import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final Store store = new Store();

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            showMenu();
            String choiceText = readLine("Choose an option: ");
            try {
                int choice = Integer.parseInt(choiceText.trim());
                switch (choice) {
                    case 1: viewProducts(); break;
                    case 2: createOrder(); break;
                    case 3: addProduct(); break;
                    case 4: removeProduct(); break;
                    case 5: viewOrder(); break;
                    case 6: payOrder(); break;
                    case 7: shipOrder(); break;
                    case 8: deliverOrder(); break;
                    case 9: cancelOrder(); break;
                    case 10: viewAllOrders(); break;
                    case 0:
                        System.out.println("Goodbye!");
                        running = false;
                        break;
                    default:
                        System.out.println("Error: Invalid option. Please choose a number from the menu.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid number.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
            System.out.println();
        }
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    private static int readInt(String prompt) {
        try {
            return Integer.parseInt(readLine(prompt).trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please enter a valid number.");
        }
    }

    private static double readDouble(String prompt) {
        try {
            return Double.parseDouble(readLine(prompt).trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please enter a valid number.");
        }
    }

    private static void showMenu() {
        System.out.println("===== ShopEase Order Manager =====");
        System.out.println("1. View products");
        System.out.println("2. Create new order");
        System.out.println("3. Add product to order");
        System.out.println("4. Remove product from order");
        System.out.println("5. View order details");
        System.out.println("6. Pay for order");
        System.out.println("7. Ship order");
        System.out.println("8. Mark order as delivered");
        System.out.println("9. Cancel order");
        System.out.println("10. View all orders");
        System.out.println("0. Exit");
    }

    private static void viewProducts() {
        System.out.println("--- Product Catalog ---");
        System.out.printf("%-5s %-22s %-10s %s%n", "ID", "Name", "Price", "Pricing");
        for (Product p : store.getCatalog())
            System.out.printf("%-5s %-22s %-10s %s%n", p.getId(), p.getName(),
                    money(p.getBasePrice()), p.getPricingNote());
    }

    private static void createOrder() {
        String name = readLine("Customer name: ");
        Order order = store.createOrder(name);
        System.out.println("Order " + order.getOrderId() + " created for " +
                order.getCustomerName() + ". Status: " + order.getStatus());
    }

    private static void addProduct() {
        Order order = store.findOrder(readLine("Order ID: "));
        Product product = store.findProduct(readLine("Product ID: "));
        int quantity = readInt("Quantity: ");
        OrderItem item = order.addItem(product, quantity);
        System.out.println("Added " + quantity + " x " + product.getName() + " to " +
                order.getOrderId() + ". Now: quantity " + item.getQuantity() +
                ", line total " + money(item.getTotal()));
    }

    private static void removeProduct() {
        Order order = store.findOrder(readLine("Order ID: "));
        String productId = readLine("Product ID: ");
        order.removeItem(productId);
        System.out.println("Removed " + productId + " from " + order.getOrderId() +
                ". New total: " + money(order.calculateTotal()));
    }

    private static void viewOrder() {
        Order order = store.findOrder(readLine("Order ID: "));
        System.out.println("----------------------------------------------");
        System.out.println("Order: " + order.getOrderId() + "    Customer: " + order.getCustomerName());
        System.out.println("Status: " + order.getStatus() + " (" + order.getStatus().getLabel() + ")");
        System.out.printf("%-4s %-22s %-6s %s%n", "#", "Product", "Qty", "Line Total");
        List<OrderItem> items = order.getItems();
        if (items.isEmpty()) System.out.println("(no items yet)");
        for (int i = 0; i < items.size(); i++) {
            OrderItem item = items.get(i);
            System.out.printf("%-4d %-22s %-6d %s%n", i + 1, item.getProduct().getName(),
                    item.getQuantity(), money(item.getTotal()));
        }
        System.out.println("Order Total: " + money(order.calculateTotal()));
        if (!order.getPaymentMethodName().isEmpty()) {
            System.out.println("Paid with: " + order.getPaymentMethodName());
            System.out.println("Fee: " + money(order.getPaymentFee()) +
                    " | Amount charged: " + money(order.getAmountPaid()));
        }
        System.out.println("----------------------------------------------");
    }

    private static void payOrder() {
        Order order = store.findOrder(readLine("Order ID: "));
        System.out.println("Order total: " + money(order.calculateTotal()));
        System.out.println("Payment method: 1. Cash on Delivery 2. Card 3. Wallet");
        int choice = readInt("Choose method: ");
        PaymentMethod method;
        switch (choice) {
            case 1:
                method = new CashOnDelivery();
                break;
            case 2:
                String holder = readLine("Card holder name: ");
                String number = readLine("Card number: ");
                double limit = readDouble("Available limit: ");
                method = new CardPayment(holder, number, limit);
                break;
            case 3:
                String phone = readLine("Phone number: ");
                double balance = readDouble("Balance: ");
                method = new WalletPayment(phone, balance);
                break;
            default:
                throw new IllegalArgumentException("Invalid payment method choice.");
        }

        double total = order.calculateTotal();
        double fee = method.calculateFee(total);
        if (order.pay(method)) {
            System.out.println("Payment successful with " + method.getName() + ".");
            System.out.println("Order total: " + money(total) + " | Fee: " +
                    money(fee) + " | Amount charged: " + money(total + fee));
            System.out.println("Order " + order.getOrderId() + " is now PAID.");
        } else {
            System.out.println("Payment declined by " + method.getName() +
                    ". Order " + order.getOrderId() + " is still PENDING.");
        }
    }

    private static void shipOrder() {
        Order order = store.findOrder(readLine("Order ID: "));
        order.ship();
        System.out.println("Order " + order.getOrderId() + " is now SHIPPED.");
    }

    private static void deliverOrder() {
        Order order = store.findOrder(readLine("Order ID: "));
        order.deliver();
        System.out.println("Order " + order.getOrderId() + " is now DELIVERED.");
    }

    private static void cancelOrder() {
        Order order = store.findOrder(readLine("Order ID: "));
        double refund = order.cancel();
        System.out.println("Order " + order.getOrderId() + " is now CANCELLED.");
        if (refund > 0)
            System.out.println("Refund: " + money(refund) + " (the payment fee of " +
                    money(order.getPaymentFee()) + " is not refunded)");
        else
            System.out.println("No refund is needed.");
    }

    private static void viewAllOrders() {
        List<Order> orders = store.getAllOrders();
        if (orders.isEmpty()) {
            System.out.println("No orders yet.");
            return;
        }
        System.out.println("--- All Orders ---");
        System.out.printf("%-12s %-20s %-7s %-12s %s%n",
                "Order ID", "Customer", "Lines", "Total", "Status");
        for (Order order : orders)
            System.out.printf("%-12s %-20s %-7d %-12s %s%n",
                    order.getOrderId(), order.getCustomerName(), order.getItems().size(),
                    money(order.calculateTotal()), order.getStatus());
    }

    private static String money(double amount) {
        return String.format("%.2f", amount);
    }
}
