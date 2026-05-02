//Project2
//Andre King
//CSCI 212 121C

package Project2;

public class Date212 {
    private int day, month, year;// Date212 class
    
    // Constructor for initializing a Date212 object from a string
    public Date212(String date) {
        this(Integer.parseInt(date.substring(0, 4)),
             Integer.parseInt(date.substring(4, 6)),
             Integer.parseInt(date.substring(6)));
    }
    
    // Constructor to initialize a Date212 object with year, month, and day values
    public Date212(int y, int m, int d) {
        if (y < 1900 || m < 1 || m > 12 || d < 1 || d > 31)
            throw new IllegalArgumentException("Invalid value");

        switch (m) {
            case 2:
                boolean leap = (y % 400 == 0) || (y % 4 == 0 && y % 100 != 0);
                if ((leap && d > 29) || (!leap && d > 28))
                    throw new IllegalArgumentException("Invalid value");
                break;
            case 4:
            case 6:
            case 9:
            case 11:
                if (d > 30)
                    throw new IllegalArgumentException("Invalid value");
                break;
        }

        year = y;
        month = m;
        day = d;
    }
    // Getter methods
    public int getDay() {
        return day;
    }
    public int getMonth() {
        return month;
    }
    public int getYear() {
        return year;
    }
    // Return a sorted string of the date
    public String toString() {
        return year + "/" + String.format("%02d", month) + "/" + String.format("%02d", day);
    }
}
