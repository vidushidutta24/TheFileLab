# TheFileLab

A multithreaded Java CLI application for scanning, analyzing, and reporting on local directories and files, with optional MySQL persistence.

## Features

### 1. Multithreaded Directory Scanning (`member1`)
- **Recursive Folder Scanning:** Uses an `ExecutorService` thread pool (`ScanCoordinator`, `ScanWorker`).
- **Thread-Safe Statistics:** Tracks folder statistics and skipped files (`FolderStats`).
- **File Type Detection:** Detects file types and maintains scan logs (`FileTypeChecker`, `FileLogger`).
- **Progress Tracking:** Progress listener and custom exception handling (`ScanProgressListener`, `InvalidFolderException`, `ScanFailedException`).

### 2. File & Content Analysis (`member2`)
- **Duplicate Finder:** Identifies duplicate files by comparing actual file bytes (`DuplicateFinder`, `DuplicateGroup`).
- **Largest Files:** Finds the top largest files (`LargestFilesFinder`, `FileSizeComparator`, `TopList`).
- **Extension Breakdown:** Analyzes file count and size by extension (`ExtensionAnalyzer`).
- **Keyword Search:** Searches for keywords inside text files (`KeywordSearcher`).
- **Word Frequency:** Computes word frequencies with stop-word filtering (`WordFrequencyAnalyzer`, `StopWordFilter`).

### 3. CLI, Reporting & Database (`member3`)
- **Interactive CLI Menu:** Provides input validation and progress output (`Main`, `CliMenu`, `InputValidator`, `ProgressPrinter`).
- **Report Export:** Exports reports to CSV and text (`CsvExporter`, `ReportWriter`, `SizeFormatter`).
- **MySQL Integration:** Saves and views scan history using JDBC (`DatabaseManager`).

## Project Structure

```text
TheFileLab/
├── lib/
│   └── mysql-connector-j.jar
├── src/
│   ├── member1/   # Multithreaded file scanning & logging
│   ├── member2/   # File analysis (duplicates, size, extensions, text)
│   └── member3/   # CLI menu, report/CSV export, MySQL JDBC integration
└── thefilelab.sql # MySQL database schema
```

## Prerequisites

- **Java JDK** (8 or higher)
- **MySQL** (optional, required for saving/viewing scan history)

## Setup & Running

### 1. Compile the Project

```bash
mkdir -p out
javac -cp "lib/mysql-connector-j.jar" -d out src/member1/*.java src/member2/*.java src/member3/*.java
```

### 2. Set Up MySQL (Optional)

Import `thefilelab.sql` into your MySQL instance and ensure the connection settings in `src/member3/DatabaseManager.java` match your local database credentials.

### 3. Run the Application

```bash
java -cp "out:lib/mysql-connector-j.jar" member3.Main
```

**Note:** On Windows, use `;` instead of `:` in `-cp`.

## Contributors

- **Vidushi** — [@vidushidutta24](https://github.com/vidushidutta24)
- **Tushar Singla** — [@tusharinqueue](https://github.com/tusharinqueue)
- **Chatnay** — [@Chatnay11](https://github.com/Chatnay11)
