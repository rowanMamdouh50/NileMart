package org.route.controller;


import org.route.common.StoreException;
import org.springframework.ui.Model;
import lombok.RequiredArgsConstructor;
import org.route.cart.CartRegistry;
import org.route.cart.ShoppingCart;
import org.route.model.Customer;
import org.route.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class CartController {
    private final CartRegistry cartRegistry;
    private final ProductService productService;

    @GetMapping("/carts")
    public String list(Model model) {
        model.addAttribute("carts", cartRegistry.views());
        return "carts/list";
    }

    @GetMapping("/carts/new")
    public String newForm(Model model) {
        model.addAttribute("form", new NewCartForm());
        return "carts/new";
    }

    @PostMapping("/carts")
    public String create(@ModelAttribute("form") NewCartForm form, RedirectAttributes redirect) {
        Customer customer = new Customer(form.getFullName(), form.getPhone(), form.getEmail());
        ShoppingCart cart = cartRegistry.open(customer);
        redirect.addFlashAttribute("message",
                "Cart " + cart.getNumber() + " created for " + customer.fullName() + ".");
        return "redirect:/carts/" + cart.getNumber();
    }

    @GetMapping("/carts/{number}")
    public String view(@PathVariable("number") int number, Model model) {
        model.addAttribute("cart", cartRegistry.get(number).view());
        model.addAttribute("products", productService.search(p -> p.getStockQuantity() > 0));
        return "carts/view";
    }

    @PostMapping("/carts/items")
    public String addItem(@ModelAttribute AddItemForm form, RedirectAttributes redirect) {
        if (form.getCartNumber() == null) throw new StoreException("Choose a cart.");
        if (form.getSku() == null || form.getSku().isBlank()) throw new StoreException("Choose a product.");
        if (form.getQuantity() == null) throw new StoreException("Enter a quantity.");
        cartRegistry.get(form.getCartNumber()).addItem(form.getSku(), form.getQuantity());
        redirect.addFlashAttribute("message", "Added " + form.getQuantity() + " x "
                + productService.findBySku(form.getSku()).getName()
                + " to cart " + form.getCartNumber() + ".");
        return "redirect:/carts/" + form.getCartNumber();
    }
}
