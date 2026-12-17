package org.route.checkout;


import lombok.RequiredArgsConstructor;

import org.route.common.Money;
import org.route.model.OrderLine;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import org.route.cart.CartView;
import org.route.cart.LineView;
import org.route.cart.ShoppingCart;
import org.route.common.Money;
import org.route.common.OutOfStockException;
import org.route.common.StoreException;
import org.route.model.*;
import org.route.notification.NotificationSender;
import org.route.service.ProductService;
import org.route.route.ShippingQuoteService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CheckoutService {

    private final ProductService productService;
    private final ShippingQuoteService shippingQuoteService;
    private final TaxCalculator taxCalculator;
    private final OrderRegistry orderRegistry;
    private final List<NotificationSender> senders;

    public Quote quote(ShoppingCart cart, Governorate governorate) {
        if (cart.isEmpty()) {
            throw new StoreException("The cart is empty, so there is nothing to check out.");  // ORD-02
        }
        BigDecimal subtotal = cart.subtotal();
        BigDecimal vat = taxCalculator.vat(subtotal);
        BigDecimal shipping = shippingQuoteService.quote(governorate, subtotal);
        BigDecimal total = Money.scale(subtotal.add(vat).add(shipping));
        return new Quote(subtotal, vat, shipping, total);
    }

    // synchronized: two customers may check out at the same moment
    public synchronized Order placeOrder(ShoppingCart cart, Governorate governorate) {
        if (cart.isEmpty()) {                                                   // 1 ORD-02
            throw new StoreException("The cart is empty, so there is nothing to check out.");
        }
        CartView view = cart.view();
        for (LineView line : view.lines()) {                                    // 2 ORD-03
            Product p = productService.findBySku(line.sku());
            if (line.quantity() > p.getStockQuantity()) {
                throw new OutOfStockException("Only " + p.getStockQuantity()
                        + " available for " + p.getName() + ".");
            }
        }
        Quote quote = quote(cart, governorate);                                 // 3
        view.lines().forEach(l -> productService.reduceStock(l.sku(), l.quantity())); // 4 ORD-06
        List<OrderLine> orderLines = view.lines().stream()
                .map(l -> new OrderLine(l.sku(), l.name(), l.quantity(), l.linePrice()))
                .toList();
        Order order = new Order(orderRegistry.nextNumber(), cart.getCustomer(), governorate,
                orderLines, quote.subtotal(), quote.vat(), quote.shippingFee(), quote.total());
        orderRegistry.save(order);                                              // 5 GEN-07

        String message = "Order " + order.orderNumber() + " confirmed. Total "
                + Money.format(order.total()) + " EGP";
        senders.forEach(s -> s.send(order.customer(), message));                // 6 NOT-04

        cart.clear();                                                           // 7
        return order;
    }
}
