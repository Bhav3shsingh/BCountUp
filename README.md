# BCountUp

BCountUp is a standalone Java Swing application designed for manual task tracking. It features an automated hourly and daily backup system, ensuring your data is persisted and recoverable even if the application is closed unexpectedly.

## Features
- **Task Counter:** Simple interface to track counts throughout the day.
- **Hourly Recovery:** Automatically saves progress to prevent data loss.
- **Data Persistence:** Keeps a daily record of counts in local text files.
- **Lightweight:** Pure Java implementation with no external dependencies.

## Project Structure
```text
BCountUp/
├── src/            # Source code and resources
│   ├── com/        # (If applicable, add your package structure)
│   └── Launch.java # Entry point
├── .gitignore      # Excludes IDE metadata and build files
└── README.md
