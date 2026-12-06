CREATE DATABASE IF NOT EXISTS thefilelab;
USE thefilelab;

CREATE TABLE IF NOT EXISTS scan_history (
    id INT AUTO_INCREMENT PRIMARY KEY,
    folder_path VARCHAR(500),
    total_files INT,
    total_folders INT,
    total_size BIGINT,
    total_words BIGINT,
    total_lines BIGINT,
    scan_date VARCHAR(50)
);
