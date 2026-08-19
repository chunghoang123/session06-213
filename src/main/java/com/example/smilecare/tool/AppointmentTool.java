package com.example.smilecare.tool;

import com.example.smilecare.entity.Appointment;
import com.example.smilecare.service.AppointmentService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@Component
public class AppointmentTool {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");

    private final AppointmentService appointmentService;

    public AppointmentTool(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @Tool(name = "createBooking",
            description = """
                    Đặt lịch hẹn khám nha khoa mới: lưu thông tin vào CSDL và trả về Mã lịch hẹn (bookingCode).
                    Chỉ gọi khi khách đã cung cấp ĐẦY ĐỦ: tên bệnh nhân, số điện thoại, ID bác sĩ,
                    ID dịch vụ và khung giờ còn trống (đã tra cứu bằng getAvailableTimeSlots).
                    Nếu thiếu thông tin, hãy hỏi lại khách trước khi gọi tool này.
                    """)
    public String createBooking(
            @ToolParam(description = "Tên bệnh nhân") String patientName,
            @ToolParam(description = "Số điện thoại bệnh nhân (10 chữ số)") String patientPhone,
            @ToolParam(description = "ID của bác sĩ (xem list_all_doctors)") Long doctorId,
            @ToolParam(description = "ID của dịch vụ (xem list_all_services)") Long serviceId,
            @ToolParam(description = "Thời gian hẹn, định dạng yyyy-MM-ddTHH:mm (ví dụ: 2026-08-20T14:00)") String appointmentDateTime) {

        LocalDateTime dateTime;
        try {
            dateTime = LocalDateTime.parse(appointmentDateTime);
        } catch (DateTimeParseException e) {
            return "Định dạng thời gian không hợp lệ. Vui lòng sử dụng định dạng yyyy-MM-ddTHH:mm (ví dụ: 2026-08-20T14:00).";
        }

        try {
            Appointment appointment = appointmentService.createBooking(
                    patientName, patientPhone, doctorId, serviceId, dateTime);
            return "Đặt lịch thành công! Mã lịch hẹn (bookingCode): " + appointment.getBookingCode()
                    + " | Bệnh nhân: " + appointment.getPatientName()
                    + " | Bác sĩ: " + appointment.getDoctor().getName()
                    + " | Dịch vụ: " + appointment.getDentalService().getName()
                    + " | Thời gian: " + appointment.getAppointmentDateTime().format(FORMATTER);
        } catch (Exception e) {
            return "Đặt lịch thất bại: " + e.getMessage() + " Vui lòng chọn khung giờ khác.";
        }
    }

    @Tool(name = "cancelBooking",
            description = """
                    Hủy lịch hẹn đã đặt theo mã lịch hẹn (bookingCode).
                    Chỉ gọi khi khách cung cấp mã lịch hẹn (bookingCode).
                    Nếu khách chưa có mã, hãy hỏi khách cung cấp mã lịch hẹn trước.
                    """)
    public String cancelBooking(
            @ToolParam(description = "Mã lịch hẹn (bookingCode) cần hủy, ví dụ: SC-20260820-AB12CD") String bookingCode) {
        try {
            Appointment appointment = appointmentService.cancelAppointment(bookingCode.trim());
            return "Đã hủy lịch hẹn thành công! Mã lịch hẹn: " + appointment.getBookingCode()
                    + " | Bệnh nhân: " + appointment.getPatientName()
                    + " | Thời gian cũ: " + appointment.getAppointmentDateTime().format(FORMATTER)
                    + " | Trạng thái: " + appointment.getStatus();
        } catch (Exception e) {
            return "Hủy lịch thất bại: " + e.getMessage();
        }
    }

    @Tool(name = "rescheduleBooking",
            description = """
                    Đổi lịch hẹn đã đặt sang khung giờ mới theo mã lịch hẹn (bookingCode).
                    Chỉ gọi khi khách cung cấp mã lịch hẹn (bookingCode) VÀ khung giờ mới còn trống
                    (đã tra cứu bằng getAvailableTimeSlots).
                    Nếu thiếu một trong hai thông tin, hãy hỏi lại khách trước khi gọi tool này.
                    """)
    public String rescheduleBooking(
            @ToolParam(description = "Mã lịch hẹn (bookingCode) cần đổi lịch") String bookingCode,
            @ToolParam(description = "Khung giờ mới, định dạng yyyy-MM-ddTHH:mm (ví dụ: 2026-08-21T15:00)") String newDateTime) {

        LocalDateTime dateTime;
        try {
            dateTime = LocalDateTime.parse(newDateTime);
        } catch (DateTimeParseException e) {
            return "Định dạng thời gian không hợp lệ. Vui lòng sử dụng định dạng yyyy-MM-ddTHH:mm (ví dụ: 2026-08-21T15:00).";
        }

        try {
            Appointment appointment = appointmentService.rescheduleAppointment(bookingCode.trim(), dateTime);
            return "Đổi lịch thành công! Mã lịch hẹn: " + appointment.getBookingCode()
                    + " | Bệnh nhân: " + appointment.getPatientName()
                    + " | Bác sĩ: " + appointment.getDoctor().getName()
                    + " | Thời gian mới: " + appointment.getAppointmentDateTime().format(FORMATTER);
        } catch (Exception e) {
            return "Đổi lịch thất bại: " + e.getMessage();
        }
    }

    @Tool(name = "lookupAppointmentsByPhone",
            description = """
                    Tra cứu danh sách lịch hẹn đã đặt theo số điện thoại khách hàng.
                    Sử dụng khi khách muốn xem lại lịch hẹn của mình nhưng không nhớ mã lịch hẹn.
                    """)
    public String lookupAppointmentsByPhone(
            @ToolParam(description = "Số điện thoại khách hàng đã dùng để đặt lịch (10 chữ số)") String patientPhone) {
        java.util.List<Appointment> appointments = appointmentService.findByPhone(patientPhone.trim());
        if (appointments.isEmpty()) {
            return "Không tìm thấy lịch hẹn nào với số điện thoại " + patientPhone;
        }
        StringBuilder sb = new StringBuilder("Lịch hẹn của số điện thoại ").append(patientPhone).append(":\n");
        for (Appointment a : appointments) {
            sb.append("- Mã: ").append(a.getBookingCode())
                    .append(" | Bệnh nhân: ").append(a.getPatientName())
                    .append(" | Bác sĩ: ").append(a.getDoctor().getName())
                    .append(" | Dịch vụ: ").append(a.getDentalService().getName())
                    .append(" | Thời gian: ").append(a.getAppointmentDateTime().format(FORMATTER))
                    .append(" | Trạng thái: ").append(a.getStatus())
                    .append("\n");
        }
        return sb.toString().trim();
    }
}