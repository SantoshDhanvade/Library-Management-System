# Library-Management-System-GUI 📚

A Java-based Desktop Application for managing library records using **JDBC** and **MySQL**. This project demonstrates CRUD (Create, Read, Update) operations through a multi-panel `CardLayout` interface.

## 🌟 Features

- **Dynamic Navigation:** Uses `CardLayout` to switch between Adding, Viewing, and Updating books without opening new windows.
- **Database Integration:** Full MySQL connectivity for permanent data storage.
- **Interactive Data Table:** Uses `JTable` with `DefaultTableModel` to fetch and display real-time records from the database.
- **Smart Input Fields:** Implements `FocusListener` for placeholder text (ghost text) in input fields.
- **Record Counting:** Automatically calculates total records to dynamically size the data display.

## 🛠️ Tech Stack

- **Language:** Java 17+
- **GUI:** Java Swing & AWT
- **Database:** MySQL
- **Driver:** JDBC (Connector/J)

## 🗄️ Database Configuration

To run this project, ensure you have MySQL installed and run the following setup:

- **Database Name:** `Labrary`
- **Table Name:** `book`
- **User:** `Library`
- **Password:** `Library@123`

## 🚀 How to Run

1. **Clone the Repo:**
   ```bash
   git clone [https://github.com/SantoshDhanvade/Library-Management-System.git](https://github.com/SantoshDhanvade/Library-Management-System.git)