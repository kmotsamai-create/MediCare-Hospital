import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

/**
 * JUnit 4 tests for HospitalService.
 * Covers Feature 5: Unit Testing requirements.
 */
public class HospitalServiceTest {

    private HospitalService service;

    @Before
    public void setUp() {
        service = new HospitalService();
    }

    // ---------------- Patient registration ----------------

    @Test
    public void testRegisterPatient_success() throws Exception {
        Patient p = service.registerPatient("P001", "John", "Smith", 45,
                "Male", "Flu", PatientCategory.OUTPATIENT);

        assertNotNull(p);
        assertEquals("P001", p.getPatientId());
        assertEquals(1, service.getTotalRegisteredPatients());
    }

    @Test
    public void testRegisterPatient_duplicateIdThrows() throws Exception {
        service.registerPatient("P001", "John", "Smith", 45,
                "Male", "Flu", PatientCategory.OUTPATIENT);

        assertThrows(DuplicatePatientException.class, () ->
                service.registerPatient("P001", "Jane", "Doe", 30,
                        "Female", "Cold", PatientCategory.EMERGENCY));
    }

    @Test
    public void testRegisterInpatient_createsInpatientInstance() throws Exception {
        Patient p = service.registerPatient("P002", "Mary", "Jones", 60,
                "Female", "Pneumonia", PatientCategory.INPATIENT);

        assertTrue(p instanceof Inpatient);
        assertEquals(PatientCategory.INPATIENT, p.getCategory());
    }

    // ---------------- Search ----------------

    @Test
    public void testSearchPatient_found() throws Exception {
        service.registerPatient("P003", "Tom", "Brown", 25,
                "Male", "Sprain", PatientCategory.OUTPATIENT);

        Patient found = service.searchPatient("P003");
        assertEquals("Brown", found.getLastName());
    }

    @Test
    public void testSearchPatient_notFoundThrows() {
        assertThrows(PatientNotFoundException.class, () -> service.searchPatient("NOPE"));
    }

    // ---------------- Update ----------------

    @Test
    public void testUpdatePatient_success() throws Exception {
        service.registerPatient("P004", "Sam", "Green", 33,
                "Male", "Fracture", PatientCategory.OUTPATIENT);

        service.updatePatient("P004", "Samuel", "Green", 34, "Male", "Healed fracture");

        Patient updated = service.searchPatient("P004");
        assertEquals("Samuel", updated.getFirstName());
        assertEquals(34, updated.getAge());
        assertEquals("Healed fracture", updated.getMedicalCondition());
    }

    @Test
    public void testUpdatePatient_notFoundThrows() {
        assertThrows(PatientNotFoundException.class, () ->
                service.updatePatient("GHOST", "A", "B", 1, "M", "None"));
    }

    // ---------------- Delete ----------------

    @Test
    public void testDeletePatient_success() throws Exception {
        service.registerPatient("P005", "Ann", "White", 40,
                "Female", "Migraine", PatientCategory.OUTPATIENT);

        service.deletePatient("P005");

        assertEquals(0, service.getTotalRegisteredPatients());
        assertThrows(PatientNotFoundException.class, () -> service.searchPatient("P005"));
    }

    @Test
    public void testDeletePatient_releasesBedIfInpatient() throws Exception {
        service.registerPatient("P006", "Ben", "Black", 50,
                "Male", "Surgery recovery", PatientCategory.INPATIENT);
        service.allocateBed("P006");

        assertEquals(1, service.getTotalOccupiedBeds());

        service.deletePatient("P006");

        assertEquals(0, service.getTotalOccupiedBeds());
    }

    // ---------------- Bed allocation ----------------

    @Test
    public void testAllocateBed_success() throws Exception {
        service.registerPatient("P007", "Carl", "Grey", 55,
                "Male", "Diabetes", PatientCategory.INPATIENT);

        Bed bed = service.allocateBed("P007");

        assertNotNull(bed);
        assertTrue(bed.isOccupied());
        assertEquals(1, service.getTotalOccupiedBeds());
    }

    @Test
    public void testAllocateBed_nonInpatientThrows() throws Exception {
        service.registerPatient("P008", "Dana", "Lee", 22,
                "Female", "Checkup", PatientCategory.OUTPATIENT);

        assertThrows(BedNotAvailableException.class, () -> service.allocateBed("P008"));
    }

    @Test
    public void testAllocateBed_whenNoBedsAvailableThrows() throws Exception {
        // Fill all 20 beds
        for (int i = 1; i <= 20; i++) {
            String id = "F" + i;
            service.registerPatient(id, "First" + i, "Last" + i, 30,
                    "Male", "Condition", PatientCategory.INPATIENT);
            service.allocateBed(id);
        }
        assertEquals(0, service.getWard().countAvailableBeds());

        // 21st inpatient should fail to get a bed
        service.registerPatient("P021", "Extra", "Patient", 30,
                "Male", "Condition", PatientCategory.INPATIENT);

        assertThrows(BedNotAvailableException.class, () -> service.allocateBed("P021"));
    }

    @Test
    public void testAllocateBed_alreadyOccupiedBedThrowsOnSecondAllocation() throws Exception {
        service.registerPatient("P009", "Eve", "Adams", 29,
                "Female", "Asthma", PatientCategory.INPATIENT);
        service.allocateBed("P009");

        // trying to allocate a bed again for the same (already-bedded) patient must fail
        assertThrows(BedNotAvailableException.class, () -> service.allocateBed("P009"));
    }

    // ---------------- Bed release ----------------

    @Test
    public void testReleaseBed_success() throws Exception {
        service.registerPatient("P010", "Finn", "Hall", 38,
                "Male", "Injury", PatientCategory.INPATIENT);
        service.allocateBed("P010");

        service.releaseBed("P010");

        assertEquals(0, service.getTotalOccupiedBeds());
        assertEquals(Ward.TOTAL_BEDS, service.getWard().countAvailableBeds());
    }

    // ---------------- Sorting ----------------

    @Test
    public void testSortBySurname() throws Exception {
        service.registerPatient("P011", "Zed", "Zebra", 20, "Male", "None", PatientCategory.OUTPATIENT);
        service.registerPatient("P012", "Amy", "Apple", 20, "Female", "None", PatientCategory.OUTPATIENT);
        service.registerPatient("P013", "Mia", "Mango", 20, "Female", "None", PatientCategory.OUTPATIENT);

        List<Patient> sorted = service.sortBySurname();

        assertEquals("Apple", sorted.get(0).getLastName());
        assertEquals("Mango", sorted.get(1).getLastName());
        assertEquals("Zebra", sorted.get(2).getLastName());
    }

    @Test
    public void testSortByPatientId() throws Exception {
        service.registerPatient("P020", "A", "One", 20, "Male", "None", PatientCategory.OUTPATIENT);
        service.registerPatient("P005", "B", "Two", 20, "Male", "None", PatientCategory.OUTPATIENT);
        service.registerPatient("P099", "C", "Three", 20, "Male", "None", PatientCategory.OUTPATIENT);

        List<Patient> sorted = service.sortByPatientId();

        assertEquals("P005", sorted.get(0).getPatientId());
        assertEquals("P020", sorted.get(1).getPatientId());
        assertEquals("P099", sorted.get(2).getPatientId());
    }

    // ---------- helper: JUnit 4 has no assertThrows before 4.13, so provide our own ----------
    private interface ThrowingRunnable {
        void run() throws Exception;
    }

    private static void assertThrows(Class<? extends Exception> expected, ThrowingRunnable runnable) {
        try {
            runnable.run();
            fail("Expected exception " + expected.getSimpleName() + " was not thrown.");
        } catch (Exception e) {
            assertTrue("Expected " + expected.getSimpleName() + " but got " + e.getClass().getSimpleName(),
                    expected.isInstance(e));
        }
    }
}
