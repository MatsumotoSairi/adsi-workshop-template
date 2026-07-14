INSERT INTO departments (name) VALUES ('営業部'), ('開発部'), ('総務部');

-- password: admin123 (BCrypt)
INSERT INTO employees (department_id, name, email, password, role)
VALUES (3, '管理者', 'admin@example.com', '$2a$10$VAfvbthCQOjj1LIVhy1PeO6Q2mI6fSHgBDrfI1kosYi7/ebLyx1Ca', 'ADMIN');
