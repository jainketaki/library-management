# Library Management System (Java Backend + Streamlit Frontend)

## Overview
A full-featured library management prototype using a pure Java backend with JDBC (MySQL) for all business logic and a Streamlit Python UI for user/admin interaction.

## Features
- Book/member management (add, search, edit)
- Issue/return books with overdue fine calculation
- Transaction logs and reporting
- Admin login for extra controls
- Polished Streamlit user interface with tabs and forms

## Prerequisites

- Java 8 or higher
- MySQL Server
- Python 3.7+
- MySQL Connector/J (JDBC driver)

## Setup

### 1. Database
- Install MySQL Server.
- Create the database and tables by running the SQL script in `schema.sql`.
- Optionally, insert an admin user: `INSERT INTO admin (username, password) VALUES ('admin', 'password');`

### 2. Java Backend
- Ensure MySQL Connector/J is available (download from MySQL website or Maven).
- Compile the Java code: `javac -cp mysql-connector-java.jar backend/LibraryBackend.java`
- Create a JAR: `jar cvf backend_classes.jar backend/LibraryBackend.class` (adjust classpath as needed).
- Place the JAR in a directory accessible to JPype (e.g., `backend_classes/`).

### 3. Frontend
- Install Python dependencies: `pip install streamlit jpype1`
- Ensure the JAR is in the classpath as referenced in `library_streamlit.py` (update path if necessary).

## How to Run

1. Start MySQL Server.
2. Run the Streamlit app: `streamlit run frontend/library_streamlit.py`
3. Open the provided URL in your browser (usually http://localhost:8501).
4. Use the sidebar to navigate: Admin login, manage books/members, issue/return books, view logs.
5. Shutdown JVM when done using the button in the app.