package com.smartagri.service;
import com.smartagri.model.Supplier;
import com.smartagri.repo.SupplierRepository;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SupplierServiceTest {
    private final SupplierRepository repository=mock(SupplierRepository.class);
    private final SupplierService service=new SupplierService(repository);
    @Test void rejectsBadEmail(){assertThrows(IllegalArgumentException.class,()->service.save(null,"A","Supplier","","","bad"));verifyNoInteractions(repository);}
    @Test void rejectsDuplicateCode(){when(repository.existsByCode("A")).thenReturn(true);assertThrows(IllegalArgumentException.class,()->service.save(null,"a","Supplier","","",""));verify(repository,never()).save(any());}
    @Test void editsContact(){var supplier=new Supplier("A","Supplier","","","");when(repository.findById(1L)).thenReturn(Optional.of(supplier));service.save(1L,"A","Supplier","Contact","123","contact@example.com");assertEquals("Contact",supplier.getContactName());assertEquals("contact@example.com",supplier.getEmail());}
}
