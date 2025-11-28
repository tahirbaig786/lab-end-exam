import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

class Student {
    private int studentId;
    private String name;
    private String rollNo;

    public Student(int studentId, String name, String rollNo) {
        this.studentId = studentId;
        this.name = name;
        this.rollNo = rollNo;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    public String getRollNo() {
        return rollNo;
    }

    @Override
    public String toString() {
        return "ID: " + studentId + " | Roll No: " + rollNo + " | Name: " + name;
    }
}

class AttendanceRecord {
    private int studentId;
    private String date;   // format: YYYY-MM-DD (string for simplicity)
    private String status; // "P" or "A"

    public AttendanceRecord(int studentId, String date, String status) {
        this.studentId = studentId;
        this.date = date;
        this.status = status;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getDate() {
        return date;
    }

    public String getStatus() {
        return status;
    }
}

public class AttendanceApp {

    private static List<Student> students = new ArrayList<>();
    private static List<AttendanceRecord> attendanceRecords = new ArrayList<>();
    private static Scanner scanner = new Scanner(System.in);
    private static int nextStudentId = 1;

    public static void main(String[] args) {
        int choice;
        do {
            printMenu();
            choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    addStudent();
                    break;
                case 2:
                    listStudents();
                    break;
                case 3:
                    markAttendance();
                    break;
                case 4:
                    viewAttendanceForDate();
                    break;
                case 5:
                    viewAttendanceForStudent();
                    break;
                case 0:
                    System.out.println("Exiting... Thank you!");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }

            System.out.println();
        } while (choice != 0);
    }

    private static void printMenu() {
        System.out.println("===== CLASSROOM ATTENDANCE APP =====");
        System.out.println("1. Add Student");
        System.out.println("2. List All Students");
        System.out.println("3. Mark Attendance for a Date");
        System.out.println("4. View Attendance (by Date)");
        System.out.println("5. View Attendance (by Student)");
        System.out.println("0. Exit");
        System.out.println("====================================");
    }

    // ---- Student Functions ----

    private static void addStudent() {
        System.out.println("----- Add New Student -----");
        System.out.print("Enter student name: ");
        String name = scanner.nextLine();

        System.out.print("Enter roll number: ");
        String rollNo = scanner.nextLine();

        Student student = new Student(nextStudentId++, name, rollNo);
        students.add(student);

        System.out.println("Student added successfully!");
        System.out.println(student);
    }

    private static void listStudents() {
        System.out.println("----- Student List -----");
        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }
        for (Student s : students) {
            System.out.println(s);
        }
    }

    // ---- Attendance Functions ----

    private static void markAttendance() {
        if (students.isEmpty()) {
            System.out.println("No students available. Please add students first.");
            return;
        }

        System.out.println("----- Mark Attendance -----");
        System.out.print("Enter date (YYYY-MM-DD): ");
        String date = scanner.nextLine();

        // Remove previous attendance for that date (if any)
        attendanceRecords.removeIf(record -> record.getDate().equals(date));

        for (Student s : students) {
            System.out.print("Mark attendance for " + s.getRollNo() + " - " + s.getName() + " (P/A): ");
            String status = scanner.nextLine().trim().toUpperCase();

            if (!status.equals("P") && !status.equals("A")) {
                System.out.println("Invalid input. Marking Absent by default.");
                status = "A";
            }

            AttendanceRecord record = new AttendanceRecord(s.getStudentId(), date, status);
            attendanceRecords.add(record);
        }

        System.out.println("Attendance marked for date: " + date);
    }

    private static void viewAttendanceForDate() {
        System.out.println("----- View Attendance by Date -----");
        System.out.print("Enter date (YYYY-MM-DD): ");
        String date = scanner.nextLine();

        boolean found = false;
        for (Student s : students) {
            String status = getStatusForStudentOnDate(s.getStudentId(), date);
            if (status != null) {
                if (!found) {
                    System.out.println("Attendance for date: " + date);
                    found = true;
                }
                System.out.println(s.getRollNo() + " - " + s.getName() + " : " + status);
            }
        }

        if (!found) {
            System.out.println("No attendance found for this date.");
        }
    }

    private static void viewAttendanceForStudent() {
        System.out.println("----- View Attendance by Student -----");
        if (students.isEmpty()) {
            System.out.println("No students available.");
            return;
        }

        listStudents();
        int studentId = readInt("Enter Student ID to view attendance: ");

        Student student = findStudentById(studentId);
        if (student == null) {
            System.out.println("Student not found.");
            return;
        }

        System.out.println("Attendance for: " + student.getName() + " (" + student.getRollNo() + ")");
        boolean found = false;
        int presentCount = 0;
        int total = 0;

        for (AttendanceRecord record : attendanceRecords) {
            if (record.getStudentId() == studentId) {
                found = true;
                total++;
                if (record.getStatus().equals("P")) {
                    presentCount++;
                }
                System.out.println("Date: " + record.getDate() + " | Status: " + record.getStatus());
            }
        }

        if (!found) {
            System.out.println("No attendance records found for this student.");
        } else {
            double percentage = (total == 0) ? 0 : (presentCount * 100.0 / total);
            System.out.printf("Total Classes: %d | Present: %d | Attendance: %.2f%%\n",
                    total, presentCount, percentage);
        }
    }

    // ---- Helper Methods ----

    private static String getStatusForStudentOnDate(int studentId, String date) {
        for (AttendanceRecord record : attendanceRecords) {
            if (record.getStudentId() == studentId && record.getDate().equals(date)) {
                return record.getStatus();
            }
        }
        return null;
    }

    private static Student findStudentById(int studentId) {
        for (Student s : students) {
            if (s.getStudentId() == studentId) {
                return s;
            }
        }
        return null;
    }

    private static int readInt(String message) {
        while (true) {
            try {
                System.out.print(message);
                String line = scanner.nextLine();
                return Integer.parseInt(line.trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}
