package project2;

public class SortedWordList extends WordList {
    public SortedWordList() {
        super();
    }

    @Override
    public void add(Word word) {
        WordNode newNode = new WordNode(word);
        WordNode current = head.getNext();
        WordNode prev = head;

        while (current != null && current.getData().compareTo(word) < 0) {
            prev = current;
            current = current.getNext();
        }

        prev.setNext(newNode);
        newNode.setNext(current);
        length++;
    }
}
