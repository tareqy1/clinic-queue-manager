# Clinic Queue Manager — Augmented 2–3 Trees in Java

A clinic management system that tracks doctors, patients and waiting queues, and answers **workload range queries in logarithmic time**. It is built from scratch on custom balanced 2–3 trees and doubly linked lists, with no Java collections.

Data Structures course project · Team of 2 · Grade: **100/100**

## What it does

| Operation | Description | Time |
|---|---|---|
| `doctorEnter(d)` / `doctorLeave(d)` | Add or remove a doctor | O(log D) |
| `patientEnter(d, p)` | Add a patient to the end of a doctor's queue | O(log D + log P) |
| `nextPatientLeave(d)` | Serve the first patient in a doctor's queue | O(log D + log P) |
| `patientLeaveEarly(p)` | Remove a patient from anywhere in a queue | O(log D + log P) |
| `nextPatient(d)` / `numPatients(d)` | Look at a doctor's queue | O(log D) |
| `waitingForDoctor(p)` | Find which doctor a patient is waiting for | O(log P) |
| `numDoctorsWithLoadInRange(a, b)` | Count doctors with between *a* and *b* waiting patients | **O(log D)** |
| `averageLoadWithinRange(a, b)` | Average load of those doctors | **O(log D)** |

*D = number of doctors, P = number of patients.*

## Design

Three 2–3 trees are kept in sync:

- **Doctors by ID** — each doctor holds a doubly linked list of waiting patients (O(1) enqueue, dequeue and removal from the middle).
- **Patients by ID** — each patient points to its own list node and its doctor, so leaving early never needs a scan.
- **Doctors by (load, ID)** — an **augmented** tree. Every internal node stores the number of doctors in its subtree and the sum of their loads.

The augmentation is what makes range queries fast. A single root-to-leaf walk (`BoundStats`) collects the count and load sum of every doctor with load ≤ *k*. A query on [*a*, *b*] is the difference of two such walks, so it never visits doctors one by one. When a doctor's load changes, their key is deleted and reinserted, and the subtree totals are updated along the path during insertion, splitting, borrowing and merging.

## My role

I designed the overall solution. I proposed the augmented load tree in place of the data structure first considered for range queries. I also planned how the three indexes stay in sync, and integrated and tested the components.

## Run it

```bash
cd src
javac *.java
java Demo
```

## Files

| File | Purpose |
|---|---|
| `ClinicManager.java` | Public API and the doctor / patient / queue logic |
| `TwoThreeTree.java` | Generic 2–3 tree: search, insert with split, delete with borrow/merge, and the augmented `BoundStats` prefix query |
| `Node.java` | Tree node with subtree count and load-sum fields |
| `LoadKey.java` | Composite key ordered by (load, doctor ID) |
| `LoadStats.java` | (count, sum) result of a prefix query |
| `Demo.java` | Small usage example |
