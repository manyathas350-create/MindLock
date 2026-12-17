import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.prefs.Preferences;

public class MindLock extends JFrame {

    private static final Color BG = new Color(10, 14, 30);
    private static final Color PANEL = new Color(21, 28, 52);
    private static final Color PANEL2 = new Color(29, 38, 68);
    private static final Color BLUE = new Color(76, 160, 255);
    private static final Color PURPLE = new Color(164, 105, 255);
    private static final Color TEXT = new Color(238, 242, 255);
    private static final Color MUTED = new Color(157, 170, 202);

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final Preferences prefs = Preferences.userNodeForPackage(MindLock.class);

    private int level = 0;
    private int score = 0;
    private int lives = 3;
    private int seconds = 60;
    private int highScore;
    private boolean hintUsed = false;
    private boolean memoryShown = false;
    private Timer timer;

    private JLabel scoreLabel, livesLabel, levelLabel, timeLabel;
    private JLabel gameTitle, questionLabel, feedbackLabel, timerLabel;
    private JTextField answerField;
    private JButton submitButton, hintButton;
    private JProgressBar progressBar;

    private final String[] titles = {
        "PATTERN HUNTER", "MEMORY TRAP", "LOGIC BREAKER",
        "CODE DECODER", "FINAL MINDLOCK"
    };

    private final String[] questions = {
        "Find the missing number:\n\n2, 6, 12, 20, 30, ?",
        "Memorise this sequence, then type it exactly:\n\n7 - 2 - 9 - 4",
        "A farmer has 17 sheep. All but 9 run away.\nHow many sheep are left?",
        "Decode the word using the clue:\n\nEach letter is shifted FORWARD by 1.\nDecode: DPHF",
        "FINAL CHALLENGE\n\nI am a 3-digit code.\nFirst digit: 2 + 1\nSecond digit: number of sides in a square\nThird digit: 10 divided by 2\nEnter all three digits together."
    };

    private final String[] answers = {"42", "7294", "9", "BOGD", "345"};

    private final String[] hints = {
        "The differences are 4, 6, 8, 10... what comes next?",
        "Remember the order: first 7, then 2, then 9, then 4.",
        "Read the sentence carefully: 'all but 9' means 9 remain.",
        "Move every letter one step BACK in the alphabet.",
        "Solve each digit separately, from left to right."
    };

    public MindLock() {
        super("MINDLOCK | The Ultimate Brain Challenge");
        highScore = prefs.getInt("highScore", 0);

        root.setBackground(BG);
        root.add(createHomeScreen(), "HOME");
        root.add(createGameScreen(), "GAME");
        root.add(createResultScreen(), "RESULT");

        setContentPane(root);
        setSize(900, 650);
        setMinimumSize(new Dimension(760, 560));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        cards.show(root, "HOME");
    }

    private JPanel createHomeScreen() {
        JPanel page = new JPanel(new GridBagLayout());
        page.setBackground(BG);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel brand = label("M I N D L O C K", 17, PURPLE, true);
        brand.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = label("UNLOCK YOUR MIND", 39, TEXT, true);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = label("Five challenges. Three lives. One brilliant mind.", 15, MUTED, false);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel info = new JPanel(new GridLayout(1, 3, 12, 0));
        info.setOpaque(false);
        info.add(infoCard("05", "BRAIN GAMES"));
        info.add(infoCard("03", "LIVES"));
        info.add(infoCard("∞", "POSSIBILITIES"));

        JButton start = button("START CHALLENGE  →", BLUE);
        start.setAlignmentX(Component.CENTER_ALIGNMENT);
        start.addActionListener(e -> startGame());

        JLabel high = label("PERSONAL BEST  •  " + highScore + " POINTS", 13, MUTED, true);
        high.setAlignmentX(Component.CENTER_ALIGNMENT);

        content.add(brand);
        content.add(Box.createVerticalStrut(22));
        content.add(title);
        content.add(Box.createVerticalStrut(10));
        content.add(subtitle);
        content.add(Box.createVerticalStrut(38));
        content.add(info);
        content.add(Box.createVerticalStrut(35));
        content.add(start);
        content.add(Box.createVerticalStrut(20));
        content.add(high);

        page.add(content);
        return page;
    }

    private JPanel infoCard(String number, String caption) {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 5));
        p.setBackground(PANEL);
        p.setBorder(new CompoundBorder(
            new LineBorder(new Color(61, 76, 117), 1, true),
            new EmptyBorder(18, 20, 18, 20)
        ));
        JLabel n = label(number, 27, BLUE, true);
        JLabel c = label(caption, 10, MUTED, true);
        n.setHorizontalAlignment(SwingConstants.CENTER);
        c.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(n);
        p.add(c);
        return p;
    }

    private JPanel createGameScreen() {
        JPanel page = new JPanel(new BorderLayout(20, 20));
        page.setBackground(BG);
        page.setBorder(new EmptyBorder(24, 30, 25, 30));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel logo = label("MINDLOCK", 17, PURPLE, true);
        JButton home = button("⌂  HOME", PANEL2);
        home.addActionListener(e -> {
            stopTimer();
            cards.show(root, "HOME");
        });
        top.add(logo, BorderLayout.WEST);
        top.add(home, BorderLayout.EAST);

        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));
        stats.setOpaque(false);
        scoreLabel = statCard("SCORE", "0");
        livesLabel = statCard("LIVES", "♥ ♥ ♥");
        levelLabel = statCard("LEVEL", "1 / 5");
        timeLabel = statCard("TIME", "60s");
        stats.add(scoreLabel);
        stats.add(livesLabel);
        stats.add(levelLabel);
        stats.add(timeLabel);

        JPanel north = new JPanel(new BorderLayout(0, 18));
        north.setOpaque(false);
        north.add(top, BorderLayout.NORTH);
        north.add(stats, BorderLayout.SOUTH);

        JPanel center = new JPanel();
        center.setBackground(PANEL);
        center.setBorder(new CompoundBorder(
            new LineBorder(new Color(57, 73, 116), 1, true),
            new EmptyBorder(28, 35, 28, 35)
        ));
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        gameTitle = label("", 23, BLUE, true);
        gameTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        questionLabel = label("", 19, TEXT, true);
        questionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        questionLabel.setHorizontalAlignment(SwingConstants.CENTER);

        answerField = new JTextField();
        answerField.setMaximumSize(new Dimension(360, 48));
        answerField.setFont(new Font("Segoe UI", Font.BOLD, 19));
        answerField.setHorizontalAlignment(JTextField.CENTER);
        answerField.setBackground(new Color(12, 18, 37));
        answerField.setForeground(TEXT);
        answerField.setCaretColor(BLUE);
        answerField.setBorder(new CompoundBorder(
            new LineBorder(new Color(83, 104, 160), 1, true),
            new EmptyBorder(8, 12, 8, 12)
        ));
        answerField.addActionListener(e -> checkAnswer());

        submitButton = button("UNLOCK  →", BLUE);
        submitButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        submitButton.addActionListener(e -> checkAnswer());

        hintButton = button("USE A HINT  (−10 POINTS)", PANEL2);
        hintButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        hintButton.addActionListener(e -> showHint());

        feedbackLabel = label("Think carefully. Every second counts.", 13, MUTED, false);
        feedbackLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        timerLabel = label("CHALLENGE IN PROGRESS", 11, PURPLE, true);
        timerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        progressBar = new JProgressBar(0, 5);
        progressBar.setValue(0);
        progressBar.setStringPainted(false);
        progressBar.setForeground(PURPLE);
        progressBar.setBackground(PANEL2);
        progressBar.setMaximumSize(new Dimension(500, 8));

        center.add(timerLabel);
        center.add(Box.createVerticalStrut(16));
        center.add(gameTitle);
        center.add(Box.createVerticalStrut(24));
        center.add(questionLabel);
        center.add(Box.createVerticalStrut(25));
        center.add(answerField);
        center.add(Box.createVerticalStrut(16));
        center.add(submitButton);
        center.add(Box.createVerticalStrut(10));
        center.add(hintButton);
        center.add(Box.createVerticalStrut(20));
        center.add(feedbackLabel);
        center.add(Box.createVerticalGlue());
        center.add(progressBar);

        page.add(north, BorderLayout.NORTH);
        page.add(center, BorderLayout.CENTER);
        return page;
    }

    private JLabel statCard(String heading, String value) {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 4));
        p.setBackground(PANEL);
        p.setBorder(new EmptyBorder(10, 14, 10, 14));
        JLabel h = label(heading, 10, MUTED, true);
        JLabel v = label(value, 16, TEXT, true);
        p.add(h);
        p.add(v);
        JLabel holder = new JLabel();
        holder.setLayout(new BorderLayout());
        holder.add(p);
        return holder;
    }

    private JPanel createResultScreen() {
        JPanel page = new JPanel(new GridBagLayout());
        page.setBackground(BG);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel heading = label("MINDLOCK COMPLETE", 30, PURPLE, true);
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel result = label("", 19, TEXT, true);
        result.setAlignmentX(Component.CENTER_ALIGNMENT);
        result.setName("resultText");

        JLabel best = label("", 14, MUTED, false);
        best.setAlignmentX(Component.CENTER_ALIGNMENT);
        best.setName("bestText");

        JButton again = button("PLAY AGAIN  ↻", BLUE);
        again.setAlignmentX(Component.CENTER_ALIGNMENT);
        again.addActionListener(e -> startGame());

        JButton back = button("BACK TO HOME", PANEL2);
        back.setAlignmentX(Component.CENTER_ALIGNMENT);
        back.addActionListener(e -> cards.show(root, "HOME"));

        content.add(heading);
        content.add(Box.createVerticalStrut(25));
        content.add(result);
        content.add(Box.createVerticalStrut(12));
        content.add(best);
        content.add(Box.createVerticalStrut(35));
        content.add(again);
        content.add(Box.createVerticalStrut(12));
        content.add(back);

        page.add(content);
        return page;
    }

    private void startGame() {
        stopTimer();
        level = 0;
        score = 0;
        lives = 3;
        hintUsed = false;
        cards.show(root, "GAME");
        loadLevel();
    }

    private void loadLevel() {
        if (level >= titles.length) {
            finishGame(true);
            return;
        }

        seconds = 60;
        hintUsed = false;
        memoryShown = false;

        gameTitle.setText("LEVEL " + (level + 1) + "  |  " + titles[level]);
        questionLabel.setText(toHtml(questions[level]));

        if (level == 1) {
            answerField.setEnabled(false);
            submitButton.setEnabled(false);
            feedbackLabel.setText("Memorise the sequence. It will disappear in 5 seconds!");
            Timer memoryTimer = new Timer(5000, e -> {
                questionLabel.setText("<html><div style='text-align:center'>"
                    + "Sequence hidden!<br><br>Enter the numbers from memory.</div></html>");
                answerField.setEnabled(true);
                submitButton.setEnabled(true);
                memoryShown = true;
                answerField.requestFocusInWindow();
            });
            memoryTimer.setRepeats(false);
            memoryTimer.start();
        } else {
            answerField.setEnabled(true);
            submitButton.setEnabled(true);
            feedbackLabel.setText("Enter your answer to unlock the next level.");
            answerField.requestFocusInWindow();
        }

        answerField.setText("");
        progressBar.setValue(level);
        updateStats();
        startTimer();
    }

    private String toHtml(String text) {
        return "<html><div style='text-align:center; width:520px;'>"
            + text.replace("\n", "<br>") + "</div></html>";
    }

    private void checkAnswer() {
        if (level == 1 && !memoryShown) return;

        String userAnswer = answerField.getText().trim().toUpperCase().replaceAll("\\s+", "");
        if (userAnswer.isEmpty()) {
            feedbackLabel.setText("Please enter an answer first.");
            return;
        }

        if (userAnswer.equals(answers[level])) {
            stopTimer();
            int points = 100 + seconds;
            score += points;
            feedbackLabel.setForeground(new Color(91, 220, 160));
            feedbackLabel.setText("CORRECT! +" + points + " POINTS");
            updateStats();

            submitButton.setEnabled(false);
            hintButton.setEnabled(false);

            Timer next = new Timer(1100, e -> {
                level++;
                if (level == titles.length) finishGame(true);
                else {
                    hintButton.setEnabled(true);
                    submitButton.setEnabled(true);
                    loadLevel();
                }
            });
            next.setRepeats(false);
            next.start();
        } else {
            lives--;
            feedbackLabel.setForeground(new Color(255, 115, 130));
            feedbackLabel.setText("Not quite! Try again. One life lost.");
            updateStats();
            answerField.setText("");

            if (lives <= 0) finishGame(false);
        }
    }

    private void showHint() {
        if (hintUsed) {
            feedbackLabel.setText("You have already used the hint for this level.");
            return;
        }
        hintUsed = true;
        score = Math.max(0, score - 10);
        feedbackLabel.setForeground(PURPLE);
        feedbackLabel.setText("HINT: " + hints[level]);
        hintButton.setEnabled(false);
        updateStats();
    }

    private void startTimer() {
        stopTimer();
        timer = new Timer(1000, e -> {
            seconds--;
            updateStats();
            if (seconds <= 0) {
                stopTimer();
                lives--;
                if (lives <= 0) finishGame(false);
                else {
                    feedbackLabel.setForeground(new Color(255, 115, 130));
                    feedbackLabel.setText("Time's up! One life lost. Try this level again.");
                    Timer retry = new Timer(1200, ev -> loadLevel());
                    retry.setRepeats(false);
                    retry.start();
                }
            }
        });
        timer.start();
    }

    private void stopTimer() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }
    }

    private void updateStats() {
        setStatValue(scoreLabel, String.valueOf(score));
        setStatValue(livesLabel, lives == 3 ? "♥ ♥ ♥" : lives == 2 ? "♥ ♥" : lives == 1 ? "♥" : "0");
        setStatValue(levelLabel, (level + 1) + " / 5");
        setStatValue(timeLabel, seconds + "s");
    }

    private void setStatValue(JLabel holder, String value) {
        JPanel p = (JPanel) holder.getComponent(0);
        JLabel v = (JLabel) p.getComponent(1);
        v.setText(value);
    }

    private void finishGame(boolean won) {
        stopTimer();
        if (score > highScore) {
            highScore = score;
            prefs.putInt("highScore", highScore);
        }

        JPanel resultPage = (JPanel) root.getComponent(2);
        JLabel result = (JLabel) findByName(resultPage, "resultText");
        JLabel best = (JLabel) findByName(resultPage, "bestText");

        result.setText(won
            ? "YOU CRACKED EVERY LEVEL!  •  SCORE: " + score
            : "GAME OVER  •  FINAL SCORE: " + score);
        best.setText("PERSONAL BEST: " + highScore + " POINTS");
        cards.show(root, "RESULT");
    }

    private Component findByName(Container parent, String name) {
        for (Component c : parent.getComponents()) {
            if (name.equals(c.getName())) return c;
            if (c instanceof Container) {
                Component found = findByName((Container) c, name);
                if (found != null) return found;
            }
        }
        return null;
    }

    private JLabel label(String text, int size, Color color, boolean bold) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, size));
        l.setForeground(color);
        return l;
    }

    private JButton button(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setForeground(TEXT);
        b.setBackground(color);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new CompoundBorder(
            new LineBorder(color.brighter(), 1, true),
            new EmptyBorder(12, 22, 12, 22)
        ));
        return b;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MindLock().setVisible(true));
    }
}