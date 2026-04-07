package com.bookstore.bookstore.service;

import com.bookstore.bookstore.entity.*;
import com.bookstore.bookstore.repository.OrderItemRepository;
import com.bookstore.bookstore.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private BookService bookService;

    @Transactional
    public boolean createOrder(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return false;

        Map<Integer, CartItem> cart = (Map<Integer, CartItem>) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) return false;

        // 检查库存
        for (CartItem item : cart.values()) {
            if (item.getBook().getStock() < item.getQuantity()) {
                return false;
            }
        }

        // 生成订单号
        String orderNo = "ORD" + System.currentTimeMillis() + (int)(Math.random() * 1000);
        BigDecimal total = cart.values().stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 创建订单
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(user.getId());
        order.setTotalPrice(total);
        order.setStatus("PENDING");
        order.setCreateTime(LocalDateTime.now());
        order = orderRepository.save(order);

        // 创建订单详情 + 扣减库存
        for (CartItem item : cart.values()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setBookId(item.getBook().getId());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setPrice(item.getBook().getPrice());
            orderItemRepository.save(orderItem);

            bookService.deductStock(item.getBook().getId(), item.getQuantity());
        }

        // 清空购物车
        session.removeAttribute("cart");
        return true;
    }
}