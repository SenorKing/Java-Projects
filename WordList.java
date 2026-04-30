package project2;

public abstract class WordList {
    protected WordNode head;
    protected WordNode last;
    protected int length;

    public WordList() {
        // Initialize an empty list with the head pointing to an empty node
        head = new WordNode(null);
        last = head;
        length = 0;
    }

    public abstract void add(Word word);
}
