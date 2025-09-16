public class User {
    private String username;
    private String password;
    private int[] scores;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
        this.scores = new int[3];
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }

    public void updateScore(int topicIndex, int score) {
        scores[topicIndex] = score;
    }

    public int getScore(int topicIndex) {
        return scores[topicIndex];
    }

    public String toDataString() {
        return username + "," + password + "," + scores[0] + "," + scores[1] + "," + scores[2];
    }

    public void loadScores(String[] data) {
        for (int i = 0; i < 3; i++) {
            scores[i] = Integer.parseInt(data[i + 2]);
        }
    }
}
