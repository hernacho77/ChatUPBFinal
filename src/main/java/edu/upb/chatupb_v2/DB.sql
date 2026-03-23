DROP DATABASE IF EXISTS chatUPB;
CREATE DATABASE IF NOT EXISTS chatUPB;
USE chatUPB;

DROP TABLE IF EXISTS contact;
CREATE TABLE contact (
                         id INT PRIMARY KEY AUTO_INCREMENT,
                         code VARCHAR(36) UNIQUE NOT NULL,
                         name VARCHAR(100) NOT NULL,
                         ip VARCHAR(45),
                         created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS chat;
CREATE TABLE chat (
                      id INT PRIMARY KEY AUTO_INCREMENT,
                      contact_1 INT NOT NULL,
                      contact_2 INT NOT NULL,
                      created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

                      FOREIGN KEY (contact_1) REFERENCES contact(id),
                      FOREIGN KEY (contact_2) REFERENCES contact(id),

                      UNIQUE (contact_1, contact_2)
);


DROP TABLE IF EXISTS sms;
CREATE TABLE sms (
                     id INT PRIMARY KEY AUTO_INCREMENT,
                     chat_id INT NOT NULL,
                     sender_id INT NOT NULL,
                     content TEXT NOT NULL,

                     is_read BOOLEAN DEFAULT FALSE,
                     is_single_view BOOLEAN DEFAULT FALSE,
                     viewed BOOLEAN DEFAULT FALSE,

                     sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

                     FOREIGN KEY (chat_id) REFERENCES chat(id),
                     FOREIGN KEY (sender_id) REFERENCES contact(id)
);


INSERT INTO contact (id, code, name, ip) VALUES
    (1, '2B32H', 'Lazzo', '123.32.12.233');

INSERT INTO contact (code, name, ip) VALUES
    ( 'h5h5yhy', 'Zaza', '13.2.2.23');

INSERT INTO contact (code, name, ip) VALUES
    ( '87t54h45', 'JoseLuis', '255.255.255.25');


