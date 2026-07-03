package restaurant.ds;

/*
 * 队列（链表实现）—— FIFO
 * 用于取餐叫号：订单按提交顺序入队，先下单先取餐
 *
 * @param <T> 队列中存储的元素类型
 */

public class Queue<T> {

    /** 队列节点内部类 */
    private class Node {
        T data;
        Node next;

        Node(T data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node front;  // 队首指针（出队端）
    private Node rear;   // 队尾指针（入队端）
    private int size;    // 队列中元素数量

    public Queue() {
        this.front = null;
        this.rear = null;
        this.size = 0;
    }

    /*
      入队（Enqueue）—— 元素加入队尾
      @param item 入队元素（尾插法）
     */
    public void enqueue(T item) {
        Node newNode = new Node(item);
        if (isEmpty()) {
            front = newNode;
            rear = newNode;
        } else {
            rear.next = newNode;
            rear = newNode;
        }
        size++;
    }

    /*
      出队（Dequeue）—— 移除并返回队首元素
      @return 队首元素，队列为空时返回 null
     */
    public T dequeue() {
        if (isEmpty()) return null;
        T data = front.data;
        front = front.next;
        if (front == null) {
            rear = null; // 队列已空
        }
        size--;
        return data;
    }

    /*
      查看队首元素（Peek）—— 不移除
      @return 队首元素，队列为空时返回 null
     */
    public T peek() {
        if (isEmpty()) return null;
        return front.data;
    }

    /*
      判断队列是否为空
     */
    public boolean isEmpty() {
        return front == null;
    }

    /*
      获取队列中元素数量
     */
    public int size() {
        return size;
    }

    /*
      清空队列
     */
    public void clear() {
        front = null;
        rear = null;
        size = 0;
    }

    /*
      获取队列中所有元素（从队首到队尾）

      @param clazz 元素类型的 Class 对象，用于创建类型正确的数组
      @return 队首到队尾的元素数组
     */
    @SuppressWarnings("unchecked")
    public T[] toArray(Class<T> clazz) {
        T[] arr = (T[]) java.lang.reflect.Array.newInstance(clazz, size);
        Node current = front;
        int i = 0;
        while (current != null) {
            arr[i++] = current.data;
            current = current.next;
        }
        return arr;
    }

    @Override
    public String toString() {
        if (isEmpty()) return "[队列为空]";
        StringBuilder sb = new StringBuilder();
        Node current = front;
        while (current != null) {
            sb.append(current.data.toString());
            if (current.next != null) sb.append(" → ");
            current = current.next;
        }
        return sb.toString();
    }
}
