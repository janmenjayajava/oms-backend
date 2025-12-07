package com.expmple.odrs.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.expmple.odrs.dto.MonthlyRevenueDto;
import com.expmple.odrs.entity.Order;

public interface OrderRepository extends JpaRepository<Order,Long> {

	
	List<Order> findByCustomerId(Long customerId);
	
	
	@Query("SELECT COALESCE(SUM(o.totalAmount),0) FROM Order o")
	double getTotalRevenue();
	
	@Query("SELECT new com.expmple.odrs.dto.MonthlyRevenueDto(" +
		       "YEAR(o.orderDate), MONTH(o.orderDate), SUM(o.totalAmount)) " +
		       "FROM Order o " +
		       "GROUP BY YEAR(o.orderDate), MONTH(o.orderDate) " +
		       "ORDER BY YEAR(o.orderDate), MONTH(o.orderDate)")
		List<MonthlyRevenueDto> getMonthlyRevenue();


}
