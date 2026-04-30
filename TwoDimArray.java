package Lab8;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class TwoDimArray {
    public static void main(String[] args) throws IOException {
        // Create a BufferedReader object to read the file.
        BufferedReader br = new BufferedReader(new FileReader("twodimension8.txt"));

        // Read the first line of the file and tokenize it to get the number of rows and columns.
        String line = br.readLine();
        String[] tokens = line.split(",");
        int rows = Integer.parseInt(tokens[0]);
        int columns = Integer.parseInt(tokens[1]);

        // Create a two-dimensional array of integers to store the data.
        int[][] array = new int[rows][columns];

        // Read the rest of the file, tokenizing each line and storing the number in the array.
        for (int i = 0; i < rows; i++) {
            line = br.readLine();
            tokens = line.split(",");

            for (int j = 0; j < columns; j++) {
                array[i][j] = Integer.parseInt(tokens[j]);
            }
        }

        // Print the array to the console.
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                System.out.print(array[i][j] + " ");
            }
            System.out.println();
        }

        // Close the BufferedReader object.
        br.close();
    }
}