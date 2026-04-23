package com.ra.ptit_cntt2_it210_ss14_ex5.service;

import com.ra.ptit_cntt2_it210_ss14_ex5.model.*;
import com.ra.ptit_cntt2_it210_ss14_ex5.repository.OrderRepository;
import com.ra.ptit_cntt2_it210_ss14_ex5.repository.ProductRepository;
import com.ra.ptit_cntt2_it210_ss14_ex5.repository.VendorRepository;
import com.ra.ptit_cntt2_it210_ss14_ex5.repository.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentService {

    private final WalletRepository walletRepo;
    private final ProductRepository productRepo;
    private final VendorRepository vendorRepo;
    private final OrderRepository orderRepo;

    public PaymentService(WalletRepository wRepo, ProductRepository pRepo,
                          VendorRepository vRepo, OrderRepository oRepo) {
        this.walletRepo = wRepo;
        this.productRepo = pRepo;
        this.vendorRepo = vRepo;
        this.orderRepo = oRepo;
    }


    @Transactional
    public void addFunds(Long walletId, Double amount) {
        Wallet wallet = walletRepo.findById(walletId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy ví"));
        wallet.setBalance(wallet.getBalance() + amount);
        walletRepo.save(wallet);
    }

    @Transactional(propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public void processMultiVendorOrder(Long walletId, List<Long> productIdsToBuy) {
        Wallet wallet = walletRepo.findById(walletId).get();

        Order order = new Order();
        order.setTotalAmount(0.0);
        order.setCreatedAt(LocalDateTime.now());
        order.setStatus("COMPLETED");

        double totalCost = 0;

        for (Long pId : productIdsToBuy) {
            Product product = productRepo.findById(pId)
                    .orElseThrow(() -> new RuntimeException("Sản phẩm ID " + pId + " không tồn tại!"));

            if (product.getStock() <= 0) {
                throw new RuntimeException("Sản phẩm '" + product.getName() + "' đã hết hàng! Đang Rollback...");
            }

            OrderDetail detail = new OrderDetail();
            detail.setOrder(order);
            detail.setProductId(product.getId());
            detail.setProductName(product.getName());
            detail.setQuantity(1);
            detail.setPriceAtPurchase(product.getPrice());
            detail.setVendorId(product.getVendorId());

            order.getDetails().add(detail);
            totalCost += product.getPrice();

            product.setStock(product.getStock() - 1);
            productRepo.save(product);

            Vendor vendor = vendorRepo.findById(product.getVendorId()).get();
            vendor.setTotalRevenue(vendor.getTotalRevenue() + product.getPrice());
            vendorRepo.save(vendor);
        }

        if (wallet.getBalance() < totalCost) {
            throw new RuntimeException("Số dư không đủ để thanh toán đơn hàng " + totalCost + " VND");
        }

        wallet.setBalance(wallet.getBalance() - totalCost);
        walletRepo.save(wallet);

        order.setTotalAmount(totalCost);
        orderRepo.save(order);

        System.out.println(">>> Thanh toán thành công đơn hàng ID: " + order.getId());
    }
}