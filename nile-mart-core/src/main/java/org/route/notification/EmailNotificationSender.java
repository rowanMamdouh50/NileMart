package org.route.notification;

import org.route.model.Customer;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(2)
public class EmailNotificationSender extends AbstractNotificationSender{
    protected String channel() { return "EMAIL"; }
    protected String address(Customer c) { return c.email(); }
    @Override
    public boolean supports(Customer c) { return c.email() != null; }
}
