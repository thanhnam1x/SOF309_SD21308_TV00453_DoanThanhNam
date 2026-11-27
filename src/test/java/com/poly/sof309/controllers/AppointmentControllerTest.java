package com.poly.sof309.controllers;

import com.apolloclinic.dao.SchedulingDAO;
import com.apolloclinic.service.AppointmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit Test cho nghiệp vụ Đặt lịch khám (AppointmentService) của Apollo Clinic (Tuần 2 - Y3).
 */
public class AppointmentControllerTest {

    private AppointmentService appointmentService;

    @BeforeEach
    void setUp() {
        appointmentService = new AppointmentService(new SchedulingDAO());
    }

    @Test
    @DisplayName("TC_APPT_01: Kiểm tra khung giờ thất bại khi khungGioId là null")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void testCheckSlotAvailabilityWithNullSlotId() {
        Map<String, Object> result = appointmentService.checkSlotAvailability(null, 1L, 1L);
        assertEquals(false, result.get("available"));
        assertEquals("Thiếu thông tin khung giờ khám.", result.get("error"));
    }

    @ParameterizedTest
    @DisplayName("TC_APPT_02: Tạo lịch hẹn thất bại khi thiếu thông tin bắt buộc")
    @CsvSource(value = {
            "NULL, 1, true",
            "1, NULL, true",
            "1, 1, false"
    }, nullValues = "NULL")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void testCreateAppointmentBookingMissingParams(Long benhNhanId, Long khungGioId, boolean hasService) {
        List<Long> dichVuIds = hasService ? List.of(1L) : Collections.emptyList();
        Map<String, Object> result = appointmentService.createAppointmentBooking(
                benhNhanId, 1L, khungGioId, dichVuIds, "Khám tổng quát", "Đau đầu", 1L
        );

        assertEquals(false, result.get("success"));
        assertEquals("Thiếu thông tin bệnh nhân, khung giờ hoặc dịch vụ.", result.get("error"));
    }

    @Test
    @DisplayName("Exception Testing: Ném UnsupportedOperationException khi chỉnh sửa danh sách dịch vụ bất biến")
    void testImmutableServiceListThrowsException() {
        List<Long> immutableServices = List.of(1L, 2L);
        assertThrows(UnsupportedOperationException.class, () -> immutableServices.add(3L));
    }
}
