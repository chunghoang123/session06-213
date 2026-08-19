package com.example.smilecare.controller;

import com.example.smilecare.dto.AppointmentRequest;
import com.example.smilecare.entity.Appointment;
import com.example.smilecare.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody AppointmentRequest request) {
        Appointment appointment = appointmentService.createBooking(
                request.patientName(),
                request.patientPhone(),
                request.doctorId(),
                request.serviceId(),
                request.appointmentDateTime());
        return ResponseEntity.ok(Map.of(
                "bookingCode", appointment.getBookingCode(),
                "patientName", appointment.getPatientName(),
                "doctor", appointment.getDoctor().getName(),
                "service", appointment.getDentalService().getName(),
                "appointmentDateTime", appointment.getAppointmentDateTime(),
                "status", appointment.getStatus()
        ));
    }

    @GetMapping
    public ResponseEntity<List<Appointment>> listByPhone(@RequestParam String phone) {
        return ResponseEntity.ok(appointmentService.findByPhone(phone));
    }

    @DeleteMapping("/{bookingCode}")
    public ResponseEntity<Map<String, String>> cancel(@PathVariable String bookingCode) {
        Appointment appointment = appointmentService.cancelAppointment(bookingCode);
        return ResponseEntity.ok(Map.of(
                "message", "Đã hủy lịch hẹn thành công",
                "bookingCode", appointment.getBookingCode(),
                "status", appointment.getStatus()
        ));
    }

    @PatchMapping("/{bookingCode}")
    public ResponseEntity<Map<String, Object>> reschedule(@PathVariable String bookingCode,
                                                          @RequestBody Map<String, String> body) {
        LocalDateTime newDateTime = LocalDateTime.parse(body.get("appointmentDateTime"));
        Appointment appointment = appointmentService.rescheduleAppointment(bookingCode, newDateTime);
        return ResponseEntity.ok(Map.of(
                "message", "Đã đổi lịch hẹn thành công",
                "bookingCode", appointment.getBookingCode(),
                "appointmentDateTime", appointment.getAppointmentDateTime().toString(),
                "status", appointment.getStatus()
        ));
    }
}