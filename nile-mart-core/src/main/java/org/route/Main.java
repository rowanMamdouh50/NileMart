package org.route;

import org.route.cart.CartRegistry;
import org.route.cart.ShoppingCart;
import org.route.checkout.CheckoutService;
import org.route.common.StoreException;
import org.route.config.AppConfig;
import org.route.console.StoreConsole;
import org.route.model.Cart;
import org.route.model.Customer;
import org.route.route.ShippingQuoteService;
import org.route.route.WebServer;
import org.route.service.ProductService;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;

@Configuration

@ComponentScan
public class Main {
    public static void main(String[] args) {
//
//        try (var context =
//                     new AnnotationConfigApplicationContext(AppConfig.class)) {
//
//            ProductService service = context.getBean(ProductService.class);
//
//            System.out.println(service.getPrice("ACC-CHG-20W", 2));
//            System.out.println(service.groupByCategory().keySet());
//            System.out.println(service.search(p -> p.getStockQuantity() == 0));
//
//            System.out.println(Arrays.toString(
//                    context.getBeanDefinitionNames()
        //   ));

//        System.out.println(Zone.REMOTE.governorates());
//        System.out.println("Count: " + Zone.REMOTE.governorates().size());
//        for (Zone z : Zone.values()) {
//            System.out.println(z + " " + z.governorates().size());
//        }
        //    new AnnotationConfigApplicationContext(AppConfig.class);

//        ShippingQuoteService shipping =
//                context.getBean(ShippingQuoteService.class);
//        System.out.println(shipping.quote(Governorate.CAIRO, new BigDecimal("5000.00")));      // 0.00
//        System.out.println(shipping.quote(Governorate.CAIRO, new BigDecimal("4999.99")));      // 50.00
//        System.out.println(shipping.quote(Governorate.MATROUH, new BigDecimal("999999.00")));  // 120.00
//    }
//        List<NotificationSender> senders = context.getBeansOfType(NotificationSender.class)
//                .values().stream().toList();
//
//        senders.forEach(s -> s.send(new Customer("Mona Adel", "01012345678", "mona@example.com"), "Hello"));
//        senders.forEach(s -> s.send(new Customer("Omar", "01112345678", " "), "Hello"));
//
//
//        String[][] tests = {
//                {"BTY-SUN-50", "1"},    // Sun Cream SPF50 is out of stock.
//                {"HOM-PAN-28", "4"},    // Only 3 available for Non-stick Frying Pan 28cm.
//                {"ACC-CHG-20W", "0"},   // The quantity must be at least 1.
//                {"ACC-CHG-20W", "9"},   // 2 already in cart + 9 = 11: You can add at most 10 of Fast Charger 20W.
//                {"XXX", "1"}            // Product XXX was not found.
//        };
//        for (String[] t : tests) {
//            try {
//                Cart.addItem(t[0], Integer.parseInt(t[1]));
//            } catch (StoreException e) {
//                System.out.println(e.getMessage());
//            }
//        }
//        System.out.println(context.getBean(ProductService.class) == context.getBean(ProductService.class)); // true
//        System.out.println(context.getBean(ShoppingCart.class) == context.getBean(ShoppingCart.class));     // false
//
//        var cart = context.getBean(ShoppingCart.class);
//        cart.open(1, new Customer("Mona Adel", "01012345678", "mona@example.com"));
//        cart.addItem("ACC-CHG-20W", 2);
//        cart.addItem("FSH-GAL-001", 1);
//        System.out.println(cart.subtotal());   // 2200.00
//    }
//        ProductService products = context.getBean(ProductService.class);
//        ShippingQuoteService shipping = context.getBean(ShippingQuoteService.class);
//
//        Customer mona = new Customer("Mona Adel", "01012345678", "mona@example.com");
//        Customer omar = new Customer("Omar Samy", "01112345678", null);
//
//        ShoppingCart cart1 = context.getBean(ShoppingCart.class);
//        cart1.open(1, mona);
//        ShoppingCart cart2 = context.getBean(ShoppingCart.class);
//        cart2.open(2, omar);



            var context = new AnnotationConfigWebApplicationContext();
            context.register(AppConfig.class);
            try (context; WebServer server = new WebServer(context, 8080)) {
                server.start();
                new StoreConsole(context.getBean(CartRegistry.class),
                        context.getBean(ProductService.class),
                        context.getBean(CheckoutService.class)).run();

        }
        }   // closing the context runs @PreDestroy: end-of-day summary and Catalog closed.



    }


