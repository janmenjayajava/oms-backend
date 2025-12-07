package com.expmple.odrs.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.expmple.odrs.client.CustomerClient;
import com.expmple.odrs.client.ProductClient;
import com.expmple.odrs.dto.DashboardResponse;
import com.expmple.odrs.dto.MonthlyRevenueDto;
import com.expmple.odrs.dto.ProductDto;
import com.expmple.odrs.entity.Order;
import com.expmple.odrs.repository.OrderRepository;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;

    public OrderServiceImpl(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Autowired
    private CustomerClient customerClient;

    @Autowired
    private ProductClient productClient;
    
    @Override
    public Order createOrder(Order order) {

        // 1) validate customer
        try {
            customerClient.getCustomer(order.getCustomerId());
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer not found");
        }

        // 2) get product
        ProductDto product;
        try {
            product = productClient.getProduct(order.getProductId());
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product not found");
        }

        // 3) check stock
        if (product.getStock() < order.getQuantity()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient stock");
        }

        // 4) calculate total
        double total = product.getPrice() * order.getQuantity();
        order.setTotalAmount(total);
        order.setStatus("CREATED");

        // 5) reduce stock in product-service
        productClient.updateStock(order.getProductId(), order.getQuantity());

        // 6) save
        return orderRepository.save(order);
    }



    @Override
    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    @Override
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @Override
    public List<Order> getOrdersByCustomer(Long customerId) {
        return orderRepository.findByCustomerId(customerId);
    }

    @Override
    public Order updateOrderStatus(Long id, String status) {
        Order existing = getOrderById(id);
        existing.setStatus(status);
        return orderRepository.save(existing);
    }

    @Override
    public void deleteOrder(Long id) {
        Order existing = getOrderById(id);
        orderRepository.delete(existing);
    }
    
    
    @Override
    public DashboardResponse getDashboardData() {
        DashboardResponse res = new DashboardResponse();
        res.setTotalOrders(orderRepository.count());
        res.setTotalRevenue(orderRepository.getTotalRevenue());
        return res;
    }
    
    @Override
    public List<MonthlyRevenueDto> getMonthlyRevenue() {
        return orderRepository.getMonthlyRevenue();
    }


}
