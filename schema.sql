USE university_db;

-- 1. Students table
CREATE TABLE students (
                          id INT PRIMARY KEY AUTO_INCREMENT,
                          name VARCHAR(100) NOT NULL,
                          email VARCHAR(100) NOT NULL UNIQUE
);

-- 2. Courses table
CREATE TABLE courses (
                         id INT PRIMARY KEY AUTO_INCREMENT,
                         title VARCHAR(100) NOT NULL,
                         department VARCHAR(100) NOT NULL,
                         CONSTRAINT uq_course_title_dept UNIQUE (title, department)
);

-- 3. Instructors table
CREATE TABLE instructors (
                             id INT PRIMARY KEY AUTO_INCREMENT,
                             name VARCHAR(100) NOT NULL,
                             department VARCHAR(100) NOT NULL
);

-- 4. Junction table for course-instructors (M:N)
CREATE TABLE course_instructors (
                                    course_id INT NOT NULL,
                                    instructor_id INT NOT NULL,
                                    PRIMARY KEY (course_id, instructor_id),
                                    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
                                    FOREIGN KEY (instructor_id) REFERENCES instructors(id) ON DELETE CASCADE
);

-- 5. Enrollments table (M:N between students and courses)
CREATE TABLE enrollments (
                             student_id INT NOT NULL,
                             course_id INT NOT NULL,
                             enrolled_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                             PRIMARY KEY (student_id, course_id),
                             FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
                             FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE
);

-- 6. Trigger to auto-update enrolled_at on insert
DELIMITER //
CREATE TRIGGER set_enrollment_time
    BEFORE INSERT ON enrollments
    FOR EACH ROW
BEGIN
    SET NEW.enrolled_at = CURRENT_TIMESTAMP;
END;
//
DELIMITER ;

-- 7. Helpful indexes for performance
CREATE INDEX idx_student_email ON students(email);
CREATE INDEX idx_course_title ON courses(title);
