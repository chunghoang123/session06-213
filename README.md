# SmileCare Chatbot - Nha khoa SmileCare

Chatbot tư vấn & đặt lịch khám nha khoa sử dụng **Spring Boot + Spring AI (ChatClient, ChatMemory, @Tool)** với **Google Gemini API**.

## Yêu cầu

- Java 17+
- Google AI Studio API Key (Gemini) - lấy tại https://aistudio.google.com/apikey
- (Tùy chọn) MySQL nếu muốn dùng DB thay vì H2 in-memory

## Cài đặt & Chạy

```bash
# Clone repo
git clone https://github.com/chunghoang123/session06-213.git
cd session06-213

# Set API Key
# Windows PowerShell:
$env:GEMINI_API_KEY="your-api-key-here"

# Linux/Mac:
export GEMINI_API_KEY="your-api-key-here"

# Chạy ứng dụng
./gradlew bootRun
```

Ứng dụng sẽ chạy tại `http://localhost:8080` với H2 in-memory (không cần cài MySQL).

### Dùng MySQL

```bash
# Tạo database
mysql -u root -p -e "CREATE DATABASE smile_care;"

# Set env
export DB_PASSWORD="your-mysql-password"
export GEMINI_API_KEY="your-api-key"

# Chạy với profile MySQL
./gradlew bootRun --args='--spring.profiles.active=mysql'
```

## REST API

### Chat (Giao diện chính)

| Method | Endpoint | Mô tả |
|--------|----------|-------|
| `POST` | `/api/chat` | Gửi tin nhắn chat (multi-turn) |
| `GET` | `/api/chat/{conversationId}` | Xem lịch sử chat |
| `DELETE` | `/api/chat/{conversationId}` | Xóa lịch sử chat |

**POST /api/chat** - Body:
```json
{
  "conversationId": 1,
  "message": "Tôi muốn đặt lịch khám răng"
}
```

### Lịch hẹn (Appointment)

| Method | Endpoint | Mô tả |
|--------|----------|-------|
| `POST` | `/api/appointments` | Đặt lịch mới |
| `GET` | `/api/appointments?phone=0901234567` | Tra cứu lịch theo SĐT |
| `DELETE` | `/api/appointments/{bookingCode}` | Hủy lịch |
| `PATCH` | `/api/appointments/{bookingCode}` | Đổi lịch |

## Kịch bản test hội thoại Multi-turn

### Kịch bản 1: Đặt lịch đầy đủ thông tin

```
ConversationId: 100

User: Xin chào
Bot: Chào bạn! SmileBot xin chào. Tôi có thể giúp gì cho bạn?

User: Tôi muốn đặt lịch khám nha khoa
Bot: Bạn muốn khám dịch vụ nào? Để tôi liệt kê danh sách dịch vụ...

User: Niềng răng giá bao nhiêu?
Bot: Dịch vụ "Niềng răng mắc cài sứ" có giá 45,000,000 VNĐ, thời gian thực hiện 90 phút...

User: Bác sĩ nào chuyên niềng răng?
Bot: BS. Nguyễn Minh Tuấn - Chuyên khoa: Chỉnh nha - Niềng răng, 12 năm kinh nghiệm...

User: Cho tôi đặt lịch với bác sĩ Tuấn, dịch vụ niềng răng
Bot: Bạn muốn đặt ngày nào? Để tôi tra lịch trống...

User: Ngày mai
Bot: Lịch trống của BS. Tuấn ngày [ngày mai]: 09:00, 09:30, 10:00...

User: 10:00 nhé. Tên tôi là Nguyễn Văn A, SĐT 0901234567
Bot: Đặt lịch thành công! Mã lịch hẹn: SC-20260820-AB12CD | Bệnh nhân: Nguyễn Văn A...
```

### Kịch bản 2: Đặt lịch thiếu thông tin (chatbot chủ động hỏi lại)

```
ConversationId: 200

User: Đặt lịch khám răng
Bot: Bạn muốn khám dịch vụ nào? Và muốn khám với bác sĩ nào?

User: Tôi chưa biết chọn bác sĩ nào
Bot: Để tôi giới thiệu danh sách bác sĩ: BS. Tuấn (Chỉnh nha), BS. Hà (Thẩm mỹ), BS. Khang (Phẫu thuật)...

User: Bác sĩ Hà nhé
Bot: BS. Trần Thu Hà chuyên Nha khoa thẩm mỹ - Răng sứ. Bạn muốn khám dịch vụ nào?

User: Bọc răng sứ
Bot: Dịch vụ "Bọc răng sứ thẩm mỹ" giá 4,000,000 VNĐ, 60 phút. Bạn muốn đặt ngày nào?

User: Thứ 6 tuần này
Bot: Lịch trống của BS. Hà ngày [thứ 6]: 09:00, 09:30...

User: 14:00. Tên tôi là Lê Thị B, SĐT 0912345678
Bot: Đặt lịch thành công! Mã lịch hẹn: SC-20260822-XY7890...
```

### Kịch bản 3: Hủy lịch

```
ConversationId: 300

User: Tôi muốn hủy lịch khám
Bot: Bạn có mã lịch hẹn (bookingCode) không? Nếu chưa, bạn có thể tra cứu bằng số điện thoại.

User: Số điện thoại của tôi là 0901234567
Bot: Lịch hẹn của số điện thoại 0901234567:
- Mã: SC-DEMO-001 | Bệnh nhân: Nguyễn Văn A | Trạng thái: CONFIRMED...

User: Hủy mã SC-DEMO-001 đi
Bot: Đã hủy lịch hẹn thành công! Mã lịch hẹn: SC-DEMO-001 | Trạng thái: CANCELLED
```

## @Tool (Function Calling)

| Tool | Mô tả |
|------|-------|
| `list_all_doctors` | Liệt kê tất cả bác sĩ |
| `search_doctors` | Tìm bác sĩ theo tên/chuyên khoa |
| `listAllDentalServices` | Liệt kê tất cả dịch vụ |
| `searchDentalServices` | Tìm dịch vụ theo từ khóa |
| `checkAvailableSlots` | Tra lịch trống theo ngày |
| `getAvailableTimeSlots` | Tra lịch trống theo ngày + dịch vụ |
| `createBooking` | Đặt lịch hẹn mới |
| `cancelBooking` | Hủy lịch hẹn |
| `rescheduleBooking` | Đổi lịch hẹn |
| `lookupAppointmentsByPhone` | Tra cứu lịch theo SĐT |

## Kiến trúc

```
src/main/java/com/example/smilecare/
├── advisor/         ChatMemoryAdvisorConfig (MessageChatMemoryAdvisor bean)
├── config/          ChatClientConfig, ChatMemoryConfig
├── controller/      ChatController, AppointmentController
├── data/            DataSeeder (seed bác sĩ, dịch vụ mẫu)
├── dto/             ChatRequest, ChatResponse, ChatMessageDto, AppointmentRequest
├── entity/          Doctor, DentalService, Appointment, TimeSlot
├── exception/       GlobalExceptionHandler, ErrorResponse
├── memory/          ConversationMemoryManager (delegate to ChatMemory)
├── repository/      JPA repositories
├── service/         ChatService, DoctorService, ServiceCatalogService, AppointmentService
└── tool/            DoctorTool, ServiceTool, ScheduleTool, AppointmentTool
```

## Phân công nhóm

| Thành viên | Nhánh Git | Phần việc |
|------------|-----------|-----------|
| Hoàng Văn Chung (chunghoang123) | `feature/06-tools-booking-create` | @Tool đặt lịch, đổi/hủy lịch |
| | `feature/07-final-integration` | Tích hợp cuối: Gemini, H2, ChatClient, ChatMemory, DataSeeder |
| LeeAnhs | `feature/searchingcategory` | @Tool tra cứu danh mục (bác sĩ & dịch vụ) |
| Mạnh Thắng | `feature/03-rest-api-controller` | REST API Controller |
| | `feature/02-chat-memory-advisor` | ChatMemory + Advisor config |

## Tech Stack

- Spring Boot 4.1.0
- Spring AI 2.0.0 (ChatClient, ChatMemory, @Tool)
- Google Gemini API (gemini-2.5-flash)
- H2 Database (in-memory) / MySQL (optional)
- JPA + Hibernate
- Jakarta Validation
