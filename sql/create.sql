DROP DATABASE IF EXISTS gymdb;
CREATE DATABASE gymdb;
USE gymdb;


CREATE TABLE instructor (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    phone VARCHAR(15) UNIQUE
);

CREATE TABLE workout_class (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    weekday VARCHAR(255) NOT NULL,
    start_time TIME NOT NULL,
    max_spots INT NOT NULL CHECK (max_spots > 0),
    instructor_id INT NOT NULL,
    CONSTRAINT fk_inst FOREIGN KEY (instructor_id) REFERENCES instructor(id)
);

CREATE TABLE member (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE booking (
    member_id INT,
    class_id INT,
    CONSTRAINT fk_member FOREIGN KEY (member_id) REFERENCES member(id),
    CONSTRAINT fk_class FOREIGN KEY (class_id) REFERENCES workout_class(id),
    CONSTRAINT pk_booking PRIMARY KEY (member_id, class_id)
);

INSERT INTO instructor (name, phone) VALUES ('Bob', '070-111 11 11');
INSERT INTO instructor (name, phone) VALUES ('Max', '070-222 22 22');
INSERT INTO instructor (name, phone) VALUES ('Lisa', '070-333 33 33');

INSERT INTO member (name, email) VALUES ('Fintan', 'Fintan@gmail.com');
INSERT INTO member (name, email) VALUES ('Jorge', 'Jorge@gmail.com');
INSERT INTO member (name, email) VALUES ('Aditya', 'Aditya@gmail.com');

INSERT INTO workout_class (name, weekday, start_time, max_spots, instructor_id) VALUES ('Cardio', 'Monday', '10:00', 5, 1);
INSERT INTO workout_class (name, weekday, start_time, max_spots, instructor_id) VALUES ('Strength', 'Tuesday', '09:00', 10, 3);
INSERT INTO workout_class (name, weekday, start_time, max_spots, instructor_id) VALUES ('Flexibility', 'Wednesday', '11:30', 15, 1);
INSERT INTO workout_class (name, weekday, start_time, max_spots, instructor_id) VALUES ('Core', 'Monday', '13:00', 20, 3);

INSERT INTO booking (member_id, class_id) VALUES (1, 2);
INSERT INTO booking (member_id, class_id) VALUES (1, 4);
INSERT INTO booking (member_id, class_id) VALUES (2, 1);
INSERT INTO booking (member_id, class_id) VALUES (2, 3);
INSERT INTO booking (member_id, class_id) VALUES (3, 2);
INSERT INTO booking (member_id, class_id) VALUES (3, 4);



