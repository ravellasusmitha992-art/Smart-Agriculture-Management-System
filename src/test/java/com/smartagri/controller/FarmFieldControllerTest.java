package com.smartagri.controller;

import com.smartagri.model.FarmField;
import com.smartagri.service.FarmFieldService;
import com.smartagri.service.FieldInput;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ConcurrentModel;
import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FarmFieldControllerTest {

    private final FarmFieldService fields = mock(FarmFieldService.class);
    private final FarmFieldController controller = new FarmFieldController(fields);

    @Test
    void displaysFieldsPageWithDefaultFilters() {
        List<FarmField> records = List.of(mock(FarmField.class));
        when(fields.list("", false)).thenReturn(records);
        ConcurrentModel model = new ConcurrentModel();

        String view = controller.page("", false, null, model);

        assertEquals("fields", view);
        assertSame(records, model.getAttribute("rows"));
        assertEquals(false, model.getAttribute("archived"));
        assertEquals("", model.getAttribute("search"));
        verify(fields).list("", false);
    }

    @Test
    void displaysFieldsPageWithSearchAndArchivedFilter() {
        List<FarmField> records = List.of(mock(FarmField.class));
        when(fields.list("north", true)).thenReturn(records);
        ConcurrentModel model = new ConcurrentModel();

        String view = controller.page("north", true, null, model);

        assertEquals("fields", view);
        assertSame(records, model.getAttribute("rows"));
        assertEquals(true, model.getAttribute("archived"));
        assertEquals("north", model.getAttribute("search"));
        verify(fields).list("north", true);
    }

    @Test
    void loadsFieldForEditing() {
        FarmField field = mock(FarmField.class);
        when(fields.list("", false)).thenReturn(List.of());
        when(fields.find(5L)).thenReturn(field);
        ConcurrentModel model = new ConcurrentModel();

        String view = controller.page("", false, 5L, model);

        assertEquals("fields", view);
        assertSame(field, model.getAttribute("editing"));
        verify(fields).find(5L);
    }

    @Test
    void returnsFieldsFromApi() {
        List<FarmField> records = List.of(mock(FarmField.class));
        when(fields.list("east", false)).thenReturn(records);

        List<FarmField> result = controller.api("east", false);

        assertSame(records, result);
        verify(fields).list("east", false);
    }

    @Test
    void archivesFieldAndRedirects() {
        String result = controller.archive(10L, true);

        assertEquals("redirect:/fields?archived=true", result);
        verify(fields).setArchived(10L, true);
    }

    @Test
    void restoresFieldAndRedirects() {
        String result = controller.archive(10L, false);

        assertEquals("redirect:/fields?archived=false", result);
        verify(fields).setArchived(10L, false);
    }

    @Test
    void createsNewFieldAndRedirects() {
        String result = controller.save(
                null, "F-101", "North Field", "Village Road",
                new BigDecimal("2.50"), "Seasonal field"
        );

        assertEquals("redirect:/fields", result);
        verify(fields).create(any(FieldInput.class));
        verify(fields, never()).update(anyLong(), any(FieldInput.class));
    }

    @Test
    void updatesExistingFieldAndRedirects() {
        String result = controller.save(
                7L, "F-102", "South Field", "Canal Road",
                new BigDecimal("3.75"), "Updated notes"
        );

        assertEquals("redirect:/fields", result);
        verify(fields).update(eq(7L), any(FieldInput.class));
        verify(fields, never()).create(any(FieldInput.class));
    }
}
