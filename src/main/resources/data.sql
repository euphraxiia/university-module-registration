-- Sample data for testing the University Module Registration system
-- This file is loaded automatically by Spring Boot in the dev profile

-- Lecturers
INSERT INTO lecturers (staff_number, first_name, last_name, email, department) VALUES
    ('L001', 'Johan', 'van der Merwe', 'johan@university.ac.za', 'Computer Science'),
    ('L002', 'Lerato', 'Molefe', 'lerato@university.ac.za', 'Mathematics'),
    ('L003', 'Pieter', 'Botha', 'pieter@university.ac.za', 'Computer Science'),
    ('L004', 'Nomsa', 'Dlamini', 'nomsa@university.ac.za', 'Information Science');

-- Students
INSERT INTO students (student_number, first_name, last_name, email, current_level, max_credits_per_semester, version) VALUES
    ('u12345678', 'Thabo', 'Mokoena', 'thabo@tuks.co.za', 'SECOND_YEAR', 72, 0),
    ('u23456789', 'Naledi', 'Khumalo', 'naledi@tuks.co.za', 'THIRD_YEAR', 72, 0),
    ('u34567890', 'James', 'Pretorius', 'james@tuks.co.za', 'FIRST_YEAR', 72, 0),
    ('u45678901', 'Zanele', 'Sithole', 'zanele@tuks.co.za', 'SECOND_YEAR', 80, 0);

-- Modules
INSERT INTO modules (module_code, module_name, credits, level, lecturer_id, max_capacity, current_enrolment, description, semester, year, minimum_grade_requirement, version) VALUES
    ('COS301', 'Software Engineering', 16, 'THIRD_YEAR', 1, 100, 0, 'Advanced software engineering principles and practices', 1, 2026, 50, 0),
    ('COS212', 'Data Structures and Algorithms', 16, 'SECOND_YEAR', 1, 150, 0, 'Fundamental data structures and algorithm design', 1, 2026, 0, 0),
    ('COS226', 'Concurrent Systems', 16, 'SECOND_YEAR', 3, 120, 0, 'Introduction to concurrent and parallel programming', 1, 2026, 0, 0),
    ('MAT201', 'Linear Algebra', 16, 'SECOND_YEAR', 2, 200, 0, 'Matrices, vector spaces, and linear transformations', 1, 2026, 0, 0),
    ('MAT101', 'Calculus', 16, 'FIRST_YEAR', 2, 300, 0, 'Introduction to differential and integral calculus', 1, 2026, 0, 0),
    ('COS110', 'Program Design: Introduction', 16, 'FIRST_YEAR', 3, 250, 0, 'Introduction to programming using Java', 1, 2026, 0, 0),
    ('COS216', 'Netcentric Computer Systems', 16, 'SECOND_YEAR', 4, 130, 0, 'Computer networks and web technologies', 1, 2026, 0, 0),
    ('INF214', 'Database Design', 16, 'SECOND_YEAR', 4, 140, 0, 'Relational database design and SQL', 1, 2026, 0, 0),
    ('COS332', 'Computer Networks', 16, 'THIRD_YEAR', 3, 80, 0, 'Advanced computer networking', 1, 2026, 50, 0),
    ('COS341', 'Compiler Construction', 16, 'THIRD_YEAR', 1, 90, 0, 'Design and implementation of compilers', 1, 2026, 50, 0);

-- Timetable slots
-- COS301: Mon 10:00-12:00 (Lecture), Wed 10:00-12:00 (Lecture)
INSERT INTO timetable (module_id, day_of_week, start_time, end_time, venue, session_type) VALUES
    (1, 'MONDAY', '10:00:00', '12:00:00', 'IT 4-1', 'LECTURE'),
    (1, 'WEDNESDAY', '10:00:00', '12:00:00', 'IT 4-1', 'LECTURE');

-- COS212: Tue 10:00-12:00 (Lecture), Thu 10:00-12:00 (Lecture)
INSERT INTO timetable (module_id, day_of_week, start_time, end_time, venue, session_type) VALUES
    (2, 'TUESDAY', '10:00:00', '12:00:00', 'IT 2-21', 'LECTURE'),
    (2, 'THURSDAY', '10:00:00', '12:00:00', 'IT 2-21', 'LECTURE');

-- COS226: Mon 14:00-16:00 (Lecture), Fri 10:00-12:00 (Lecture)
INSERT INTO timetable (module_id, day_of_week, start_time, end_time, venue, session_type) VALUES
    (3, 'MONDAY', '14:00:00', '16:00:00', 'IT 4-3', 'LECTURE'),
    (3, 'FRIDAY', '10:00:00', '12:00:00', 'IT 4-3', 'LECTURE');

-- MAT201: Tue 08:00-10:00 (Lecture), Thu 08:00-10:00 (Lecture)
INSERT INTO timetable (module_id, day_of_week, start_time, end_time, venue, session_type) VALUES
    (4, 'TUESDAY', '08:00:00', '10:00:00', 'Natural Sciences 1', 'LECTURE'),
    (4, 'THURSDAY', '08:00:00', '10:00:00', 'Natural Sciences 1', 'LECTURE');

-- MAT101: Mon 08:00-10:00 (Lecture), Wed 08:00-10:00 (Lecture)
INSERT INTO timetable (module_id, day_of_week, start_time, end_time, venue, session_type) VALUES
    (5, 'MONDAY', '08:00:00', '10:00:00', 'Aula', 'LECTURE'),
    (5, 'WEDNESDAY', '08:00:00', '10:00:00', 'Aula', 'LECTURE');

-- COS110: Mon 12:00-14:00 (Lecture), Wed 12:00-14:00 (Lecture), Fri 14:00-16:00 (Practical)
INSERT INTO timetable (module_id, day_of_week, start_time, end_time, venue, session_type) VALUES
    (6, 'MONDAY', '12:00:00', '14:00:00', 'IT 2-21', 'LECTURE'),
    (6, 'WEDNESDAY', '12:00:00', '14:00:00', 'IT 2-21', 'LECTURE'),
    (6, 'FRIDAY', '14:00:00', '16:00:00', 'IT Labs', 'PRACTICAL');

-- COS216: Wed 14:00-16:00 (Lecture), Fri 08:00-10:00 (Lecture)
INSERT INTO timetable (module_id, day_of_week, start_time, end_time, venue, session_type) VALUES
    (7, 'WEDNESDAY', '14:00:00', '16:00:00', 'IT 4-4', 'LECTURE'),
    (7, 'FRIDAY', '08:00:00', '10:00:00', 'IT 4-4', 'LECTURE');

-- INF214: Tue 14:00-16:00 (Lecture), Thu 14:00-16:00 (Lecture)
INSERT INTO timetable (module_id, day_of_week, start_time, end_time, venue, session_type) VALUES
    (8, 'TUESDAY', '14:00:00', '16:00:00', 'HB 2-2', 'LECTURE'),
    (8, 'THURSDAY', '14:00:00', '16:00:00', 'HB 2-2', 'LECTURE');

-- COS332: Mon 10:00-12:00 (Lecture) -- Clashes with COS301 on purpose!
INSERT INTO timetable (module_id, day_of_week, start_time, end_time, venue, session_type) VALUES
    (9, 'MONDAY', '10:00:00', '12:00:00', 'IT 4-5', 'LECTURE'),
    (9, 'WEDNESDAY', '14:00:00', '16:00:00', 'IT 4-5', 'LECTURE');

-- COS341: Thu 12:00-14:00 (Lecture), Fri 12:00-14:00 (Lecture)
INSERT INTO timetable (module_id, day_of_week, start_time, end_time, venue, session_type) VALUES
    (10, 'THURSDAY', '12:00:00', '14:00:00', 'IT 2-22', 'LECTURE'),
    (10, 'FRIDAY', '12:00:00', '14:00:00', 'IT 2-22', 'LECTURE');

-- Prerequisites
-- COS301 requires COS212 (min mark 50%)
INSERT INTO prerequisites (module_id, required_module_id, minimum_mark, is_corequisite) VALUES
    (1, 2, 50, false);

-- COS301 requires COS226 (min mark 50%)
INSERT INTO prerequisites (module_id, required_module_id, minimum_mark, is_corequisite) VALUES
    (1, 3, 50, false);

-- COS212 requires COS110 (min mark 50%)
INSERT INTO prerequisites (module_id, required_module_id, minimum_mark, is_corequisite) VALUES
    (2, 6, 50, false);

-- COS332 requires COS216 (min mark 50%)
INSERT INTO prerequisites (module_id, required_module_id, minimum_mark, is_corequisite) VALUES
    (9, 7, 50, false);

-- COS341 requires COS212 (min mark 50%)
INSERT INTO prerequisites (module_id, required_module_id, minimum_mark, is_corequisite) VALUES
    (10, 2, 50, false);

-- MAT201 requires MAT101 (min mark 50%)
INSERT INTO prerequisites (module_id, required_module_id, minimum_mark, is_corequisite) VALUES
    (4, 5, 50, false);
