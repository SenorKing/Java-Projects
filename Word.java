package project2;

public class Word implements Comparable<Word> {
    private String word;

    public Word(String word) {
        this.word = word;
    }

    public String getWord() {
        return word;
    }

    public void setWord(String word) {
        this.word = word;
    }

    @Override
    public int compareTo(Word otherWord) {
        // Compare words alphabetically
        return this.word.compareTo(otherWord.word);
    }
}
