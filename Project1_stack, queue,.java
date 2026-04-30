package Project1;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Scanner;

public class KingA_project1_main {

    /* ********************** main() ********************** */
    public static void main(String[] args) throws FileNotFoundException {
        if (args.length != 3) {
            System.out.println("Program needs 3 arguments");
            System.exit(1);
        }

        Scanner inFile = new Scanner(new File(args[0]));
        PrintWriter outFile = new PrintWriter(args[1]);
        PrintWriter debugFile = new PrintWriter(args[2]);

        debugFile.println("In main(), after opening files");

        LLStack S = new LLStack();
        S.buildStack(S, inFile, debugFile);
        outFile.println("in main () after buildStack and printing stack");
        S.printStack(S, outFile);
        inFile.close();
        inFile = new Scanner(new File(args[0]));

        LLQueue Q = new LLQueue();
        Q.buildQueue(Q, inFile, debugFile);
        outFile.println("in main() after buildQueue and printing Queue");
        Q.printQueue(Q, outFile);
        inFile.close();
        inFile = new Scanner(new File(args[0]));

        LLlist L = new LLlist();
        L.buildList(L, inFile, debugFile);
        outFile.println("in main() after buildList and printing list");
        L.printList(L, outFile);

        inFile.close();
        outFile.close();
        debugFile.close();
    }
}
    // Define the linked list node class
    class listNode {
        int data;
        listNode next;

        // Constructor
        listNode(int data) {
            this.data = data;
            this.next = null;
        }   
        void printNode(PrintWriter outFile) {// print current and next node
            if(next != null)
            outFile.print("(" + data + ", " + next.data + ") -> ");
            else
            outFile.print("(" + data + ", null) -> ");
        }
    }// end listNode class

    /* ********************** LLStack ********************** */
    class LLStack{
        listNode top;

        LLStack() {
            top = new listNode(-999);
        }

        void push(listNode newNode) {// push a new node after the dummy top node
            newNode.next = top.next;
            top.next = newNode;
        }

        boolean isEmpty() {// check if stack is empty
            return top.next == null;
        }

        listNode pop(listNode top) {// pop the first real node
            listNode t = top;
            if (t.next != null) {
                listNode tmp = t.next;
                t.next = tmp.next;
                tmp.next = null;
                return tmp;
            }
            return null;
        } 

        void buildStack(LLStack S, Scanner inFile, PrintWriter debugFile) {
            debugFile.println("Entering buildStack()");

            while (inFile.hasNextInt()){
                String op = inFile.next();
                int data = inFile.nextInt();
                debugFile.println("In buildStack() op = " + op + "data = " + data);
                if (op.equals("+")) {
                    listNode newNode = new listNode(data);
                    S.push(newNode);
                }
                else if (op.equals("-")) {
                    listNode topNode = pop(S.top);
                    if (topNode != null) {
                        debugFile.println("In buildStack(); topNode deleted");
                    } else 
                        debugFile.println("In buildStack(); Stack is empty");
                }
                else {
                        debugFile.println("In buildStack(); op is illegal op= " + op);
                    }
                    
                    debugFile.println("In buildStack(), printing Stack");
                    printStack(S, debugFile);
                }
                debugFile.println("Leaving buildStack()");
        }
        
        void printStack(LLStack S, PrintWriter outFile) {
            listNode current = S.top;
            outFile.print("Top -> ");
            while (current != null) {
                current.printNode(outFile);
                current = current.next;
            }
            outFile.println("Null");
        }
    }

/* ********************** LLQueue ********************** */
    class LLQueue{
        listNode head; // head always points to the dummy node!
        listNode tail; // tail always points to the last node of the queue.

        LLQueue() {
            head = new listNode(-999);
            tail = head;
        }

        void insertQ(LLQueue Q, listNode newNode) {// insert the newNode after the tail of Q,
            Q.tail.next = newNode;
            Q.tail = newNode;
        }

        listNode deleteQ(LLQueue Q) {// remove the first real node
            listNode t = Q.head;
            if (t.next != null) {
                if (Q.tail == t.next) {// Q has only one node
                    Q.tail = Q.head;
                }
                listNode tmp = t.next;
                t.next = tmp.next;
                tmp.next = null;
                return tmp;
            }
            return null;
        } 

        boolean isEmpty(LLQueue Q) {// check if queue is empty
            if (Q.tail == Q.head) {
                return true;
            }
            return false;
        }

        void buildQueue(LLQueue Q, Scanner inFile, PrintWriter debugFile) {
            debugFile.println("Entering buildQueue()");

            while (inFile.hasNext()) {
            String op = inFile.next();
            int data = inFile.nextInt();
            debugFile.println("In buildQueue() op = " + op + " data = " + data);

            if (op.equals("+")) {
                listNode newNode = new listNode(data);
                insertQ(Q, newNode);           
            } 
            else if (op.equals("-")) {
                listNode tailNode = deleteQ(Q); 
                if (tailNode != null)
                    debugFile.println("In buildQueue(); tailNode’s data is " + tailNode.data);
                else
                    debugFile.println("In buildQueue(); Queue is empty");
            } 
            else {
                if (op != "=" && op != "+") {
                    debugFile.println("In buildQueue(); op is illegal, op = " + op);
                }
            }

            debugFile.println("In buildQueue(), printing Queue");
            printQueue(Q, debugFile);
        }

        debugFile.println("Leaving buildQueue()");
    }
        
        void printQueue(LLQueue Q, PrintWriter outFile) {
            listNode current = Q.head; // Start from the first real node
            outFile.print("Head -> ");

            while (current != null) {
                current.printNode(outFile);
                current = current.next;
            }
            outFile.println("Null");
        } 
    }

    /* ********************** LLlist ********************** */
    class LLlist{
        listNode listHead;
        
        LLlist() {
            listHead = new listNode(-999);
        }

        listNode findSpot(listNode listHead, listNode newNode) {//finds the right spot in the list to insert newNode
            listNode Spot = listHead;
            while (Spot.next != null && newNode.data > Spot.next.data) {
                Spot = Spot.next;
            }
            return Spot;
        }

        void insertOneNode(listNode Spot, listNode newNode) {// inserts newNode between spot and spot’s next
            newNode.next = Spot.next;
            Spot.next = newNode;
        }

        listNode deleteOneNode(listNode listHead, int data) {// deletes the node with the given data
            listNode Spot = listHead;

            while (Spot.next != null && Spot.next.data < data) {
                Spot = Spot.next;
            }
            if (Spot.next != null && Spot.next.data == data) {
                listNode tmp = Spot.next;
                Spot.next = tmp.next;
                tmp.next = null;
                return tmp;
            }
            return null;
        }

    public void buildList(LLlist L, Scanner inFile, PrintWriter debugFile) {
    debugFile.println("Entering buildList()");

    while (inFile.hasNext()) {
        String op = inFile.next();
        int data = inFile.nextInt();

        debugFile.println("In buildList(), op = " + op + " ; data = " + data);

        if (op.equals("+")) {
            listNode newNode = new listNode(data);
            listNode Spot = findSpot(L.listHead, newNode);

            insertOneNode(Spot, newNode);

        } else if (op.equals("-")) {
            listNode junk = deleteOneNode(L.listHead, data);

            if (junk != null)
                debugFile.println("In buildList(); data found and node deleted");
            else
                debugFile.println("In buildList(); data not found in the list");

        } else {
            debugFile.println("In buildList(); illegal op = " + op);
        }

        debugFile.println("In buildList(), printing List");
        printList(L, debugFile);
    }

    debugFile.println("Leaving buildList()");
}
    
     void printList(LLlist L, PrintWriter outFile) {
        listNode current = L.listHead; 
        outFile.print("ListHead -> ");

        while (current != null) {
            current.printNode(outFile);
            current = current.next;
        }
        outFile.println("Null");
    }
}
