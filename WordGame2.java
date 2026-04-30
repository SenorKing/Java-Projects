package project2;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/*
@author: Andre King
*/

public class WordGame2 extends JFrame implements ActionListener {
    private final JTextArea guessesTextArea;
    private final JTextArea displayTextArea;
    private final JButton makeGuessButton;
    private String letters = "";
    private int score = 0;
    private final SortedWordList sortedWordList = new SortedWordList();
    private final UnsortedWordList unsortedWordList = new UnsortedWordList();

    public WordGame2() {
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
            String line;
            while ((line = reader.readLine()) != null) {
                if (letters.isEmpty()) {
                    // Store the first line in the "letters" variable
                    letters = line;
                } else {
                    unsortedWordList.add(new Word(line));
                }
            }

            // Display the value of "letters"
            displayTextArea.setText("\n\n\n\n\n\n\n\n\tLetters:\n\n\t" + letters);  // Display "Letters: <letters>"

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void checkGuess(String value) {
        WordNode guess = unsortedWordList.head.getNext();
        boolean check = false;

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

        if (!value.substring(0, 1).equalsIgnoreCase(letters.substring(0, 1))) {
            JOptionPane.showMessageDialog(this, "Invalid Guess: The first character of your guess must match the first character of the letters given.", "Invalid Guess", JOptionPane.ERROR_MESSAGE);
            return;
        }

        while (guess != null) {
            if(guess.getData().getWord().equalsIgnoreCase(value)){
                check = true;
                break;
            }
            guess = guess.getNext();
        }

        if(!check){
            JOptionPane.showMessageDialog(this, "Your guess is not in the guesses list.", "Invalid Guess", JOptionPane.ERROR_MESSAGE);

        }

        // Check if the user's input contains all letters of the letters variable
        if (letters.chars().allMatch(ch -> value.toLowerCase().contains(String.valueOf((char) ch)))) {
            score += 3;
        } else {
            score += 1;
        }

        sortedWordList.add(new Word(value));
        guessesTextArea.setText("Score: " + score + "\n\n");
        WordNode current = sortedWordList.head.getNext();

        while (current != null) {
            guessesTextArea.append(current.getData().getWord() + "\n");
            current = current.getNext();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource().equals(makeGuessButton)) {
            String userGuess = JOptionPane.showInputDialog(this, "Enter your guess:", "Make a Guess", JOptionPane.PLAIN_MESSAGE);
            if (userGuess != null) {
                checkGuess(userGuess.trim());
            }
        }
    }
}
