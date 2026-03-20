INSERT INTO members (member_no, name, phone, email, status)
VALUES
('M0001', '张三', '13800000000', 'zhangsan@example.com', 'ACTIVE'),
('M0002', '李四', '13900000000', 'lisi@example.com', 'ACTIVE')
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO books (isbn, title, author, publisher, publish_date, total_copies, available_copies)
VALUES
('9787111128069', 'Java 编程思想', 'Bruce Eckel', '机械工业出版社', '2007-06-01', 3, 3),
('9787115428028', 'Spring 实战', 'Craig Walls', '人民邮电出版社', '2017-01-01', 2, 2)
ON DUPLICATE KEY UPDATE title = VALUES(title);

