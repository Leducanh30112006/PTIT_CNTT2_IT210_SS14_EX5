package com.ra.ptit_cntt2_it210_ss14_ex5.repository;

import com.ra.ptit_cntt2_it210_ss14_ex5.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {}