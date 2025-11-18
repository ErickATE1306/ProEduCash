CREATE TABLE user_account (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(100),
  email VARCHAR(150),
  full_name VARCHAR(200),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE course (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(255),
  description TEXT,
  price DECIMAL(10,2),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE lesson (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(255),
  content TEXT,
  course_id BIGINT,
  CONSTRAINT fk_lesson_course FOREIGN KEY (course_id) REFERENCES course(id) ON DELETE CASCADE
);

CREATE TABLE enrollment (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  student_id BIGINT,
  course_id BIGINT,
  enrolled_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  status VARCHAR(50),
  CONSTRAINT fk_enroll_student FOREIGN KEY (student_id) REFERENCES user_account(id),
  CONSTRAINT fk_enroll_course FOREIGN KEY (course_id) REFERENCES course(id)
);

CREATE TABLE payment (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  student_id BIGINT,
  course_id BIGINT,
  amount DECIMAL(10,2),
  paid_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  method VARCHAR(50),
  CONSTRAINT fk_payment_student FOREIGN KEY (student_id) REFERENCES user_account(id),
  CONSTRAINT fk_payment_course FOREIGN KEY (course_id) REFERENCES course(id)
);

INSERT INTO user_account (username, email, full_name) VALUES ('student1','stu1@example.com','Student One');
INSERT INTO course (title, description, price) VALUES ('Intro to Java','Curso básico de Java',49.99);
