# NileMart"
 

A small online shop that runs in the **console** and in the **browser**, built with plain Spring (no Spring Boot). Customers open carts, add products from a catalog, and check out. The shop adds VAT and shipping, reduces stock, saves an order with a number, and sends an SMS and an email.

The main idea of the project is **who creates the objects and who connects them**. The Spring container builds the whole object graph, and both front doors (console and web pages) use the same beans.

## Features

- Product catalog loaded from `products.csv`, grouped by category
- Standard and promotional pricing (switch by moving one `@Primary`)
- One shopping cart per customer (prototype-scoped beans)
- Zone-based shipping with free shipping above a threshold
- VAT calculation and totals using `BigDecimal` (2 decimals, `HALF_UP`)
- Stock checks when adding to a cart and again at checkout (all lines or none)
- Order numbers in the format `NM-YYYYMMDD-NNNNN`
- SMS and email confirmations (no email address means no email)
- Console menu and web pages sharing the same carts and orders
- End-of-day summary printed when the application closes

## Tech stack

| Area | Technology |
|---|---|
| Language | Java 17+ |
| Container | Spring Framework 6 (`spring-context`) |
| Web | Spring Web + Spring MVC (`DispatcherServlet`) |
| Views | Thymeleaf (`thymeleaf-spring6`) |
| Server | Embedded Tomcat, started from `main` |
| Boilerplate | Lombok (compile time only) |
| Build | Maven |

Not used: Spring Boot, databases, field injection (`@Autowired` on fields).

## Project structure

```
org.route
 |-- Main                  starts the container, the web server and the console
 |-- WebServer             starts Tomcat inside main (given)
 |-- config/               AppConfig, WebConfig (given)
 |-- common/               StoreException, NotFoundException, OutOfStockException, Money, Check
 |-- model/                Product, Category, Customer, Order, OrderLine, Zone, Governorate
 |-- repository/           Repository<T, ID>, ProductRepository, InMemoryProductRepository
 |-- pricing/              PricingService, StandardPricingService, PromotionalPricingService
 |-- service/              ProductService
 |-- shipping/             ShippingCalculator, Zone/FreeShippingCalculator, ShippingQuoteService
 |-- notification/         NotificationSender, AbstractNotificationSender, Sms/Email senders
 |-- cart/                 ShoppingCart, CartView, LineView, CartRegistry
 |-- checkout/             TaxCalculator, OrderRegistry, Quote, CheckoutService
 |-- controller/           Product-, Cart-, Checkout-, OrderController, GlobalExceptionHandler
 |-- controller/form/      NewCartForm, AddItemForm
 '-- console/              StoreConsole (a plain object, not a bean)

src/main/resources
 |-- application.properties
 |-- products.csv
 '-- templates/            Thymeleaf pages (given)
```

## How it works

1. `Main` creates one Spring web container from `AppConfig`.
2. `@ComponentScan` finds every `@Component`, `@Service`, `@Repository` and `@Controller` under `org.route`.
3. Spring injects dependencies through constructors, and the repository loads the catalog in a `@PostConstruct` method.
4. `WebServer` starts Tomcat and gives it the same container through the `DispatcherServlet`.
5. `StoreConsole` runs in the main thread and uses the same `CartRegistry`, `CheckoutService` and `ProductService` beans as the controllers. A cart created in one front door appears in the other.
6. On exit, closing the server and then the container runs the `@PreDestroy` methods (end-of-day summary and `Catalog closed.`).

### Spring ideas used

| Idea | Where |
|---|---|
| Component scanning and stereotypes | `AppConfig`, all services and repositories |
| `@Primary` and `@Qualifier` | pricing services, shipping calculators |
| `List` injection with `@Order` | `CheckoutService` and the notification senders |
| `@Value` and `@PropertySource` | VAT rate, threshold, maximum quantity, discount |
| Prototype scope | `ShoppingCart` |
| `ObjectProvider` | `CartRegistry` asks the container for a new cart each time |
| `@PostConstruct` / `@PreDestroy` | catalog loading, end-of-day summary |
| `@Bean` | `Clock` in `AppConfig` |
| `@Controller`, `@ControllerAdvice` | web layer and one place for error pages |

## Business rules

- **Totals:** subtotal = sum of line prices; VAT = 14% of the subtotal; total = subtotal + VAT + shipping.
- **Cart:** an item with stock 0 cannot be added; adding the same product again increases its quantity; a line can never exceed 10 or the stock; a quantity below 1 is rejected.
- **Customer:** the name is required; the phone has 11 digits and starts with 010, 011, 012 or 015; the email is optional but must contain `@` when given.
- **Shipping:** the fee depends on the governorate's zone. It is free when the subtotal is at least 5,000.00 EGP, except in the REMOTE zone.
- **Checkout:** an empty cart is rejected; stock is re-checked for all lines before anything changes.
- **Errors:** each `StoreException` carries its own HTTP status (400 default, 404 not found, 409 not enough stock).
- **Web:** every POST ends with a redirect to a GET page (Post/Redirect/Get).

### Shipping zones

| Zone | Fee (EGP) | Free shipping |
|---|---|---|
| GREATER_CAIRO | 50 | Yes |
| ALEX_DELTA | 65 | Yes |
| CANAL | 70 | Yes |
| UPPER_EGYPT | 85 | Yes |
| REMOTE | 120 | No |

## Configuration

`src/main/resources/application.properties`:

```properties
store.vat-rate=0.14
store.free-shipping-threshold=5000.00
store.max-quantity-per-product=10
store.discount-amount=20
```

To switch the whole shop to promotional pricing (20% off every line), move `@Primary` from `StandardPricingService` to `PromotionalPricingService`.

## Getting started

### Requirements

- JDK 17 or newer
- Maven 3.8+

### Build and run

```bash
mvn clean compile
```

Then run `org.route.Main` from your IDE (or with your preferred Maven exec setup).

> The project must be compiled with `-parameters` (set in `pom.xml` through `<parameters>true</parameters>`; in IntelliJ add it under Settings, Compiler, Java Compiler). Without it, Spring MVC cannot read `@PathVariable` and `@RequestParam` names.

You should see:

```
Catalog loaded: 8 products
Web store running at http://localhost:8080/
========== NILEMART ==========
1. Show products
...
```

### Console menu

| Option | Action |
|---|---|
| 1 | Show products |
| 2 | Create a cart |
| 3 | Add a product to a cart |
| 4 | Show a cart |
| 5 | Check out a cart |
| 0 | Exit (stops the server, prints the end-of-day summary) |

### Web pages

| URL | Page |
|---|---|
| `/` | redirects to `/products` |
| `/products` | catalog grouped by category |
| `/carts`, `/carts/new`, `/carts/{n}` | carts |
| `/carts/{n}/checkout` | checkout with shipping preview |
| `/orders`, `/orders/{orderNumber}` | orders |

## Quick test

1. Create a cart for Mona Adel (`01012345678`, `mona@example.com`).
2. Add 2 x Fast Charger 20W and 1 x Cotton Galabeya.
3. Check out to Giza with standard pricing.

Expected:

| Subtotal | VAT | Shipping | Total |
|---|---|---|---|
| 2,200.00 | 308.00 | 50.00 | 2,558.00 |

The console prints an `[SMS]` line first, then an `[EMAIL]` line, and the order number looks like `NM-<today>-00001`.

## Design notes

- **Concurrency:** Tomcat serves each request on its own thread, so the code uses `ConcurrentHashMap`, `AtomicInteger`, `CopyOnWriteArrayList` and a `synchronized` `placeOrder`.
- **Immutability:** `Customer`, `Order`, `OrderLine`, `Quote`, `CartView` and `LineView` are records that copy their lists.
- **Open/closed:** adding a new `NotificationSender` or `ShippingCalculator` needs no change to existing classes.
- **Controllers keep no state.** Carts live in `CartRegistry`, not in a controller.

## Project documentation

- `ANSWERS.md`: checkpoint answers and the Principles section (one sentence per Java principle, naming the class where it appears)

## Author

Your Name, Route Academy (Spring Core + MVC assignment)
