package org.miui.animation.utils;

public class LinkNode<T extends LinkNode> {

    public T next;

    public void addToTail(T node) {
        LinkNode<T> head = this;
        do {
            if (head == node) {
                return;
            }
            if (head.next == null) {
                break;
            }
            head = head.next;
        } while (true);
        head.next = (T) node;
    }

    public T remove() {
        T node = next;
        next = null;
        return node;
    }

    public T destroy() {
        LinkNode<T> node;
        do {
            node = remove();
        } while (node != null);
        return null;
    }

    public int size() {
        int i = 0;
        LinkNode<T> head = this;
        while (head.next != null) {
            i++;
            head = head.next;
        }
        return i;
    }
}
