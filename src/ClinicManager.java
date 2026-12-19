public class ClinicManager {

    public static final String MIN_ID = "";
    public static final String MAX_ID = "\uFFFF\uFFFF\uFFFF\uFFFF";

    // Internal domain objects: Doctor / Patient / Waiting list

    private static class PatientNode {
        Patient patient;
        PatientNode prev, next;
    }

    private static class Doctor {
        String id;
        PatientNode head, tail;
        int load; // number of waiting patients
    }

    private static class Patient {
        String id;
        Doctor doctor;
        PatientNode node;
    }

    private final TwoThreeTree doctorsById;
    private final TwoThreeTree patientsById;
    private final TwoThreeTree doctorsByLoad;

    // CONSTRUCTOR
    // Constructor is O(1) because it just creates 3 trees and each tree Init() is constant.
    public ClinicManager() {
        doctorsById = new TwoThreeTree(MIN_ID, MAX_ID);
        patientsById = new TwoThreeTree(MIN_ID, MAX_ID);

        // Sentinels for load keys: (MIN_INT, MIN_ID) and (MAX_INT, MAX_ID)
        doctorsByLoad = new TwoThreeTree(
                new LoadKey(Integer.MIN_VALUE, MIN_ID),
                new LoadKey(Integer.MAX_VALUE, MAX_ID)
        );
    }

    // Time: O(log D)
    public void doctorEnter(String doctorId) {
        if (doctorId == null) throw new IllegalArgumentException();
        if (doctorsById.get(doctorId) != null) throw new IllegalArgumentException();

        Doctor d = new Doctor();
        d.id = doctorId;
        d.load = 0;

        doctorsById.put(doctorId, d);
        doctorsByLoad.put(new LoadKey(0, doctorId), null, 1, 0); // leafSum = load=0
    }

    // Time: O(log D)
    public void doctorLeave(String doctorId) {
        if (doctorId == null) throw new IllegalArgumentException();

        Doctor d = (Doctor) doctorsById.get(doctorId);
        if (d == null) throw new IllegalArgumentException();
        if (d.load != 0) throw new IllegalArgumentException();

        doctorsById.delete(doctorId);
        doctorsByLoad.delete(new LoadKey(0, doctorId));
    }

    // Time: O(log D + log P)
    public void patientEnter(String doctorId, String patientId) {
        if (doctorId == null || patientId == null) throw new IllegalArgumentException();
        if (patientsById.get(patientId) != null) throw new IllegalArgumentException();

        Doctor d = (Doctor) doctorsById.get(doctorId);
        if (d == null) throw new IllegalArgumentException();

        Patient p = new Patient();
        p.id = patientId;
        p.doctor = d;

        PatientNode node = new PatientNode();
        node.patient = p;
        p.node = node;

        // O(1) enqueue
        if (d.tail == null) {
            d.head = d.tail = node;
        } else {
            node.prev = d.tail;
            d.tail.next = node;
            d.tail = node;
        }

        int oldLoad = d.load;
        d.load = oldLoad + 1;

        doctorsByLoad.delete(new LoadKey(oldLoad, d.id));
        doctorsByLoad.put(new LoadKey(d.load, d.id), null, 1, d.load);

        patientsById.put(patientId, p);
    }

    // Time: O(log D + log P)
    public String nextPatientLeave(String doctorId) {
        if (doctorId == null) throw new IllegalArgumentException();
        Doctor d = (Doctor) doctorsById.get(doctorId);
        if (d == null || d.head == null) throw new IllegalArgumentException();

        PatientNode node = d.head;
        Patient p = node.patient;

        // O(1) dequeue
        d.head = node.next;
        if (d.head != null) d.head.prev = null;
        else d.tail = null;

        int oldLoad = d.load;
        d.load = oldLoad - 1;
        doctorsByLoad.delete(new LoadKey(oldLoad, d.id));
        doctorsByLoad.put(new LoadKey(d.load, d.id), null, 1, d.load);

        patientsById.delete(p.id);
        return p.id;
    }

    // Time: O(log D + log P)
    public void patientLeaveEarly(String patientId) {
        if (patientId == null) throw new IllegalArgumentException();

        Patient p = (Patient) patientsById.get(patientId);
        if (p == null) throw new IllegalArgumentException();

        Doctor d = p.doctor;
        PatientNode node = p.node;

        // O(1) remove from doubly linked list
        if (node.prev != null) node.prev.next = node.next;
        else d.head = node.next;

        if (node.next != null) node.next.prev = node.prev;
        else d.tail = node.prev;

        int oldLoad = d.load;
        d.load = oldLoad - 1;
        doctorsByLoad.delete(new LoadKey(oldLoad, d.id));
        doctorsByLoad.put(new LoadKey(d.load, d.id), null, 1, d.load);

        patientsById.delete(patientId);
    }

    // Time: O(log D)
    public int numPatients(String doctorId) {
        if (doctorId == null) throw new IllegalArgumentException();
        Doctor d = (Doctor) doctorsById.get(doctorId);
        if (d == null) throw new IllegalArgumentException();
        return d.load;
    }

    // Time: O(log D)
    public String nextPatient(String doctorId) {
        if (doctorId == null) throw new IllegalArgumentException();
        Doctor d = (Doctor) doctorsById.get(doctorId);
        if (d == null || d.head == null) throw new IllegalArgumentException();
        return d.head.patient.id;
    }

    // Time: O(log P)
    public String waitingForDoctor(String patientId) {
        if (patientId == null) throw new IllegalArgumentException();
        Patient p = (Patient) patientsById.get(patientId);
        if (p == null) throw new IllegalArgumentException();
        return p.doctor.id;
    }

    // Time: O(log D)
    public int numDoctorsWithLoadInRange(int a, int b) {
        if (a > b) return 0;
        if (b < 0) return 0;
        if (a < 0) a = 0;

        LoadStats sB = doctorsByLoad.BoundStats(new LoadKey(b, MAX_ID));
        LoadStats sA = doctorsByLoad.BoundStats(new LoadKey(a - 1, MAX_ID));
        return (int) (sB.count - sA.count);
    }

    // Time: O(log D)
    public int averageLoadWithinRange(int a, int b) {
        if (a > b) return 0;
        if (b < 0) return 0;
        if (a < 0) a = 0;

        LoadStats sB = doctorsByLoad.BoundStats(new LoadKey(b, MAX_ID));
        LoadStats sA = doctorsByLoad.BoundStats(new LoadKey(a - 1, MAX_ID));

        long count = sB.count - sA.count;
        long sum = sB.sumLoads - sA.sumLoads;
        if (count == 0) return 0;
        return (int) (sum / count);
    }
}
