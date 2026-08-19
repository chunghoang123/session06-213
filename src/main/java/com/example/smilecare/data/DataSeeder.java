package com.example.smilecare.data;

import com.example.smilecare.entity.Appointment;
import com.example.smilecare.entity.DentalService;
import com.example.smilecare.entity.Doctor;
import com.example.smilecare.entity.TimeSlot;
import com.example.smilecare.repository.AppointmentRepository;
import com.example.smilecare.repository.DentalServiceRepository;
import com.example.smilecare.repository.DoctorRepository;
import com.example.smilecare.repository.TimeSlotRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Component
public class DataSeeder implements CommandLineRunner {

    private final DoctorRepository doctorRepository;
    private final DentalServiceRepository dentalServiceRepository;
    private final AppointmentRepository appointmentRepository;
    private final TimeSlotRepository timeSlotRepository;

    public DataSeeder(DoctorRepository doctorRepository,
                      DentalServiceRepository dentalServiceRepository,
                      AppointmentRepository appointmentRepository,
                      TimeSlotRepository timeSlotRepository) {
        this.doctorRepository = doctorRepository;
        this.dentalServiceRepository = dentalServiceRepository;
        this.appointmentRepository = appointmentRepository;
        this.timeSlotRepository = timeSlotRepository;
    }

    @Override
    public void run(String... args) {
        if (doctorRepository.count() > 0) {
            return;
        }
        seedDoctors();
        seedServices();
        seedSampleAppointments();
    }

    private void seedDoctors() {
        doctorRepository.save(new Doctor("BS. Nguyễn Minh Tuấn", "Chỉnh nha - Niềng răng", 12, 300000L, true));
        doctorRepository.save(new Doctor("BS. Trần Thu Hà", "Nha khoa thẩm mỹ - Răng sứ", 8, 350000L, true));
        doctorRepository.save(new Doctor("BS. Lê Văn Khang", "Phẫu thuật - Nhổ răng khôn", 15, 400000L, true));
        doctorRepository.save(new Doctor("BS. Phạm Ngọc Linh", "Nha khoa trẻ em - Phòng ngừa", 6, 250000L, true));
        doctorRepository.save(new Doctor("BS. Võ Quốc Bảo", "Nội nha - Điều trị tủy", 10, 320000L, true));
    }

    private void seedServices() {
        dentalServiceRepository.save(new DentalService("Niềng răng mắc cài sứ", "Chỉnh nha toàn diện với mắc cài sứ thẩm mỹ", 45000000L, 90));
        dentalServiceRepository.save(new DentalService("Bọc răng sứ thẩm mỹ", "Bọc răng sứ không kim loại, màu sắc tự nhiên", 4000000L, 60));
        dentalServiceRepository.save(new DentalService("Nhổ răng khôn", "Nhổ răng khôn mọc lệch, an toàn không đau", 2500000L, 45));
        dentalServiceRepository.save(new DentalService("Tẩy trắng răng", "Làm trắng răng an toàn với công nghệ laser", 1500000L, 30));
        dentalServiceRepository.save(new DentalService("Cạo vôi răng", "Lấy cao răng, đánh bóng và vệ sinh răng miệng", 350000L, 30));
        dentalServiceRepository.save(new DentalService("Điều trị tủy răng", "Điều trị tủy răng viêm nhiễm, giữ lại răng thật", 1800000L, 60));
        dentalServiceRepository.save(new DentalService("Trám răng thẩm mỹ", "Trám răng sâu bằng composite màu răng", 500000L, 30));
        dentalServiceRepository.save(new DentalService("Khám tổng quát", "Khám và tư vấn sức khỏe răng miệng tổng quát", 200000L, 30));
    }

    private void seedSampleAppointments() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        Doctor doctor = doctorRepository.findByNameContainingIgnoreCaseOrSpecialtyContainingIgnoreCase("Tuấn", "Tuấn")
                .stream().findFirst().orElse(doctorRepository.findAll().get(0));
        DentalService service = dentalServiceRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase("Khám", "Khám")
                .stream().findFirst().orElse(dentalServiceRepository.findAll().get(0));

        String bookingCode = "SC-DEMO-001";
        Appointment appointment = new Appointment(
                "Nguyễn Văn A", "0901234567", doctor, service,
                tomorrow.atTime(9, 0), "CONFIRMED", bookingCode, "Lịch mẫu để demo");
        appointmentRepository.save(appointment);

        TimeSlot slot = new TimeSlot(doctor, tomorrow, LocalTime.of(9, 0), LocalTime.of(9, 30),
                TimeSlot.Status.BOOKED, bookingCode);
        timeSlotRepository.save(slot);
    }
}