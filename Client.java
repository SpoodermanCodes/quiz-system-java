import java.awt.*;
import java.io.*;
import java.net.Socket;
import java.util.*;
import javax.swing.*;

public class Client {
    private JFrame frame;
    private CardLayout layout;
    private JPanel panelContainer;

    private String username;
    private ArrayList<String[]> quizQuestions;
    private int currentQuestion = 0;
    private int score = 0;

    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Client::new);
    }

    public Client() {
        try {
            socket = new Socket("localhost", 1234);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Unable to connect to server.");
            System.exit(1);
        }

        frame = new JFrame("Quiz Client");
        layout = new CardLayout();
        panelContainer = new JPanel(layout);

        panelContainer.add(loginPanel(), "login");
        panelContainer.add(registerPanel(), "register");
        panelContainer.add(topicSelectorPanel(), "topics");

        frame.add(panelContainer);
        frame.setSize(400, 300);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    private JPanel loginPanel() {
        JPanel panel = new JPanel(new GridLayout(6, 1, 10, 10));
        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();
        JButton loginBtn = new JButton("Login");
        JButton toRegister = new JButton("Register");

        panel.add(new JLabel("Username"));
        panel.add(userField);
        panel.add(new JLabel("Password"));
        panel.add(passField);
        panel.add(loginBtn);
        panel.add(toRegister);

        loginBtn.addActionListener(e -> {
            String u = userField.getText();
            String p = new String(passField.getPassword());
            if (authenticate(u, p)) {
                username = u;
                layout.show(panelContainer, "topics");
            } else {
                JOptionPane.showMessageDialog(frame, "Login failed.");
            }
        });

        toRegister.addActionListener(e -> layout.show(panelContainer, "register"));
        return wrapPanel(panel);
    }

    private JPanel registerPanel() {
        JPanel panel = new JPanel(new GridLayout(6, 1, 10, 10));
        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();
        JButton registerBtn = new JButton("Register");
        JButton toLogin = new JButton("Back to Login");

        panel.add(new JLabel("New Username"));
        panel.add(userField);
        panel.add(new JLabel("New Password"));
        panel.add(passField);
        panel.add(registerBtn);
        panel.add(toLogin);

        registerBtn.addActionListener(e -> {
            String u = userField.getText();
            String p = new String(passField.getPassword());
            if (registerUser(u, p)) {
                JOptionPane.showMessageDialog(frame, "Registered successfully. You may log in.");
                layout.show(panelContainer, "login");
            } else {
                JOptionPane.showMessageDialog(frame, "Username already exists.");
            }
        });

        toLogin.addActionListener(e -> layout.show(panelContainer, "login"));
        return wrapPanel(panel);
    }

    private JPanel topicSelectorPanel() {
        JPanel panel = new JPanel(new GridLayout(6, 1, 10, 10));
        JButton gk = new JButton("General Knowledge");
        JButton apt = new JButton("Aptitude");
        JButton math = new JButton("Mathematics");
        JButton leaderboard = new JButton("Leaderboard");
        JButton logout = new JButton("Logout");
        JButton exit = new JButton("Exit");

        gk.addActionListener(e -> startQuiz("gk"));
        apt.addActionListener(e -> startQuiz("aptitude"));
        math.addActionListener(e -> startQuiz("math"));
        leaderboard.addActionListener(e -> showLeaderboard());

        logout.addActionListener(e -> {
            username = null;
            score = 0;
            quizQuestions = null;
            currentQuestion = 0;
            layout.show(panelContainer, "login");
        });

        exit.addActionListener(e -> System.exit(0));

        panel.add(gk);
        panel.add(apt);
        panel.add(math);
        panel.add(leaderboard);
        panel.add(logout);
        panel.add(exit);

        return wrapPanel(panel);
    }

    private void startQuiz(String topic) {
        quizQuestions = new ArrayList<>();
        loadQuestions(topic);
        currentQuestion = 0;
        score = 0;
        showNextQuestion();
    }

    private void showNextQuestion() {
        if (currentQuestion >= quizQuestions.size()) {
            showScore();
            return;
        }

        String[] qa = quizQuestions.get(currentQuestion);
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        JLabel qLabel = new JLabel("<html><h3>" + qa[1] + "</h3></html>");
        JTextField answerField = new JTextField();
        JButton next = new JButton("Submit");

        panel.add(qLabel, BorderLayout.NORTH);
        panel.add(answerField, BorderLayout.CENTER);
        panel.add(next, BorderLayout.SOUTH);

        next.addActionListener(e -> {
            String ans = answerField.getText().trim();
            if (ans.equalsIgnoreCase(qa[2].trim())) {
                score++;
            }
            currentQuestion++;
            showNextQuestion();
        });

        JPanel wrapped = wrapPanel(panel);
        panelContainer.add(wrapped, "quiz");
        layout.show(panelContainer, "quiz");
    }

    private void showScore() {
        saveScore(username, score);

        JPanel panel = new JPanel(new GridLayout(4, 1, 10, 10));
        JLabel result = new JLabel("Your score: " + score + " / " + quizQuestions.size(), SwingConstants.CENTER);
        JLabel prevScores = new JLabel("Your previous scores: " + getPreviousScores(username), SwingConstants.CENTER);
        JButton retry = new JButton("Retry Topic");
        JButton menu = new JButton("Back to Menu");

        retry.addActionListener(e -> {
            Collections.shuffle(quizQuestions);
            currentQuestion = 0;
            score = 0;
            showNextQuestion();
        });

        menu.addActionListener(e -> layout.show(panelContainer, "topics"));

        panel.add(result);
        panel.add(prevScores);
        panel.add(retry);
        panel.add(menu);

        JPanel wrapped = wrapPanel(panel);
        panelContainer.add(wrapped, "score");
        layout.show(panelContainer, "score");
    }

    private void loadQuestions(String topic) {
        try {
            out.println("GET_QUESTIONS," + topic);
            String line;
            while (!(line = in.readLine()).equals("END")) {
                String[] parts = line.split(",", 3);
                if (parts.length == 3) quizQuestions.add(parts);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, "Unable to load questions.");
        }
    }

    private boolean authenticate(String user, String pass) {
        out.println("LOGIN," + user + "," + pass);
        try {
            return in.readLine().equals("OK");
        } catch (IOException e) {
            return false;
        }
    }

    private boolean registerUser(String user, String pass) {
        out.println("REGISTER," + user + "," + pass);
        try {
            return in.readLine().equals("OK");
        } catch (IOException e) {
            return false;
        }
    }

    private void saveScore(String user, int score) {
        out.println("SAVE_SCORE," + user + "," + quizQuestions.get(0)[0] + "," + score);
    }

    private String getPreviousScores(String user) {
        StringBuilder sb = new StringBuilder();
        out.println("GET_PREV_SCORES," + user);
        try {
            String line;
            while (!(line = in.readLine()).equals("END")) {
                sb.append(line).append(" | ");
            }
        } catch (IOException e) {
            sb.append("Error");
        }
        return sb.toString();
    }

    private void showLeaderboard() {
        String[] topics = { "gk", "aptitude", "math" };
        String topic = (String) JOptionPane.showInputDialog(
                frame, "Select Topic", "Leaderboard", JOptionPane.PLAIN_MESSAGE, null, topics, topics[0]);

        if (topic == null) return;

        out.println("GET_LEADERBOARD," + topic);
        StringBuilder sb = new StringBuilder("<html><h2>" + topic.toUpperCase() + " Leaderboard</h2><br>");
        try {
            String line;
            while (!(line = in.readLine()).equals("END")) {
                sb.append(line).append("<br>");
            }
        } catch (IOException e) {
            sb.append("Unable to load leaderboard.");
        }
        sb.append("</html>");
        JOptionPane.showMessageDialog(frame, new JLabel(sb.toString()));
    }

    private JPanel wrapPanel(JPanel inner) {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.add(inner);
        return wrapper;
    }
}
