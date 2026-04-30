package Project2;
import java.io.PrintWriter;
import java.util.Scanner;
import java.io.File;
import java.io.IOException;


public class KingA_project2_main {
    static class ListNode {
        int data;
        ListNode next;

        ListNode(int d) {
            data = d;
            next = null;
        }

        String printString() {
            if (next != null){
                return "(" + data + "," + next.data + ") ->";
            } else {   
                return "(" + data + ", null) ->";     
            }
        }
    }
    
    static class Htable{    
        char op;// either '+' or '- or '?'
        int data;
        int bucketSize;
        ListNode[] hashTable;

        public Htable(int bucketSize) {
            this.bucketSize = bucketSize;   
            hashTable = new ListNode[bucketSize];
        
            for (int i = 0; i < bucketSize; i++) {
                hashTable[i] = new ListNode(-9999);// Reference to a dummy node
            }
        }

        /* HashInt */ 
        public int hashInt(int data){
            int sum = 0;
            
            for(int pos = 1; data > 0; pos++){
                int digit = data % 10;
                sum += digit * pos;
                data /= 10;
            }
            return sum % bucketSize;
        }

        
        /* informationProcessing */ 
        void informationProcessing(Scanner inFile, PrintWriter outFile1, PrintWriter logFile){
            logFile.println("*** enter informationProcessing method ***");
            
            while (inFile.hasNext()) {//repeat until inFile is empty
                boolean flag = true;
                char op = inFile.next().charAt(0);
                int data = inFile.nextInt();

                int index = hashInt(data);
                logFile.println("In informationProcessing: op=" + op + " data=" + data + " index=" + index);
                outFile1.println("In informationProcessing: op=" + op + " data=" + data + " index=" + index);

                logFile.println("*** Print list before operation **");
                printList(index, logFile);

                if (op == '+') {
                    logFile.println("*** Call hashInsert() ***");
                    hashInsert(index, data, logFile);
                } else if (op == '-') {
                    logFile.println("*** Call hashDelete() ***");
                    hashDelete(index, data, logFile);
                } else if (op == '?') {
                    logFile.println("*** Call hashRetrieval() ***");
                    hashRetrieval(index, data, logFile);
                } else {
                    logFile.println("*** op is an unrecognize operation!");
                    flag = false;
                }

                if (flag == true) {
                    logFile.println("*** Print list after operation ***");
                    printList(index, logFile);
                    outFile1.println("*** printing Hash Table after a valid operation");
                    printHashTable(outFile1);
                }
            }
            logFile.println("*** leaving informationProcessing method ***");
        }

        /* findSpot */ 
         ListNode findSpot(int index, int data, PrintWriter logFile){
            logFile.println("*** entering findSpot method. Index = " + index + " data = " + data);
            ListNode spot = hashTable[index]; // points to dummy node of hashTable [index]
            while(spot.next != null && spot.next.data < data){
                spot = spot.next;
            }     
            logFile.println("*** leaving findSpot method. Spot data = " + spot.data);
            return spot;
        }

        /* hashInsert */
        void hashInsert(int index, int data, PrintWriter logFile){
            logFile.println("*** entering hashInsert method; Index = " + index + " data = " + data);
            ListNode spot = findSpot(index, data, logFile);
            if(spot.next != null && spot.next.data == data){
                logFile.println("*** Warning, data is already in the database! No insertion!");
            } else {
                logFile.println("*** Printing list before hashInsert operation***");
                printList(index, logFile);
                ListNode newNode = new ListNode(data);
                newNode.next = spot.next;
                spot.next = newNode;
                logFile.println("*** Printing list after hashInsert operation***");
                printList(index, logFile);
            }
            logFile.println("*** Leaving hashInsert () ***");
        }

        /* hashDelete */
        void hashDelete(int index, int data, PrintWriter logFile){
            logFile.println("*** entering hashDelete method; Index = " + index + " data = " + data);
            ListNode spot = findSpot(index, data, logFile);
            if(spot.next == null || spot.next.data != data){
                logFile.println("*** Warning: data is *not* in the hashTable!");
            } else {
                logFile.println("*** Printing list before hashDelete operation***");
                printList(index, logFile);  
                ListNode temp = spot.next;
                spot.next = temp.next;
                temp.next = null;

                logFile.println("*** Printing list after hashDelete operation ***");
                printList(index, logFile);
            }
            logFile.println("*** Leaving hashDelete () ***");
        }

        /* hashRetrieval */
        void hashRetrieval(int index, int data, PrintWriter logFile){
            logFile.println("*** entering hashRetrieval; Index = " + index + " data = " + data);
            ListNode spot = findSpot(index, data, logFile); 
            if(spot.next == null || spot.next.data != data){
                logFile.println("*** Warning: the record is *not* in the database!");
            } else {
                logFile.println("*** Yes, the record is in the database!");
            }

            logFile.println("*** Leaving hashRetrieval operation ***");
        }

        /* printList */
        void printList(int index, PrintWriter oFile){
            oFile.println("hashTable [" + index + "]: ");
            ListNode current = hashTable[index];
            while(current != null){
                oFile.print(current.printString());
                current = current.next;
            }
            oFile.println("null");
        }

        /* printHashTable */
        void printHashTable(PrintWriter oFile){
            for(int i = 0; i < bucketSize; i++){
                printList(i, oFile);
            }
        }


    }

     public static void main(String[] args) throws IOException {
     if(args.length != 4){
            System.out.println("Program needs 4 arguments");
            return;
        }

        Scanner inFile = new Scanner(new File(args[0]));
        int bucketSize = Integer.parseInt(args[1]);
        PrintWriter outFile1 = new PrintWriter(args[2]);
        PrintWriter logFile = new PrintWriter(args[3]);

        Htable hashTable = new Htable(bucketSize);
        hashTable.informationProcessing(inFile, outFile1, logFile);
        outFile1.println("*** Final Hash Table ***");
        hashTable.printHashTable(outFile1);

        inFile.close();
        outFile1.close();
        logFile.close();
    }
}
