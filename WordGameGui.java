package project1;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/*
@author: Andre King
*/

public class WordGameGui extends JFrame implements ActionListener {
    private final JTextArea guessesTextArea;
    private final JTextArea displayTextArea;
    private final JButton makeGuessButton;
    private String letters = "";
    private int score = 0;
    private final List<String> guesses = new ArrayList<>();
    private  List<String> input = new ArrayList<>();

    private String line;

    public WordGameGui() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        Font labelFont = new Font("Oswald", Font.BOLD, 16);

        setTitle("Word Game");
        setSize(600, 600);
        setVisible(true);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Create a content panel with a 1x2 grid layout
        JPanel contentPanel = new JPanel(new GridLayout(1, 2));

        displayTextArea = new JTextArea();
        displayTextArea.setFont(labelFont);
        displayTextArea.setEditable(false);

        guessesTextArea = new JTextArea("Score: " + score + "\n\n");
        guessesTextArea.setEditable(false);

        contentPanel.add(displayTextArea);
        contentPanel.add(guessesTextArea);

        // Make a Guess button
        makeGuessButton = new JButton("Make a Guess");
        makeGuessButton.addActionListener(this);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(makeGuessButton);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
        // Read data from the file
        retrieveData();


    }

    public void retrieveData() {
        String filePath = "src/input.txt";

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            // Read each line from the file
            while ((line = reader.readLine()) != null) {
                if (letters.isEmpty()) {
                    // Store the first line in the "letters" variable
                    letters = line;
                } else {
                    // Add subsequent lines to the "guesses" list
                    guesses.add(line);
                }
            }

            // Display the value of "letters"
            displayTextArea.setText("\n\n\n\n\n\n\n\n\tLetters:\n\n\t" + letters);  // Display "Letters: <letters>"

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void checkGuess(String value) {
        // Check if the user has used a letter that is not in the letters variable
        for (char c : value.toCharArray()) {
            if (!letters.contains(String.valueOf(c))) {
                JOptionPane.showMessageDialog(this, "You used a letter that is not in the letters given.", "Invalid Guess", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        // Check if the user's input is less than 5 letters long
        if (value.length() < 5) {
            JOptionPane.showMessageDialog(this, "Your guess must be at least 5 letters long.", "Invalid Guess", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Check if the user's guess is not in the guesses list
        if (!guesses.contains(value)) {
            JOptionPane.showMessageDialog(this, "Your guess is not in the guesses list.", "Invalid Guess", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Append the valid guess to the guessTextArea
        score++;
        input.add(value);
        guessesTextArea.setText("Score: " + score + "\n\n");
        for(String guess: input){
            guessesTextArea.append(guess + "\n");
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if(e.getSource().equals(makeGuessButton)){
            String userGuess = JOptionPane.showInputDialog(this, "Enter your guess:", "Make a Guess", JOptionPane.PLAIN_MESSAGE);
            if (userGuess != null) {
               checkGuess(userGuess.trim());
            }
        }
    }
}
