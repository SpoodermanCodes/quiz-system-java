import java.io.*;
import java.net.*;
import java.util.*;

public class Server {
    private static final int PORT = 1234;
    private static final String USERS_FILE = "users.txt";
    private static final String QUESTIONS_FILE = "questions.txt";
    private static final String SCORES_FILE = "scores.txt";

    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(PORT);
        System.out.println("Server started on port " + PORT);

        while (true) {
            Socket socket = serverSocket.accept();
            new ClientHandler(socket).start();
        }
    }

    static class ClientHandler extends Thread {
        private Socket socket;
        private BufferedReader in;
        private PrintWriter out;

        ClientHandler(Socket socket) throws IOException {
            this.socket = socket;
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
        }

        public void run() {
            try {
                while (true) {
                    String request = in.readLine();
                    if (request == null) break;
                    if (request.startsWith("REGISTER")) handleRegister(request);
                    else if (request.startsWith("LOGIN")) handleLogin(request);
                    else if (request.startsWith("GET_QUESTIONS")) handleQuestions(request);
                    else if (request.startsWith("SAVE_SCORE")) handleScore(request);
                    else if (request.startsWith("GET_PREV_SCORES")) handlePrevScores(request);
                    else if (request.startsWith("GET_LEADERBOARD")) handleLeaderboard(request);
                }
            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                try { socket.close(); } catch (IOException e) { e.printStackTrace(); }
            }
        }

        private void handleRegister(String request) throws IOException {
            String[] parts = request.split(",");
            String username = parts[1];
            String password = parts[2];
            BufferedReader reader = new BufferedReader(new FileReader(USERS_FILE));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.split("\\|")[0].equals(username)) {
                    out.println("FAIL");
                    return;
                }
            }
            reader.close();
            PrintWriter writer = new PrintWriter(new FileWriter(USERS_FILE, true));
            writer.println(username + "|" + password);
            writer.close();
            out.println("OK");
        }

        private void handleLogin(String request) throws IOException {
            String[] parts = request.split(",");
            String username = parts[1];
            String password = parts[2];
            BufferedReader reader = new BufferedReader(new FileReader(USERS_FILE));
            String line;
            while ((line = reader.readLine()) != null) {
                String[] userPass = line.split("\\|");
                if (userPass[0].equals(username) && userPass[1].equals(password)) {
                    out.println("OK");
                    reader.close();
                    return;
                }
            }
            out.println("FAIL");
            reader.close();
        }

        private void handleQuestions(String request) throws IOException {
            String topic = request.split(",")[1];
            BufferedReader reader = new BufferedReader(new FileReader(QUESTIONS_FILE));
            List<String> topicQuestions = new ArrayList<>();
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith(topic + ",")) topicQuestions.add(line);
            }
            reader.close();
            Collections.shuffle(topicQuestions);
            for (int i = 0; i < Math.min(10, topicQuestions.size()); i++) {
                out.println(topicQuestions.get(i));
            }
            out.println("END");
        }

        private void handleScore(String request) throws IOException {
            String[] parts = request.split(",");
            String username = parts[1];
            String topic = parts[2];
            String score = parts[3];
            PrintWriter writer = new PrintWriter(new FileWriter(SCORES_FILE, true));
            writer.println(username + "," + topic + "," + score);
            writer.close();
        }

        private void handlePrevScores(String request) throws IOException {
            String username = request.split(",")[1];
            BufferedReader reader = new BufferedReader(new FileReader(SCORES_FILE));
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts[0].equals(username)) {
                    out.println("Topic: " + parts[1] + " | Score: " + parts[2]);
                }
            }
            reader.close();
            out.println("END");
        }

        private void handleLeaderboard(String request) throws IOException {
            String topic = request.split(",")[1];
            BufferedReader reader = new BufferedReader(new FileReader(SCORES_FILE));
            Map<String, Integer> userScores = new HashMap<>();
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts[1].equals(topic)) {
                    int score = Integer.parseInt(parts[2]);
                    userScores.put(parts[0], Math.max(score, userScores.getOrDefault(parts[0], 0)));
                }
            }
            reader.close();
            List<Map.Entry<String, Integer>> sorted = new ArrayList<>(userScores.entrySet());
            sorted.sort((a, b) -> b.getValue() - a.getValue());
            for (int i = 0; i < Math.min(5, sorted.size()); i++) {
                out.println((i + 1) + ". " + sorted.get(i).getKey() + " - " + sorted.get(i).getValue());
            }
            out.println("END");
        }
    }
}
