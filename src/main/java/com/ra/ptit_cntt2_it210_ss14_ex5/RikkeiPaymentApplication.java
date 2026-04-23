package com.ra.ptit_cntt2_it210_ss14_ex5;

import com.ra.ptit_cntt2_it210_ss14_ex5.model.Product;
import com.ra.ptit_cntt2_it210_ss14_ex5.model.Vendor;
import com.ra.ptit_cntt2_it210_ss14_ex5.model.Wallet;
import com.ra.ptit_cntt2_it210_ss14_ex5.repository.ProductRepository;
import com.ra.ptit_cntt2_it210_ss14_ex5.repository.VendorRepository;
import com.ra.ptit_cntt2_it210_ss14_ex5.repository.WalletRepository;
import com.ra.ptit_cntt2_it210_ss14_ex5.service.PaymentService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.util.Arrays;
import java.util.List;

@SpringBootApplication
public class RikkeiPaymentApplication implements CommandLineRunner {

    private final PaymentService paymentService;
    private final WalletRepository walletRepo;
    private final ProductRepository productRepo;
    private final VendorRepository vendorRepo;

    public RikkeiPaymentApplication(PaymentService ps, WalletRepository wr, ProductRepository pr, VendorRepository vr) {
        this.paymentService = ps;
        this.walletRepo = wr;
        this.productRepo = pr;
        this.vendorRepo = vr;
    }

    public static void main(String[] args) {
        SpringApplication.run(RikkeiPaymentApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        initDummyData(); // Tạo dữ liệu mẫu

        while (true) {
            Wallet myWallet = walletRepo.findById(1L).get();
            System.out.println("\n================ RIKKEI FLASH-PAYMENT ================");
            System.out.println("1. Nạp tiền vào ví (Số dư hiện tại: " + myWallet.getBalance() + " VND)");
            System.out.println("2. Xem danh sách sản phẩm");
            System.out.println("3. Thanh toán đơn hàng đa bên (Mua SP 1 và SP 2)");
            System.out.println("4. Gây lỗi hệ thống (Thử mua SP 3 - Hết hàng để test Rollback)");
            System.out.println("5. Thoát");
            System.out.println("======================================================");

            int choice = InputHelper.getInt("Lựa chọn của bạn: ");

            try {
                switch (choice) {
                    case 1:
                        double amount = InputHelper.getDouble("Nhập số tiền muốn nạp: ");
                        paymentService.addFunds(1L, amount);
                        System.out.println(" Nạp tiền thành công!");
                        break;
                    case 2:
                        System.out.println("--- Danh sách sản phẩm ---");
                        productRepo.findAll().forEach(p ->
                                System.out.println("ID: " + p.getId() + " | " + p.getName() + " | Giá: " + p.getPrice() + " | Tồn: " + p.getStock())
                        );
                        break;
                    case 3:
                        System.out.println(" Đang xử lý thanh toán cho sản phẩm 1 và 2...");
                        List<Long> cartNormal = Arrays.asList(1L, 2L);
                        paymentService.processMultiVendorOrder(1L, cartNormal);
                        break;
                    case 4:
                        System.out.println(" Đang xử lý thanh toán cho sản phẩm 1 và 3 (SP 3 đang hết hàng)...");
                        List<Long> cartError = Arrays.asList(1L, 3L);
                        paymentService.processMultiVendorOrder(1L, cartError);
                        break;
                    case 5:
                        System.out.println("Tạm biệt!");
                        System.exit(0);
                    default:
                        System.out.println("Lựa chọn không hợp lệ.");
                }
            } catch (Exception e) {
                System.err.println(" GIAO DỊCH THẤT BẠI: " + e.getMessage());
            }
        }
    }


    private void initDummyData() {
        Wallet w = new Wallet(); w.setBalance(500000.0); walletRepo.save(w);

        Vendor v1 = new Vendor(); v1.setName("Vendor A"); v1.setTotalRevenue(0.0); vendorRepo.save(v1);
        Vendor v2 = new Vendor(); v2.setName("Vendor B"); v2.setTotalRevenue(0.0); vendorRepo.save(v2);

        Product p1 = new Product(); p1.setName("Bàn phím cơ"); p1.setPrice(200000.0); p1.setStock(5); p1.setVendorId(1L);
        Product p2 = new Product(); p2.setName("Chuột Logitech"); p2.setPrice(150000.0); p2.setStock(10); p2.setVendorId(2L);
        Product p3 = new Product(); p3.setName("Màn hình (Hết hàng)"); p3.setPrice(3000000.0); p3.setStock(0); p3.setVendorId(2L); // Set tồn kho = 0 để test lỗi

        productRepo.save(p1); productRepo.save(p2); productRepo.save(p3);
    }
}