package project2;

public class UnsortedWordList extends WordList {
    public UnsortedWordList() {
        super();
    }

    @Override
    public void add(Word word) {
        WordNode newNode = new WordNode(word);
        if (length == 0) {
            head.setNext(newNode);
        } else {
            // Append the new node to the end of the list
            last.setNext(newNode);
        }
        last = newNode;
        length++;
    }
}

