# 📚 Java Quiz Application (Swing + Networking)

A feature-rich quiz application built using **Java Swing** for the GUI and **socket programming** for networking.  
This project supports concurrent clients, topic-wise quizzes, user login/registration, score tracking, and leaderboard display.  
Questions and user data are stored in text files for easy management.

---

## 📁 Features

- 👤 **User Registration & Login** (stored in `users.txt`)
- 📝 **Quiz Questions Loaded from File** (topic-wise text files)
- 🔄 **Concurrent Client Support** using multithreaded server
- 📊 **Score Tracking** for each quiz attempt by topic
- 🏆 **Leaderboard Display** based on scores
- 🔐 Secure login with user credentials stored in plain text
- 📂 Persistent storage of user details and quiz history in text files
- 🎨 Java Swing GUI for interactive quiz experience

---

## 🛠️ Technologies Used

- **Language:** Java (JDK 8+)  
- **GUI:** Java Swing  
- **Networking:** Java Socket Programming (TCP/IP)  
- **Concurrency:** Multithreading (thread-per-client model)  
- **Storage:** Text files (`users.txt`, `questions.txt`, `scores.txt`)  

---

## 🧱 Data File Structure

### 📄 users.txt

| Field        | Description                     |
|--------------|---------------------------------|
| `username`   | Unique username for login       |
| `password`   | Password for authentication     |
| `scores`     | Stored topic-wise scores        |

### 📄 questions.txt (per topic)

Format: Each question stored as comma-separated values

```
Question,OptionA,OptionB,OptionC,OptionD,CorrectAnswer
```

### 📄 scores.txt

Stores username, topic, and score for leaderboard generation.

---

## 🚀 How to Run

1. Compile the server and client files:  
   ```bash
   javac Server.java Client.java
   ```

2. Start the server:  
   ```bash
   java Server
   ```

3. Launch one or more clients:  
   ```bash
   java Client
   ```

4. Register or login with credentials.  
5. Select a quiz topic and answer the questions.  
6. View your score and check the leaderboard.

---

## 📊 Sample Workflow

1. User **registers** with username & password.  
2. User **logs in** and selects a quiz topic.  
3. Client requests questions from the server.  
4. User answers questions in a **Swing-based UI**.  
5. Server records scores in `scores.txt`.  
6. User can view **leaderboard** and previous attempts.

---

## 📌 Future Enhancements

- 🔑 Encrypt stored passwords  
- 🌐 Add database support (MySQL/PostgreSQL)  
- 📱 Convert into a cross-platform app (JavaFX / Android)  
- ⏳ Add timer for each quiz attempt  

---


# 📂 Project Folder Structure

This project contains Java source files and supporting text files for
execution.

    project-root/
    ├── Client.java       # Client-side source code
    ├── Server.java       # Server-side source code
    ├── User.java         # User class implementation
    ├── README.md         # Project Documentation
    ├── questions.txt     # Quiz questions file
    ├── scores.txt        # Stores scores of users
    ├── user_data.txt     # Stores detailed user data
    ├── users.txt         # Stores registered users


## 📌 Notes

-   Ensure `questions.txt` contains valid quiz questions before running.
-   `scores.txt` and `user_data.txt` are updated automatically after
    execution.
-   User registration and authentication details are stored in
    `users.txt`.
