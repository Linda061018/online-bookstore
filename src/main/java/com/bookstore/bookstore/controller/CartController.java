package com.bookstore.bookstore.controller;
import com.bookstore.bookstore.entity.Book;
import java.util.Optional;
import com.bookstore.bookstore.entity.Book;
import com.bookstore.bookstore.entity.CartItem;
import com.bookstore.bookstore.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.*;

@Controller
public class CartController {

    @Autowired
    private BookService bookService;

    private Map<Integer, CartItem> getCart(HttpSession session) {
        Map<Integer, CartItem> cart = (Map<Integer, CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new LinkedHashMap<>();
            session.setAttribute("cart", cart);
        }
        return cart;
    }

    @PostMapping("/cart/add")
    public String addToCart(@RequestParam Integer bookId,
                            @RequestParam(defaultValue = "1") int quantity,
                            HttpSession session) {
        Optional<Book> bookOpt = bookService.getBookById(bookId);
        if (bookOpt.isPresent()) {
            Book book = bookOpt.get();
            Map<Integer, CartItem> cart = getCart(session);

            if (cart.containsKey(bookId)) {
                CartItem item = cart.get(bookId);
                item.setQuantity(item.getQuantity() + quantity);
            } else {
                cart.put(bookId, new CartItem(book, quantity));
            }
        }
        return "redirect:/cart";
    }

    @GetMapping("/cart")
    public String showCart(HttpSession session, Model model) {
        Map<Integer, CartItem> cart = getCart(session);
        List<CartItem> cartItems = new ArrayList<>(cart.values());
        BigDecimal total = cartItems.stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("total", total);
        return "cart";
    }

    @PostMapping("/cart/update")
    public String updateCart(@RequestParam Integer bookId,
                             @RequestParam int quantity,
                             HttpSession session) {
        Map<Integer, CartItem> cart = getCart(session);
        if (cart.containsKey(bookId)) {
            if (quantity <= 0) {
                cart.remove(bookId);
            } else {
                cart.get(bookId).setQuantity(quantity);
            }
        }
        return "redirect:/cart";
    }

    @PostMapping("/cart/remove")
    public String removeFromCart(@RequestParam Integer bookId, HttpSession session) {
        Map<Integer, CartItem> cart = getCart(session);
        cart.remove(bookId);
        return "redirect:/cart";
    }
}