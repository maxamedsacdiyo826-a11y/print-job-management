public class PrintJobManagement {

        // Represents a single print request
        static class PrintJob {
            private final String jobId;
            private final String studentName;
            private final String documentName;
            private final int pages;

            public PrintJob(String jobId, String studentName, String documentName, int pages) {
                if (studentName == null || studentName.trim().isEmpty()) {
                    throw new IllegalArgumentException("Student name cannot be empty.");
                }
                if (documentName == null || documentName.trim().isEmpty()) {
                    throw new IllegalArgumentException("Document name cannot be empty.");
                }
                if (pages <= 0) {
                    throw new IllegalArgumentException("Number of pages must be a positive whole number.");
                }

                this.jobId = jobId;
                this.studentName = studentName.trim();
                this.documentName = documentName.trim();
                this.pages = pages;
            }

            public String getJobId() {
                return jobId;
            }

            @Override
            public String toString() {
                return String.format("[%s | Student: %s | File: %s | Pages: %d]",
                        jobId, studentName, documentName, pages);
            }
        }

        // Custom Circular Array Queue implementation
        static class CircularPrintQueue {
            private PrintJob[] queue;
            private int front;
            private int count;
            private int capacity;
            private int nextIdNumber;

            public CircularPrintQueue() {
                this.capacity = 4; // Initial capacity of 4
                this.queue = new PrintJob[capacity];
                this.front = 0;
                this.count = 0;
                this.nextIdNumber = 101; // Generates IDs starting from J101
            }

            // Return current number of stored jobs
            public int size() {
                return count;
            }

            // Return true if queue has no elements
            public boolean isEmpty() {
                return count == 0;
            }

            // Return true when size equals capacity
            public boolean isFull() {
                return count == capacity;
            }

            // Helper methods to inspect internal state for testing
            public int getCapacity() {
                return capacity;
            }

            public int getFrontIndex() {
                return front;
            }

            public int getRearIndex() {
                if (isEmpty()) {
                    return -1;
                }
                return (front + count - 1) % capacity;
            }

            // Double the capacity and preserve FIFO order
            public void expandCapacity() {
                int newCapacity = capacity * 2;
                PrintJob[] newQueue = new PrintJob[newCapacity];

                // Copy elements in FIFO order starting from front
                for (int i = 0; i < count; i++) {
                    newQueue[i] = queue[(front + i) % capacity];
                }

                queue = newQueue;
                capacity = newCapacity;
                front = 0; // Reset front to index 0
            }

            // Insert a new job at the rear; expand first if full
            public PrintJob enqueue(String studentName, String documentName, int pages) {
                String jobId = "J" + nextIdNumber;
                PrintJob newJob = new PrintJob(jobId, studentName, documentName, pages);
                nextIdNumber++;

                if (isFull()) {
                    expandCapacity();
                }

                int rear = (front + count) % capacity;
                queue[rear] = newJob;
                count++;
                return newJob;
            }

            // Remove and return the oldest job from the front; handle empty queue
            public PrintJob dequeue() {
                if (isEmpty()) {
                    System.out.println("Queue is empty: No print job to process.");
                    return null;
                }

                PrintJob removedJob = queue[front];
                queue[front] = null; // Clear reference for garbage collection
                front = (front + 1) % capacity;
                count--;

                if (count == 0) {
                    front = 0;
                }

                return removedJob;
            }

            // Display all waiting jobs in FIFO order
            public void displayAll() {
                if (isEmpty()) {
                    System.out.println("Queue is empty (no waiting jobs).");
                    return;
                }

                System.out.println("Waiting Print Jobs (FIFO Order):");
                for (int i = 0; i < count; i++) {
                    int index = (front + i) % capacity;
                    System.out.println("  " + (i + 1) + ". " + queue[index]);
                }
            }
        }

        public static void main(String[] args) {
            CircularPrintQueue printerQueue = new CircularPrintQueue();

            System.out.println("=== STAGE 1: Check New Queue & Dequeue on Empty ===");
            System.out.println("Size: " + printerQueue.size() + " | isEmpty: " + printerQueue.isEmpty());
            printerQueue.dequeue(); // Should safely handle empty queue without crashing
            System.out.println();

            System.out.println("=== STAGE 2: Enqueue J101 to J104 ===");
            printerQueue.enqueue("Warsame", "Assignment.docx", 5);
            printerQueue.enqueue("Amina", "LabReport.pdf", 12);
            printerQueue.enqueue("Hodan", "ResearchPaper.pdf", 20);
            printerQueue.enqueue("Abdi", "Presentation.pptx", 15);
            System.out.println("Size: " + printerQueue.size()
                    + " | isFull: " + printerQueue.isFull()
                    + " | Capacity: " + printerQueue.getCapacity());
            printerQueue.displayAll();
            System.out.println();

            System.out.println("=== STAGE 3: Dequeue Twice ===");
            PrintJob firstPrinted = printerQueue.dequeue();
            PrintJob secondPrinted = printerQueue.dequeue();
            System.out.println("Removed: " + firstPrinted.getJobId() + ", " + secondPrinted.getJobId());
            System.out.println("Size: " + printerQueue.size());
            System.out.println();

            System.out.println("=== STAGE 4: Enqueue J105 and J106 (Wrap-Around) ===");
            printerQueue.enqueue("Fartun", "ThesisDraft.docx", 34);
            printerQueue.enqueue("Liban", "Invoice.pdf", 2);
            System.out.println("Size: " + printerQueue.size()
                    + " | Front index: " + printerQueue.getFrontIndex()
                    + " | Rear index: " + printerQueue.getRearIndex() + " (wrapped)");
            printerQueue.displayAll();
            System.out.println();

            System.out.println("=== STAGE 5: Enqueue J107 (Automatic Capacity Expansion) ===");
            printerQueue.enqueue("Sahra", "Syllabus.pdf", 8);
            System.out.println("Capacity: " + printerQueue.getCapacity()
                    + " | Size: " + printerQueue.size()
                    + " | Front index: " + printerQueue.getFrontIndex()
                    + " | Rear index: " + printerQueue.getRearIndex());
            printerQueue.displayAll();
            System.out.println();

            System.out.println("=== STAGE 6: Display All, Then Dequeue All ===");
            printerQueue.displayAll();
            while (!printerQueue.isEmpty()) {
                PrintJob job = printerQueue.dequeue();
                System.out.println("Printed & removed: " + job.getJobId());
            }
            System.out.println("Size: " + printerQueue.size() + " | isEmpty: " + printerQueue.isEmpty());
            System.out.println();

            System.out.println("=== STAGE 7: Call expandCapacity() Separately ===");
            printerQueue.enqueue("Khadra", "Notes.txt", 4);
            printerQueue.enqueue("Guled", "Diagram.png", 1);
            System.out.println("Before expandCapacity() -> Capacity: " + printerQueue.getCapacity()
                    + " | Size: " + printerQueue.size());
            printerQueue.displayAll();

            printerQueue.expandCapacity();
            System.out.println("After expandCapacity()  -> Capacity: " + printerQueue.getCapacity()
                    + " | Size: " + printerQueue.size());
            printerQueue.displayAll();
        }
    }

