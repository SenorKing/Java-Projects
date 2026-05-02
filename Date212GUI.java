//Project2
//Andre King
//CSCI 212 121C
package Project2;
import java.awt.Container;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

public class Date212GUI extends JFrame implements ActionListener {
    private JFileChooser fileChooser;
    JTextArea unsortedTextArea;
    JTextArea sortedTextArea;
    private JButton loadButton;

    public Date212GUI(String title) {
        super(title);
        fileChooser = new JFileChooser(new File("."));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        createUI();
        setSize(400, 300);
        setVisible(true);
    }

    private void createUI() {
        unsortedTextArea = new JTextArea(10, 30);
        sortedTextArea = new JTextArea(10, 30);
        JPanel panel = new JPanel(new GridLayout(1, 2, 40, 40));
        JScrollPane scroll = new JScrollPane(unsortedTextArea);
        panel.add(scroll);
        scroll = new JScrollPane(sortedTextArea);
        panel.add(scroll);
        panel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        Container container = getContentPane();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.add(panel);
        container.add(loadButton = new JButton("Load file"));
        loadButton.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource().equals(loadButton)) {
            loadFile();
        }
    }

    private void loadFile() {
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            Scanner infile;
            try {
                infile = new Scanner(fileChooser.getSelectedFile());
                String line;
                SortedDate212List sortedList = new SortedDate212List();
                UnsortedDate212List unsortedList = new UnsortedDate212List();
                while (infile.hasNextLine()) {
                    line = infile.nextLine();
                    if (line.trim().equals("")) continue; // Skip over empty lines
                    String[] dates = line.split(",");
                    for (int i = 0; i < dates.length; i++) {
                        try {
                            Date212 d = new Date212(dates[i]);
                            // Add the date to both lists
                            sortedList.add(d);
                            unsortedList.add(d);
                        } catch (Exception ex) {
                            System.out.println("Invalid date - " + dates[i]);
                        }
                    }
                }
                infile.close();
                sortedTextArea.setText("Sorted List\n" + sortedList.toString());
                unsortedTextArea.setText("Unsorted List\n" + unsortedList.toString());
            } catch (FileNotFoundException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        new Date212GUI("P2input.txt");
    }
}
