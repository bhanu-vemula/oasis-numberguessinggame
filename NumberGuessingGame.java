import javax.swing.*;
import java.awt.*;
import java.util.Random;
import javax.swing.Timer;
import java.awt.event.ActionEvent;

public class NumberGuessingGame extends JFrame {

    private int numberToGuess;
    private int attempts;
    private int score;

    private JTextField guessField;
    private JButton guessButton;
    private JLabel feedbackLabel, dialogueLabel, attemptsLabel, hintLabel;

    private Timer flashTimer;
    private boolean flashOn = false;

    public NumberGuessingGame() {
        super("Number Guessing Game");

        numberToGuess = new Random().nextInt(100) + 1;
        attempts = 0;
        score = 100;

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        setContentPane(mainPanel);

        JLabel instructionLabel = new JLabel("Guess a number between 1 and 100:");
        instructionLabel.setFont(new Font("Arial", Font.BOLD, 20));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(instructionLabel, gbc);

        guessField = new JTextField(10);
        guessField.setFont(new Font("Arial", Font.PLAIN, 18));
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        mainPanel.add(guessField, gbc);

        guessButton = new JButton("Guess");
        guessButton.setFont(new Font("Arial", Font.PLAIN, 16));
        gbc.gridx = 1;
        mainPanel.add(guessButton, gbc);

        feedbackLabel = new JLabel(" ");
        feedbackLabel.setFont(new Font("Arial", Font.BOLD, 18));
        feedbackLabel.setForeground(Color.BLACK);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        mainPanel.add(feedbackLabel, gbc);

        dialogueLabel = new JLabel(" ");
        dialogueLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        gbc.gridy = 3;
        mainPanel.add(dialogueLabel, gbc);

        attemptsLabel = new JLabel("Attempts: 0");
        attemptsLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        gbc.gridy = 4;
        mainPanel.add(attemptsLabel, gbc);

        hintLabel = new JLabel(" ");
        hintLabel.setFont(new Font("Arial", Font.ITALIC, 14));
        hintLabel.setForeground(Color.BLUE);
        gbc.gridy = 5;
        mainPanel.add(hintLabel, gbc);

        // Flashing timer for almost-there
        flashTimer = new Timer(500, (ActionEvent e) -> {
            if (flashOn) {
                feedbackLabel.setForeground(Color.RED);
            } else {
                feedbackLabel.setForeground(Color.ORANGE);
            }
            flashOn = !flashOn;
        });

        // Guess button action
        guessButton.addActionListener(e -> {
            String input = guessField.getText().trim();
            if (!input.matches("\\d+")) {
                feedbackLabel.setText("Invalid input! Enter a number.");
                feedbackLabel.setForeground(Color.RED);
                return;
            }

            int guess = Integer.parseInt(input);
            attempts++;
            attemptsLabel.setText("Attempts: " + attempts);

            int diff = Math.abs(guess - numberToGuess);

            if (guess == numberToGuess) {
                flashTimer.stop();
                feedbackLabel.setText("\u2728 Correct! You guessed it in " + attempts + " attempts!");
                feedbackLabel.setForeground(Color.GREEN);
                feedbackLabel.setFont(new Font("Arial", Font.BOLD, 18));

                dialogueLabel.setText(" "); // clear dialogue
                hintLabel.setText(" ");

                // Show score once
                JOptionPane.showMessageDialog(this,
                        "Congratulations! You won with score: " + score + " \u2728",
                        "You Won!", JOptionPane.INFORMATION_MESSAGE);

                // Ask to play again WITHOUT showing score
                int option = JOptionPane.showConfirmDialog(this,
                        "Do you want to play again?",
                        "Play Again?",
                        JOptionPane.YES_NO_OPTION);

                if (option == JOptionPane.YES_OPTION) {
                    resetGame();
                }

            } else {
                // Reduce score by 2 for wrong guess
                score = Math.max(0, score - 2);

                flashTimer.stop(); // stop flashing
                feedbackLabel.setFont(new Font("Arial", Font.BOLD, 18));

                // Almost-there flashing for ±1 or ±2
                if (diff == 1 || diff == 2) {
                    feedbackLabel.setText("Almost there! You're very close!");
                    dialogueLabel.setText("!HOT! Keep going!");
                    flashOn = false;
                    flashTimer.start();
                } else if (guess < numberToGuess) {
                    feedbackLabel.setText("Too low! Try again.");
                    feedbackLabel.setForeground(Color.BLACK);
                    dialogueLabel.setText("Think higher!");
                } else {
                    feedbackLabel.setText("Too high! Try again.");
                    feedbackLabel.setForeground(Color.BLACK);
                    dialogueLabel.setText("Think lower!");
                }

                // Hint after 5 wrong attempts (±5 or ±6)
                if (attempts >= 5) {
                    int low, high;
                    if (diff <= 10) { // close guesses
                        low = Math.max(1, numberToGuess - 5);
                        high = Math.min(100, numberToGuess + 5);
                    } else {
                        low = Math.max(1, numberToGuess - 6);
                        high = Math.min(100, numberToGuess + 6);
                    }
                    hintLabel.setText("\u2699 Hint: The number is between " + low + " and " + high);
                }
            }

            guessField.setText("");
        });

        JOptionPane.showMessageDialog(this,
                "Welcome! Try to guess the number between 1 and 100.\n" +
                        "Start with 100 points, lose 2 for each wrong guess.\n" +
                        "After 5 attempts, you'll get a precise hint (±5 or ±6)!",
                "Welcome!", JOptionPane.INFORMATION_MESSAGE);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 450);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void resetGame() {
        numberToGuess = new Random().nextInt(100) + 1;
        attempts = 0;
        score = 100;
        attemptsLabel.setText("Attempts: 0");
        feedbackLabel.setText(" ");
        feedbackLabel.setForeground(Color.BLACK);
        feedbackLabel.setFont(new Font("Arial", Font.BOLD, 18));
        dialogueLabel.setText(" ");
        hintLabel.setText(" ");
        guessField.setText("");
        flashTimer.stop();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(NumberGuessingGame::new);
    }
}

