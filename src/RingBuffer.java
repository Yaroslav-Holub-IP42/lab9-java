/**
 * Потокобезпечний кільцевий буфер: зв'язний список, замкнений у кільце.
 * head вказує на елемент, який буде прочитано, tail на місце для наступного запису.
 * Якщо head і tail збігаються, буфер порожній, тому одна комірка кільця завжди вільна.
 */
public class RingBuffer<T> {

    private static class Node<T> {
        T value;
        Node<T> next;
    }

    private Node<T> head;
    private Node<T> tail;

    public RingBuffer(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Місткість буфера має бути додатною: " + capacity);
        }
        Node<T> first = new Node<>();
        Node<T> last = first;
        for (int i = 0; i < capacity; i++) {
            last.next = new Node<>();
            last = last.next;
        }
        last.next = first;   // замикаємо список у кільце
        head = first;
        tail = first;
    }

    /** Додає елемент; якщо буфер повний, чекає, поки з'явиться місце. */
    public synchronized void put(T value) throws InterruptedException {
        while (tail.next == head) {
            wait();
        }
        tail.value = value;
        tail = tail.next;
        notifyAll();
    }

    /** Видобуває елемент; якщо буфер порожній, чекає, поки з'являться дані. */
    public synchronized T take() throws InterruptedException {
        while (head == tail) {
            wait();
        }
        T value = head.value;
        head.value = null;
        head = head.next;
        notifyAll();
        return value;
    }
}
