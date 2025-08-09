package com.university;

import com.university.dao.CourseDAO;
import com.university.dao.EnrollmentDAO;
import com.university.dao.StudentDAO;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ConsoleMenu {
    private final StudentDAO studentDAO = new StudentDAO();
    private final CourseDAO courseDAO = new CourseDAO();
    private final EnrollmentDAO enrollmentDAO = new EnrollmentDAO();
    private final Scanner in = new Scanner(System.in);

    public void run() {
        System.out.println("===== University Course Registration (CLI) =====");
        while (true) {
            try {
                System.out.println("""
                                    
                                    1) Add student
                                    2) Add course
                                    3) Enroll student into course
                                    4) List a student's courses
                                    5) List all courses with counts (LEFT JOIN)
                                    0) Exit
                                    """);
                System.out.print("Choose: ");
                String choice = in.nextLine().trim();

                switch (choice) {
                    case "1" -> addStudent();
                    case "2" -> addCourse();
                    case "3" -> enrollStudent();
                    case "4" -> listStudentCourses();
                    case "5" -> listCoursesWithCounts();
                    case "0" -> { System.out.println("Bye!"); return; }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
                e.printStackTrace(System.out);
            }
        }
    }

    private void addStudent() throws SQLException {
        System.out.print("Student name: ");
        String name = in.nextLine().trim();
        System.out.print("Student email: ");
        String email = in.nextLine().trim();

        var existing = studentDAO.findIdByEmail(email);
        if (existing.isPresent()) {
            System.out.println("❌ Email already exists. student_id=" + existing.get());
            return;
        }
        int id = studentDAO.create(name, email);
        System.out.println("✅ Student created with id: " + id);
    }

    private void addCourse() throws SQLException {
        System.out.print("Course title: ");
        String title = in.nextLine().trim();
        System.out.print("Department: ");
        String dept = in.nextLine().trim();

        // Uses UNIQUE(title, department) + upsert returning id
        int id = courseDAO.createOrGet(title, dept);
        System.out.println("✅ Course id: " + id + " (existing or created)");
    }

    private void enrollStudent() throws SQLException {
        int studentId = askInt("Student ID: ");
        int courseId  = askInt("Course ID: ");

        int r = enrollmentDAO.enrollIfNotExists(studentId, courseId);
        if (r == 1) System.out.println("✅ Enrolled.");
        else System.out.println("ℹ️ Already enrolled (skipped).");
    }

    private void listStudentCourses() throws SQLException {
        System.out.print("Student email: ");
        String email = in.nextLine().trim();
        var courses = studentDAO.coursesByStudentEmail(email);
        if (courses.isEmpty()) System.out.println("No courses found for: " + email);
        else {
            System.out.println("Courses for " + email + ":");
            courses.forEach(c -> System.out.println(" - " + c));
        }
    }

    private void listCoursesWithCounts() throws SQLException {
        var list = courseDAO.coursesWithCounts();
        if (list.isEmpty()) {
            System.out.println("No courses.");
            return;
        }
        System.out.println("course_id | title                | count");
        System.out.println("---------------------------------------------");
        for (var cc : list) {
            System.out.printf("%9d | %-20s | %5d%n", cc.courseId(), cc.title(), cc.count());
        }

        // Bonus: HAVING example (>= 1)
        Map<String,Integer> popular = courseDAO.coursesWithMinEnrollment(1);
        System.out.println("\n(HAVING) Courses with >= 1 student: " + popular);
    }

    private int askInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String s = in.nextLine().trim();
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}

