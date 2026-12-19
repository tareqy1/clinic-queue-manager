/**
 * Small example showing the ClinicManager API.
 * Compile and run from the src folder:
 *   javac *.java && java Demo
 */
public class Demo {
    public static void main(String[] args) {
        ClinicManager clinic = new ClinicManager();

        clinic.doctorEnter("D1");
        clinic.doctorEnter("D2");
        clinic.doctorEnter("D3");

        clinic.patientEnter("D1", "P1");
        clinic.patientEnter("D1", "P2");
        clinic.patientEnter("D1", "P3");
        clinic.patientEnter("D2", "P4");

        System.out.println("Next patient for D1:        " + clinic.nextPatient("D1"));       // P1
        System.out.println("P4 is waiting for:          " + clinic.waitingForDoctor("P4"));  // D2
        System.out.println("Doctors with load in [1,3]: " + clinic.numDoctorsWithLoadInRange(1, 3)); // 2
        System.out.println("Average load in [0,3]:      " + clinic.averageLoadWithinRange(0, 3));    // (3+1+0)/3 = 1

        clinic.patientLeaveEarly("P2");
        System.out.println("D1 served:                  " + clinic.nextPatientLeave("D1"));  // P1
        System.out.println("Patients left with D1:      " + clinic.numPatients("D1"));       // 1
    }
}
