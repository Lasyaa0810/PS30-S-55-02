
package com.travello.package_service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.travello.package_service.entity.TravelPackage;
import com.travello.package_service.repository.TravelPackageRepository;
import com.travello.package_service.service.TravelPackageService;

@ExtendWith(MockitoExtension.class)
class TravelPackageServiceTest {

    @Mock
    private TravelPackageRepository repository;

    @InjectMocks
    private TravelPackageService service;


    // TEST 1: GET ALL PACKAGES

    @Test
    void testGetAllPackages() {

        TravelPackage p1 = new TravelPackage();
        p1.setPackageId(1L);
        p1.setDestination("Goa");

        TravelPackage p2 = new TravelPackage();
        p2.setPackageId(2L);
        p2.setDestination("Kerala");

        when(repository.findAll())
                .thenReturn(List.of(p1, p2));

        List<TravelPackage> result = service.getAllPackages();

        assertEquals(2, result.size());

        verify(repository).findAll();
    }


    // TEST 2: GET PACKAGE BY ID

    @Test
    void testGetPackageById() {

        TravelPackage travelPackage = new TravelPackage();
        travelPackage.setPackageId(2L);
        travelPackage.setDestination("Goa");

        when(repository.findById(2L))
                .thenReturn(Optional.of(travelPackage));

        Optional<TravelPackage> result =
                service.getPackageById(2L);

        assertTrue(result.isPresent());
        assertEquals("Goa", result.get().getDestination());

        verify(repository).findById(2L);
    }


    // TEST 3: GET PACKAGE WITH INVALID ID

    @Test
    void testGetPackageByInvalidId() {

        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        Optional<TravelPackage> result =
                service.getPackageById(99L);

        assertTrue(result.isEmpty());

        verify(repository).findById(99L);
    }


    // TEST 4: CREATE PACKAGE

    @Test
    void testCreatePackage() {

        TravelPackage travelPackage = new TravelPackage();
        travelPackage.setPackageId(1L);
        travelPackage.setDestination("Goa");
        travelPackage.setPrice(15000.0);
        travelPackage.setAvailability(20);

        when(repository.save(travelPackage))
                .thenReturn(travelPackage);

        TravelPackage result =
                service.createPackage(travelPackage);

        assertNotNull(result);
        assertEquals("Goa", result.getDestination());
        assertEquals(15000.0, result.getPrice());

        verify(repository).save(travelPackage);
    }


    // TEST 5: UPDATE EXISTING PACKAGE

    @Test
    void testUpdatePackage() {

        TravelPackage existing = new TravelPackage();
        existing.setPackageId(1L);
        existing.setPackageName("Old Package");
        existing.setDestination("Goa");
        existing.setDescription("Old Description");
        existing.setPrice(10000.0);
        existing.setAvailability(10);
        existing.setTotalDays(3);
        existing.setImage("old.jpg");

        TravelPackage updated = new TravelPackage();
        updated.setPackageName("New Package");
        updated.setDestination("Kerala");
        updated.setDescription("New Description");
        updated.setPrice(20000.0);
        updated.setAvailability(15);
        updated.setTotalDays(5);
        updated.setImage("new.jpg");

        when(repository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(repository.save(any(TravelPackage.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TravelPackage result =
                service.updatePackage(1L, updated);

        assertNotNull(result);
        assertEquals("New Package", result.getPackageName());
        assertEquals("Kerala", result.getDestination());
        assertEquals("New Description", result.getDescription());
        assertEquals(20000.0, result.getPrice());
        assertEquals(15, result.getAvailability());
        assertEquals(5, result.getTotalDays());
        assertEquals("new.jpg", result.getImage());

        verify(repository).findById(1L);
        verify(repository).save(existing);
    }


    // TEST 6: UPDATE NON-EXISTING PACKAGE

    @Test
    void testUpdatePackageNotFound() {

        TravelPackage updated = new TravelPackage();
        updated.setDestination("Kerala");

        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        TravelPackage result =
                service.updatePackage(99L, updated);

        assertNull(result);

        verify(repository).findById(99L);

        verify(repository, never())
                .save(any(TravelPackage.class));
    }


    // TEST 7: DELETE EXISTING PACKAGE

    @Test
    void testDeletePackage() {

        when(repository.existsById(1L))
                .thenReturn(true);

        boolean result = service.deletePackage(1L);

        assertTrue(result);

        verify(repository).existsById(1L);
        verify(repository).deleteById(1L);
    }


    // TEST 8: DELETE NON-EXISTING PACKAGE

    @Test
    void testDeletePackageNotFound() {

        when(repository.existsById(99L))
                .thenReturn(false);

        boolean result = service.deletePackage(99L);

        assertFalse(result);

        verify(repository).existsById(99L);

        verify(repository, never())
                .deleteById(99L);
    }


    // TEST 9: DECREASE AVAILABILITY SUCCESSFULLY

    @Test
    void testDecreaseAvailability() {

        TravelPackage travelPackage = new TravelPackage();

        travelPackage.setPackageId(2L);
        travelPackage.setDestination("Goa");
        travelPackage.setPrice(15000.0);
        travelPackage.setAvailability(21);

        when(repository.findById(2L))
                .thenReturn(Optional.of(travelPackage));

        when(repository.save(any(TravelPackage.class)))
                .thenReturn(travelPackage);

        TravelPackage result =
                service.decreaseAvailability(2L);

        assertEquals(20, result.getAvailability());

        verify(repository).findById(2L);
        verify(repository).save(travelPackage);
    }


    // TEST 10: DECREASE AVAILABILITY WHEN PACKAGE NOT FOUND

    @Test
    void testDecreaseAvailabilityWhenPackageNotFound() {

        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.decreaseAvailability(99L)
        );

        assertEquals("Package not found", exception.getMessage());

        verify(repository).findById(99L);

        verify(repository, never())
                .save(any(TravelPackage.class));
    }


    // TEST 11: DECREASE AVAILABILITY WHEN STOCK IS ZERO

    @Test
    void testDecreaseAvailabilityWhenNoAvailability() {

        TravelPackage travelPackage = new TravelPackage();

        travelPackage.setPackageId(2L);
        travelPackage.setDestination("Goa");
        travelPackage.setAvailability(0);

        when(repository.findById(2L))
                .thenReturn(Optional.of(travelPackage));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.decreaseAvailability(2L)
        );

        assertEquals(
                "Package is not available",
                exception.getMessage()
        );

        verify(repository).findById(2L);

        verify(repository, never())
                .save(any(TravelPackage.class));
    }


    // TEST 12: DECREASE AVAILABILITY WHEN STOCK IS NULL

    @Test
    void testDecreaseAvailabilityWhenAvailabilityIsNull() {

        TravelPackage travelPackage = new TravelPackage();

        travelPackage.setPackageId(3L);
        travelPackage.setDestination("Hyderabad");
        travelPackage.setAvailability(null);

        when(repository.findById(3L))
                .thenReturn(Optional.of(travelPackage));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.decreaseAvailability(3L)
        );

        assertEquals(
                "Package is not available",
                exception.getMessage()
        );

        verify(repository).findById(3L);

        verify(repository, never())
                .save(any(TravelPackage.class));
    }


    // TEST 13: INCREASE AVAILABILITY (SAGA ROLLBACK RESTITUTION)

    @Test
    void testIncreaseAvailability() {

        TravelPackage travelPackage = new TravelPackage();
        travelPackage.setPackageId(2L);
        travelPackage.setAvailability(10);

        when(repository.findById(2L))
                .thenReturn(Optional.of(travelPackage));

        when(repository.save(any(TravelPackage.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        TravelPackage result = service.increaseAvailability(2L);

        assertNotNull(result);
        assertEquals(11, result.getAvailability());

        verify(repository).findById(2L);
        verify(repository).save(travelPackage);
    }

}
