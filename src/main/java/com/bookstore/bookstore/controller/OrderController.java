package com.bookstore.bookstore.controller;

import com.bookstore.bookstore.entity.Order;
import com.bookstore.bookstore.entity.OrderItem;
import com.bookstore.bookstore.entity.User;
import com.bookstore.bookstore.repository.OrderItemRepository;
import com.bookstore.bookstore.repository.OrderRepository;
import com.bookstore.bookstore.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.*;

@Controller
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @PostMapping("/order/create")
    @ResponseBody
    public Map<String, Object> createOrder(HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        boolean success = orderService.createOrder(session);
        result.put("success", success);
        if (!success) {
            result.put("message", "库存不足或未登录");
        }
        return result;
    }

    @GetMapping("/orders")
    public String showOrders(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        List<Order> orders = orderRepository.findByUserIdOrderByCreateTimeDesc(user.getId());

        // 为每个订单加载订单项
        Map<Integer, List<OrderItem>> orderItemsMap = new HashMap<>();
        for (Order order : orders) {
            List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
            orderItemsMap.put(order.getId(), items);
        }

        model.addAttribute("orders", orders);
        model.addAttribute("orderItemsMap", orderItemsMap);
        return "orders";
    }
}