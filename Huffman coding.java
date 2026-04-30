package project4;
/*  
Language: Java
Project Name: Huffman coding
*/

import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

public class KingA_project04_main {
    static class HtreeNode {
        int prob;
        String chStr, code;
        HtreeNode next, left, right;

        public HtreeNode (String c, int p, String cd, HtreeNode n, HtreeNode l, HtreeNode r) {
            chStr = c;
            prob = p;
            code = cd;
            next = n;
            left = l;
            right = r;
        }

        public void printNode(HtreeNode T, PrintWriter fileOut) {
            fileOut.print("(\"" + T.chStr + "\", " + T.prob + ", \"" + T.code + "\") -> ");
        }
    }

    //HuffmanCoding class
    static class HuffmanCoding {
        static HtreeNode listHead;
        HtreeNode Root;

        public HuffmanCoding() {
            listHead = new HtreeNode( "dummy", 0, "", null, null, null );
            Root = null;
        }   

        public static HtreeNode findSpot(HtreeNode listHead, HtreeNode newNode ) {
            HtreeNode Spot = listHead;
            while (Spot.next != null && newNode.prob > Spot.next.prob) {
                Spot = Spot.next;
            }
            return Spot;
        }


        public void listInsert(HtreeNode Spot, HtreeNode newNode ) {
            newNode.next = Spot.next;
            Spot.next = newNode;;
        }

        public void printList(HtreeNode listHead, PrintWriter outFile) throws IOException {
            HtreeNode current = listHead.next;
            while (current != null) {
                current.printNode(current, outFile);
                current = current.next;
            }
            outFile.write("null\n");
        }
        

        public HtreeNode constructHuffmanLList(Scanner inFile, PrintWriter logFile) throws IOException {
            logFile.println("*** Entering constructHuffmanLList () method ***");
            listHead = new HtreeNode( "dummy", 0, "", null, null, null );
            
            while (inFile.hasNext()) {//repeat until inFile is empty. Step 2 to 6
                String chStr = inFile.next();
                int prob = inFile.nextInt();
                HtreeNode newNode = new HtreeNode(chStr, prob, "", null, null, null);
                HtreeNode Spot = findSpot(listHead, newNode);
                listInsert(Spot, newNode);
                logFile.println("In constructHuffmanLList () printing list after inserting a newNode");
                printList(listHead, logFile);
            }
            logFile.println("“*** Ending constructHuffmanLList () method and returning listHead”");
            return listHead;
        }

        HtreeNode constructHuffmanBinTree(HtreeNode listHead, PrintWriter logFile) throws IOException {
            logFile.println("*** Entering constructHuffmanBinTree () method ***");

            while (listHead.next.next != null) { //repeat until only one node
                HtreeNode newNode = new HtreeNode("", 0, "", null, null, null);
                newNode.prob = listHead.next.prob + listHead.next.next.prob;
                newNode.chStr = listHead.next.chStr + listHead.next.next.chStr;
                newNode.left = listHead.next;
                newNode.right = listHead.next.next;
                newNode.next = null;

                logFile.println("*** In constructHuffmanBinTree, printing newNode ***");
                newNode.printNode(newNode, logFile);

                HtreeNode Spot = findSpot(listHead, newNode);
                listInsert(Spot, newNode);

                listHead.next = listHead.next.next.next; //remove two smallest prob from the list
                
                printList(listHead, logFile);
            }
            logFile.println("*** Ending constructHuffmanBinTree method, printing the list after inserting newNode ***");
            return listHead.next;
        }

        public static boolean isLeaf(HtreeNode T){
            if(T.left == null && T.right == null){
                return true;
            }
            return false;
        }

        //pre-order traversal
        public static void preOrderTraversal(HtreeNode T, PrintWriter outFile1) {
            if (T == null) return;

            if(isLeaf(T)) {
                T.printNode(T, outFile1);
            } else {
            T.printNode(T, outFile1);
            preOrderTraversal(T.left, outFile1);
            preOrderTraversal(T.right, outFile1);
            }
        }
        

        //in-order traversal
        public static void inOrderTraversal(HtreeNode T, PrintWriter outFile1) {
            if (T == null) return;

            if(isLeaf(T)){
                T.printNode(T, outFile1);
            } else {    
            inOrderTraversal(T.left, outFile1);
            T.printNode(T, outFile1);
            inOrderTraversal(T.right, outFile1);
            }
        }

        //post-order traversal
        public static void postOrderTraversal(HtreeNode T, PrintWriter outFile1) {
            if (T == null) return;

            if (isLeaf(T)) {
                T.printNode(T, outFile1);
            } else {
                postOrderTraversal(T.left, outFile1);
                postOrderTraversal(T.right, outFile1);
                T.printNode(T, outFile1);
            }
        }

        public static void constructCharCode(HtreeNode T, String code, PrintWriter outFile1) {
            if (isLeaf(T)) {
                T.code = code;
                outFile1.println("chStr = " + T.chStr + " code = " + T.code);
            } else {
                constructCharCode(T.left, code + "0", outFile1);//string concatenation
                constructCharCode(T.right, code + "1", outFile1);
            }
        }
    }

    public static void main(String[] args) throws IOException {
        if(args.length != 3){
            System.out.println("Program needs 3 arguments <inFile> <outFile> <logFile>");
            return;
        }

        Scanner inFile = new Scanner(new FileReader(args[0]));
        PrintWriter outFile1 = new PrintWriter(args[1]);
        PrintWriter logFile = new PrintWriter(args[2]);
        
        HuffmanCoding huffman = new HuffmanCoding();
            
        HtreeNode listHead = huffman.constructHuffmanLList(inFile, logFile);
        outFile1.println("In main (): printing list after list is constructed");
        huffman.printList(listHead, outFile1);

        HtreeNode Root = huffman.constructHuffmanBinTree(listHead, logFile);

        outFile1.println("In main (): printing character codes");
        HuffmanCoding.constructCharCode(Root, "", outFile1);//empty string as initial code

        outFile1.println("In main (): printing pre-Order traversal of the tree");
        HuffmanCoding.preOrderTraversal(Root, outFile1);
        outFile1.println();

        outFile1.println("In main(): printing inOrder traversal of the tree");
        HuffmanCoding.inOrderTraversal(Root, outFile1);
        outFile1.println();

        outFile1.println("In main(): printing postOrder traversal of the tree");
        HuffmanCoding.postOrderTraversal(Root,outFile1);
        outFile1.println();

        inFile.close();
        outFile1.close();
        logFile.close();
    }
}


