package org.route.notification;

import org.route.model.Customer;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class SmsNotificationSender extends AbstractNotificationSender{
    protected String channel() { return "SMS"; }
    protected String address(Customer c) { return c.phone(); }

}
