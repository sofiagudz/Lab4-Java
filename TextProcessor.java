import java.util.ArrayList;
import java.util.List;

/**
 * Лабораторна робота: Робота з текстом через класи Letter, Word, Sentence, Punctuation, Text
 * Завдання: В кожному реченні змінити перше і останнє слово місцями
 * Тип даних: StringBuffer
 * Виконала студентка групи ІП-31 Гудз Софія
 * Порядковий номер у списку групи: 7
 */
public class TextProcessor {

    public static void main(String[] args) {
        try {
            String inputText = "This program swaps words in sentences. StringBuffer is used for editing text. The task changes the first and last words.";

            System.out.println("Original text:");
            System.out.println(inputText);

            Text text = Text.parse(new StringBuffer(inputText));

            text.normalizeSpaces();

            text.swapFirstLastWords();

            System.out.println("\nModified text:");
            System.out.println(text);

        } catch (Exception e) {
            System.out.println("Unexpected error: " + e.getMessage());
        }
    }
}

// Клас для окремої літери
class Letter {
    private char value;

    public Letter(char value) {
        this.value = value;
    }

    public char getValue() {
        return value;
    }

    @Override
    public String toString() {
        return Character.toString(value);
    }
}

// Клас для розділового знаку
class Punctuation {
    private char value;

    public Punctuation(char value) {
        this.value = value;
    }

    public char getValue() {
        return value;
    }

    @Override
    public String toString() {
        return Character.toString(value);
    }
}

// Клас для слова (масив літер)
class Word {
    private List<Letter> letters;

    public Word(String str) {
        letters = new ArrayList<>();
        for (char c : str.toCharArray()) {
            letters.add(new Letter(c));
        }
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Letter l : letters) {
            sb.append(l.getValue());
        }
        return sb.toString();
    }
}

// Клас для речення (масив слів і розділових знаків)
class Sentence {
    private List<Object> elements; // може містити Word або Punctuation

    public Sentence() {
        elements = new ArrayList<>();
    }

    public void addElement(Object elem) {
        elements.add(elem);
    }

    // Геттер для elements
    public List<Object> getElements() {
        return elements;
    }

    // Сеттер для elements
    public void setElements(List<Object> elements) {
        this.elements = elements;
    }

    // Міняє перше і останнє слово місцями
    public void swapFirstLastWords() {
        List<Word> words = new ArrayList<>();
        for (Object obj : elements) {
            if (obj instanceof Word) words.add((Word) obj);
        }

        if (words.size() > 1) {
            Word first = words.get(0);
            Word last = words.get(words.size() - 1);
            int firstIndex = elements.indexOf(first);
            int lastIndex = elements.indexOf(last);
            elements.set(firstIndex, last);
            elements.set(lastIndex, first);
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Object obj : elements) {
            sb.append(obj.toString());
            if (obj instanceof Word) {
                int idx = elements.indexOf(obj);
                if (idx < elements.size() - 1 && elements.get(idx + 1) instanceof Word) {
                    sb.append(" ");
                }
            }
        }
        return sb.toString();
    }
}

// Клас для тексту (масив речень)
class Text {
    private List<Sentence> sentences;

    public Text() {
        sentences = new ArrayList<>();
    }

    // Парсинг StringBuffer в Text
    public static Text parse(StringBuffer buffer) {
        Text text = new Text();
        String[] rawSentences = buffer.toString().split("(?<=[.!?])");

        for (String raw : rawSentences) {
            String trimmed = raw.trim();
            if (trimmed.isEmpty()) continue;

            Sentence sentence = new Sentence();

            // Визначаємо останній символ, чи це розділовий знак
            char lastChar = trimmed.charAt(trimmed.length() - 1);
            boolean hasPunctuation = lastChar == '.' || lastChar == '!' || lastChar == '?';

            String core = hasPunctuation ? trimmed.substring(0, trimmed.length() - 1) : trimmed;

            // Розбиваємо на слова
            String[] words = core.split("\\s+");
            for (String w : words) {
                sentence.addElement(new Word(w));
            }

            if (hasPunctuation) {
                sentence.addElement(new Punctuation(lastChar));
            }

            text.sentences.add(sentence);
        }
        return text;
    }

    // Замінює всі послідовності табуляцій та пробілів одним пробілом
    public void normalizeSpaces() {
        for (Sentence s : sentences) {
            List<Object> newElements = new ArrayList<>();
            for (Object obj : s.getElements()) {  // використовується геттер
                if (obj instanceof Word) {
                    String str = ((Word) obj).toString().replaceAll("\\s+", " ");
                    newElements.add(new Word(str));
                } else {
                    newElements.add(obj);
                }
            }
            s.setElements(newElements); // використовується сеттер
        }
    }

    // Міняє перше і останнє слово в кожному реченні
    public void swapFirstLastWords() {
        for (Sentence s : sentences) {
            s.swapFirstLastWords();
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Sentence s : sentences) {
            sb.append(s.toString()).append(" ");
        }
        return sb.toString().trim();
    }
}
