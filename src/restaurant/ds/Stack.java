package restaurant.ds;

/**
 * 栈（链表实现）—— LIFO
 * 用于订单菜品管理：选菜入栈、撤销栈顶菜品
 *
 * @param <T> 栈中存储的元素类型
 */

public class Stack<T> {

    /** 栈节点内部类 */
    private class Node {
        T data;
        Node next;

        Node(T data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node top;   // 栈顶指针
    private int size;   // 栈中元素数量

    public Stack() {
        this.top = null;
        this.size = 0;
    }

    /**
     * 入栈（Push）
     * @param item 入栈元素
     */
    public void push(T item) {
        Node newNode = new Node(item);
        newNode.next = top;
        top = newNode;
        size++;
    }

    /**
     * 出栈（Pop）—— 移除并返回栈顶元素
     * @return 栈顶元素，栈空时返回 null
     */
    public T pop() {
        if (isEmpty()) return null;
        T data = top.data;
        top = top.next;
        size--;
        return data;
    }

    /**
     * 查看栈顶元素（Peek）—— 不移除
     * @return 栈顶元素，栈空时返回 null
     */
    public T peek() {
        if (isEmpty()) return null;
        return top.data;
    }

    /**
     * 判断栈是否为空
     */
    public boolean isEmpty() {
        return top == null;
    }

    /**
     * 获取栈中元素数量
     */
    public int size() {
        return size;
    }

    /**
     * 清空栈
     */
    public void clear() {
        top = null;
        size = 0;
    }

    /**
     * 获取栈中所有元素的数组表示（从栈底到栈顶）
     * 用于展示订单中已选菜品
     *
     * @param clazz 元素类型的 Class 对象，用于创建类型正确的数组
     * @return 栈底到栈顶的元素数组
     */
    @SuppressWarnings("unchecked")
    public T[] toArray(Class<T> clazz) {
        T[] arr = (T[]) java.lang.reflect.Array.newInstance(clazz, size);
        // 先反转：从栈顶到栈底收集，再翻转得到栈底到栈顶
        Node current = top;
        for (int i = size - 1; i >= 0; i--) {
            arr[i] = current.data;
            current = current.next;
        }
        return arr;
    }

    /**
     * 遍历栈中所有元素（从栈顶到栈底）
     */
    public void traverse() {
        Node current = top;
        int index = 1;
        while (current != null) {
            System.out.println("  " + index++ + ". " + current.data);
            current = current.next;
        }
    }

    @Override
    public String toString() {
        if (isEmpty()) return "[空]";
        StringBuilder sb = new StringBuilder();
        Node current = top;
        while (current != null) {
            sb.insert(0, current.data.toString() + (sb.length() > 0 ? " ← " : ""));
            current = current.next;
        }
        return sb.toString();
    }
}
