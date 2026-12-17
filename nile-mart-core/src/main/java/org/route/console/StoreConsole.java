package org.route.console;
import org.route.cart.CartRegistry;
import org.route.cart.ShoppingCart;
import org.route.checkout.CheckoutService;
import org.route.common.*;
import org.route.model.*;
import org.route.service.ProductService;

import java.util.*;


public class StoreConsole {
    private final ProductService productService;
    private final CheckoutService checkoutService;
    private final CartRegistry cartRegistry;
   // private final Supplier<ShoppingCart> newCart;      // asks the container for a fresh prototype
    // LinkedHashMap would also do; TreeMap keeps carts sorted by number
    private final Map<Integer, ShoppingCart> carts = new TreeMap<>();
    private final Scanner in = new Scanner(System.in);
    private int nextNumber = 1;

    public StoreConsole(CartRegistry cartRegistry, ProductService productService,
                        CheckoutService checkoutService) {
        this.productService = productService;
        this.checkoutService = checkoutService;
        this.cartRegistry = cartRegistry;
    }

    public void run() {
        while (true) {
            System.out.println("""
                    ========== NILEMART ==========
                    1. Show products
                    2. Create a cart
                    3. Add a product to a cart
                    4. Show a cart
                    5. Check out a cart
                    0. Exit""");
            String choice = in.nextLine().trim();
            if (choice.equals("0")) return;
            try {
                switch (choice) {
                    case "1" -> showProducts();
                    case "2" -> createCart();
                    case "3" -> addProduct();
                    case "4" -> System.out.println(cart(askInt("Cart number: ")).view());
                    case "5" -> checkout();
                    default -> System.out.println("Please choose a number from the menu.");
                }
            } catch (StoreException | IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());   // a mistake never ends the program
            }
        }
    }

    private void showProducts() {
        productService.findAll().forEach(p -> System.out.println(
                p.getSku() + " | " + p.getName() + " | " + p.getCategory().getLabel()
                        + " | " + Money.format(p.getPrice()) + " EGP | stock " + p.getStockQuantity()));
    }

    private void createCart() {
        System.out.print("Full name: ");  String name = in.nextLine();
        System.out.print("Phone: ");      String phone = in.nextLine();
        System.out.print("Email (optional): ");  String email = in.nextLine();
        Customer customer = new Customer(name, phone, email);
      //  ShoppingCart cart = newCart.get();

        ShoppingCart cart = cartRegistry.open(new Customer(name, phone, email));
        cart.open(nextNumber, customer);
        System.out.println("Cart " + cart.getNumber() + " created for " + cart.getCustomer().fullName() + ".");
   }

    private void addProduct() {
        ShoppingCart cart = cart(askInt("Cart number: "));
        System.out.print("SKU: ");  String sku = in.nextLine().trim();
        int qty = askInt("Quantity: ");
        cart.addItem(sku, qty);
        System.out.println("Added " + qty + " x " + productService.findBySku(sku).getName()
                + " to cart " + cart.getNumber() + ".");
    }

    private void checkout() {
        ShoppingCart cart = cart(askInt("Cart number: "));
        System.out.print("Governorate (e.g. GIZA): ");
        Governorate g = Governorate.valueOf(in.nextLine().trim().toUpperCase());
        System.out.println(checkoutService.quote(cart, g));
        Order order = checkoutService.placeOrder(cart, g);
        System.out.println("Order " + order.orderNumber() + " placed.");
    }

    private ShoppingCart cart(int number) {
        return cartRegistry.get(number);
    }

    private int askInt(String prompt) {
        System.out.print(prompt);
        return Integer.parseInt(in.nextLine().trim());   // NumberFormatException is an IllegalArgumentException
    }

}
