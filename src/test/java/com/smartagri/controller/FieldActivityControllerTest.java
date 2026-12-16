package com.smartagri.controller;

import com.smartagri.model.FarmField;
import com.smartagri.model.FieldActivity;
import com.smartagri.service.FarmFieldService;
import com.smartagri.service.FieldActivityService;
import com.smartagri.service.ReportPeriod;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ConcurrentModel;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FieldActivityControllerTest {

    private final FarmFieldService fields = mock(FarmFieldService.class);
    private final FieldActivityService activities = mock(FieldActivityService.class);
    private final FieldActivityController controller =
            new FieldActivityController(fields, activities);

    @Test
    void displaysActivityPageWithDefaultPeriod() {
        LocalDate today = LocalDate.now();
        ReportPeriod period = new ReportPeriod(today.withDayOfMonth(1), today);
        FarmField field = mock(FarmField.class);
        List<FieldActivity> rows = List.of(mock(FieldActivity.class));

        when(fields.find(5L)).thenReturn(field);
        when(activities.list(5L, period)).thenReturn(rows);
        ConcurrentModel model = new ConcurrentModel();

        String result = controller.page(5L, null, null, model);

        assertEquals("field-activities", result);
        assertSame(field, model.getAttribute("field"));
        assertEquals(period, model.getAttribute("period"));
        assertSame(rows, model.getAttribute("rows"));
    }

    @Test
    void displaysActivityPageWithCustomPeriod() {
        LocalDate from = LocalDate.of(2026, 12, 1);
        LocalDate to = LocalDate.of(2026, 12, 15);
        ReportPeriod period = new ReportPeriod(from, to);

        when(fields.find(7L)).thenReturn(mock(FarmField.class));
        when(activities.list(7L, period)).thenReturn(List.of());
        ConcurrentModel model = new ConcurrentModel();

        assertEquals("field-activities", controller.page(7L, from, to, model));
        assertEquals(period, model.getAttribute("period"));
        verify(activities).list(7L, period);
    }

    @Test
    void returnsActivitiesFromApi() {
        LocalDate from = LocalDate.of(2026, 12, 1);
        LocalDate to = LocalDate.of(2026, 12, 10);
        ReportPeriod period = new ReportPeriod(from, to);
        List<FieldActivity> rows = List.of(mock(FieldActivity.class));
        when(activities.list(3L, period)).thenReturn(rows);

        List<FieldActivity> result = controller.api(3L, from, to);

        assertSame(rows, result);
        verify(activities).list(3L, period);
    }

    @Test
    void returnsApiResultsForDefaultPeriod() {
        LocalDate today = LocalDate.now();
        ReportPeriod period = new ReportPeriod(today.withDayOfMonth(1), today);
        when(activities.list(3L, period)).thenReturn(List.of());

        assertTrue(controller.api(3L, null, null).isEmpty());
        verify(activities).list(3L, period);
    }

    @Test
    void recordsActivityAndRedirectsToSelectedDate() {
        LocalDate date = LocalDate.of(2026, 12, 10);

        String result = controller.save(5L, date, "Inspection", "Ravi", "Crop inspection");

        assertEquals("redirect:/fields/5/activities?from=2026-12-10&to=2026-12-10", result);
        verify(activities).record(5L, date, "Inspection", "Ravi", "Crop inspection");
    }

    @Test
    void propagatesActivityRecordingFailure() {
        LocalDate date = LocalDate.of(2026, 12, 10);
        doThrow(new IllegalArgumentException("Invalid activity"))
                .when(activities).record(5L, date, "Other", "Ravi", "Notes");

        assertThrows(IllegalArgumentException.class,
                () -> controller.save(5L, date, "Other", "Ravi", "Notes"));
    }

    @Test
    void propagatesFieldLookupFailureOnPage() {
        when(fields.find(99L)).thenThrow(new IllegalArgumentException("Field not found"));

        assertThrows(IllegalArgumentException.class,
                () -> controller.page(99L, null, null, new ConcurrentModel()));
    }

    @Test
    void propagatesActivityListingFailureFromApi() {
        LocalDate today = LocalDate.now();
        ReportPeriod period = new ReportPeriod(today.withDayOfMonth(1), today);
        when(activities.list(5L, period))
                .thenThrow(new IllegalStateException("Activity lookup failed"));

        assertThrows(IllegalStateException.class,
                () -> controller.api(5L, null, null));
    }
}
