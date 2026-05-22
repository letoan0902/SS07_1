# Phân tích vi phạm nguyên tắc thiết kế

## 1. Vấn đề hiện tại

Trong `TransactionService`, mỗi phương thức nghiệp vụ đều phải chèn thủ công:

```java
long startTime = System.currentTimeMillis();
// ... logic nghiệp vụ ...
long endTime = System.currentTimeMillis();
System.out.println("LOG: ... chạy trong " + (endTime - startTime) + "ms");
```

Cách làm này tuy "chạy được" nhưng vi phạm hàng loạt nguyên tắc thiết kế quan trọng.

## 2. Các nguyên tắc bị vi phạm

### 2.1. Separation of Concerns (SoC) – Tách biệt các mối quan tâm
- Đo hiệu năng / ghi log là **Cross-Cutting Concern** (mối quan tâm xuyên suốt) – nó xuất hiện ở rất nhiều module nhưng KHÔNG thuộc về nghiệp vụ chính của module nào.
- Trộn nó vào trong `processPayment` khiến code nghiệp vụ và code kỹ thuật bị dính chặt vào nhau, không thể tách rời để bảo trì độc lập.

### 2.2. Single Responsibility Principle (SRP) – Trách nhiệm đơn nhất (SOLID)
- `processPayment` đang gánh **2 trách nhiệm**:
  1. Xử lý nghiệp vụ thanh toán.
  2. Đo và in log thời gian thực thi.
- Theo SRP, một method chỉ nên có **một lý do duy nhất để thay đổi**. Hiện tại, đổi format log hay đổi nghiệp vụ đều phải sửa cùng một chỗ.

### 2.3. DRY (Don't Repeat Yourself) – Đừng lặp lại chính mình
- Đoạn `startTime / endTime / System.out.println(...)` phải được copy-paste vào **mọi** phương thức của **mọi** service.
- Khi muốn đổi sang SLF4J, đổi đơn vị đo (sang nano), hoặc thêm thông tin (tham số đầu vào, user ID, traceId...), phải sửa hàng chục đến hàng trăm chỗ → rủi ro sai sót cực cao.

### 2.4. Open/Closed Principle (OCP) – Mở-Đóng (SOLID)
- Class nên **mở rộng cho việc mở rộng** và **đóng với việc sửa đổi**.
- Hiện tại, để thay đổi cách đo hiệu năng, ta buộc phải **mở và sửa** code của từng phương thức nghiệp vụ → vi phạm OCP.

### 2.5. Code Tangling và Code Scattering (hai "mùi" đặc trưng của thiếu AOP)
- **Code Tangling (rối)**: Trong một phương thức, code nghiệp vụ và code đo hiệu năng bị **đan xen**, làm giảm khả năng đọc.
- **Code Scattering (rải rác)**: Cùng một logic đo hiệu năng bị **rải khắp** codebase – không có một nơi duy nhất quản lý nó.

### 2.6. Vi phạm tinh thần của Clean Code
- `System.out.println` không phải là cách ghi log chuẩn (không có level, không cấu hình được, không tích hợp với hệ thống log tập trung).
- Code nghiệp vụ đáng lẽ phải "tự kể câu chuyện nghiệp vụ", giờ lại bị nhiễu bởi các dòng đo thời gian không liên quan.

## 3. Giải pháp: AOP (Aspect-Oriented Programming)

Sử dụng **Spring AOP** với `@Around` Advice để:

| Trước (thủ công)                              | Sau (AOP)                                                                 |
|-----------------------------------------------|---------------------------------------------------------------------------|
| Đo thời gian nằm trong từng method nghiệp vụ  | Đo thời gian gom về **một Aspect duy nhất** (`PerformanceLoggingAspect`)  |
| Lặp lại ở mỗi method                          | Khai báo **Pointcut** một lần, áp dụng cho cả package                     |
| Sửa nhiều chỗ khi đổi cách log                | Chỉ sửa **một chỗ** trong Aspect                                          |
| Service nhiễu, khó đọc                        | Service "thuần khiết", chỉ còn logic nghiệp vụ                            |

Pointcut sẽ tự động bắt mọi phương thức trong gói `com.bank.digital.transaction.service`:

```java
@Around("execution(* com.bank.digital.transaction.service.*.*(..))")
```

Nhờ đó, các nguyên tắc **SoC, SRP, DRY, OCP** đều được tôn trọng – đúng tinh thần của AOP.
