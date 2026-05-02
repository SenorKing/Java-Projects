//Project2
//Andre King
//CSCI 212 121C
package Project2;


// Abstract DateList class for managing a list of dates
public abstract class Date212List {
    protected Date212Node first, last;
    protected int length;

    // Constructor for initializing a DateList with a placeholder DateNode
    public Date212List() {
        first = last = new Date212Node(null);
        length = 0;
    }

    // Check if the list is empty
    public boolean isEmpty() {
        return length == 0;
    }

    // Append a Date212 object to the list
    public void append(Date212 d) {
        last.next = new Date212Node(d);
        last = last.next;
        length++;
    }

    // Convert the list to a string representation
    public String toString() {
        Date212Node curr = first.next;
        StringBuilder str = new StringBuilder();
        while (curr != null) {
            str.append(curr.data.toString()).append("\n");
            curr = curr.next;
        }
        return str.toString();
    }
}
