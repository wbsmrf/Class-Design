package restaurant.service;

import restaurant.ds.Queue;
import restaurant.model.Order;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 取餐叫号管理服务 —— 使用队列模拟取餐窗口，按下单顺序 FIFO 出餐
 */
public class PickupManager {

    private Queue<Order> pickupQueue;   // 取餐队列
    private int callNumber;             // 当前叫号序号

    public PickupManager() {
        this.pickupQueue = new Queue<>();
        this.callNumber = 0;
    }

    /**
     * 订单加入取餐队列
     * @param order 已提交的订单
     */
    public String enqueue(Order order) {
        if (order.getStatus() != Order.Status.SUBMITTED) {
            return "错误：只有已提交的订单才能加入取餐队列！";
        }
        pickupQueue.enqueue(order);
        int waitingCount = pickupQueue.size();
        return "订单【" + order.getOrderId() + "】已加入取餐队列，" +
               "前方还有 " + (waitingCount - 1) + " 位等待。";
    }

    /**
     * 叫号出餐 —— 从队列头部取出订单
     * @return 操作结果消息
     */
    public String callNext() {
        if (pickupQueue.isEmpty()) {
            return "当前无等待取餐的订单。";
        }

        Order order = pickupQueue.dequeue();
        order.complete();
        callNumber++;

        return "\n============================================\n" +
               "  [叫号] 请取餐！叫号 #" + callNumber + "\n" +
               "  订单号: " + order.getOrderId() + "\n" +
               "  金额: ¥" + String.format("%.2f", order.getTotalAmount()) + "\n" +
               "  完成时间: " + order.getFinishTime().format(
                   DateTimeFormatter.ofPattern("HH:mm:ss")) + "\n" +
               "============================================";
    }

    /**
     * 查看取餐队列
     */
    public String viewQueue() {
        if (pickupQueue.isEmpty()) {
            return "取餐队列为空，暂无等待订单。";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("========== 取餐队列（等待中）==========\n");
        sb.append("当前位置 → 前方 ").append(pickupQueue.size()).append(" 单等待\n");
        sb.append("--------------------------------------\n");

        Order[] orders = pickupQueue.toArray(Order.class);
        for (int i = 0; i < orders.length; i++) {
            Order o = orders[i];
            sb.append(String.format("  第 %d 位 | %s | %d道菜 | ¥%.2f | %s\n",
                i + 1,
                o.getOrderId(),
                o.getDishCount(),
                o.getTotalAmount(),
                o.getCreateTime().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
            ));
        }
        return sb.toString();
    }

    /**
     * 查看队首订单
     */
    public String peekNext() {
        if (pickupQueue.isEmpty()) {
            return "取餐队列为空。";
        }
        Order next = pickupQueue.peek();
        return "下一取餐订单：" + next.toString();
    }

    /**
     * 获取队列中等待数量
     */
    public int getWaitingCount() {
        return pickupQueue.size();
    }

    /**
     * 获取队列实例
     */
    public Queue<Order> getPickupQueue() {
        return pickupQueue;
    }

    /**
     * 获取当前叫号数
     */
    public int getCallNumber() {
        return callNumber;
    }
}
