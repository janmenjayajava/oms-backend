package com.expmple.odrs.service;


import java.util.List;

import com.expmple.odrs.dto.DashboardResponse;
import com.expmple.odrs.dto.MonthlyRevenueDto;
import com.expmple.odrs.entity.Order;

public interface OrderService {

    Order createOrder(Order order);

    Order getOrderById(Long id);

    List<Order> getAllOrders();

    List<Order> getOrdersByCustomer(Long customerId);

    Order updateOrderStatus(Long id, String status);

    void deleteOrder(Long id);
    
    DashboardResponse getDashboardData();
    
    List<MonthlyRevenueDto> getMonthlyRevenue();


}

