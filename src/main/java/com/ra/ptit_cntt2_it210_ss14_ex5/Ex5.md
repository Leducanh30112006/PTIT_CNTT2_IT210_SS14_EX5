Phần 1: Thiết kế kiến trúc (Architecture Design)
1. Các Module & Thực thể (Entities)
   Dựa trên yêu cầu "Thanh toán đa bên", chúng ta cần các Entity sau:

Wallet (Ví điện tử):

userId (FK), balance (Số dư).

Vendor (Nhà cung cấp):

vendorId, vendorName, totalRevenue (Doanh thu tích lũy).

Product (Sản phẩm):

productId, vendorId (FK), price, stock (Số lượng tồn kho).

Order (Đơn hàng tổng):

orderId, totalAmount, status (PENDING, COMPLETED, FAILED).

OrderDetail (Chi tiết đơn hàng):

orderDetailId, orderId (FK), productId (FK), quantity, priceAtPurchase.

2. Luồng dữ liệu & Quản lý Transaction
   Hệ thống sẽ hoạt động theo mô hình 3 lớp (Layered Architecture):

Console UI: Nhận input, validate kiểu dữ liệu (tránh crash khi nhập chữ vào ô số).

Service Layer: Nơi chứa "linh hồn" của bài tập này.

PaymentService.processOrder(): Đánh dấu là @Transactional(propagation = Propagation.REQUIRED). Đây là Transaction cha.

VendorService.processVendorPayment(): Đánh dấu là @Transactional(propagation = Propagation.REQUIRED).

Data Flow: 1.  Khách chọn danh sách sản phẩm từ nhiều Vendor.
2.  PaymentService kiểm tra số dư ví tổng.
3.  Lặp qua từng Vendor, gọi VendorService để trừ kho và cộng tiền cho Vendor đó.
4.  Tính nguyên tử: Nếu bất kỳ một Vendor nào bị lỗi (hết hàng đột ngột), toàn bộ quá trình trừ tiền khách và cộng tiền các Vendor trước đó trong cùng đơn hàng phải được Rollback.

Phần 2: Phân tích rủi ro (Edge Cases)
Để hệ thống không bị "toang" khi vận hành thực tế, bạn cần xử lý 3 kịch bản sau:

Race Condition (Tranh chấp kho): * Kịch bản: Hai khách hàng cùng mua sản phẩm cuối cùng của Vendor A tại cùng một miligiây.

Hệ quả: Nếu không khóa (Locking), kho sẽ bị âm hoặc cả hai đều thanh toán thành công nhưng chỉ 1 người có hàng.

Giải pháp: Sử dụng Pessimistic Lock hoặc Optimistic Lock trong Hibernate/JPA.

Lỗi logic nghiệp vụ giữa chừng (Partial Failure):

Kịch bản: Thanh toán thành công cho Vendor A, nhưng đến Vendor B thì sản phẩm vừa bị Admin xóa khỏi hệ thống.

Hệ quả: Tiền đã trừ của khách cho Vendor A nhưng đơn hàng tổng không hoàn thành.

Giải pháp: Transaction cha phải bao quát toàn bộ vòng lặp Vendor để đảm bảo "Tất cả hoặc không gì cả".

Data Type Mismatch & Overflow:

Kịch bản: Người dùng nhập số tiền nạp là -999,999,999 hoặc nhập chuỗi "abc" vào ô số dư.

Hệ quả: Crash chương trình (InputMismatchException).

Giải pháp: Dùng try-catch và Scanner.nextLine() kết hợp Double.parseDouble() để bắt lỗi nhập liệu.