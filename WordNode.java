package project2;

public class WordNode {
    private Word data;
    private WordNode next;

    public WordNode(Word data){
        this.data = data;
        this.next = null;
    }

    public Word getData() {
        return data;
    }

    public void setData(Word data) {
        this.data = data;
    }

    public WordNode getNext() {
        return next;
    }

    public void setNext(WordNode next) {
        this.next = next;
    }
}
