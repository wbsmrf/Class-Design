package restaurant.model;

import restaurant.ds.Stack;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/*
  订单实体类
  每个订单维护一个独立的菜品栈，支持撤销栈顶菜品
 */
public class Order {

    /* 订单状态枚举 */
    public enum Status {
        ORDERING("点餐中"),      // 正在选菜，可撤销
        SUBMITTED("已提交"),     // 已提交，等待取餐
        COMPLETED("已完成");     // 已取餐

        private final String label;
        Status(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    private String orderId;           // 订单号（格式：YYYYMMDD-NNN）
    private Stack<Dish> dishStack;    // 菜品栈（LIFO，支持撤销）
    private double totalAmount;       // 订单总金额
    private LocalDateTime createTime; // 下单时间
    private LocalDateTime finishTime; // 完成时间
    private Status status;            // 订单状态

    public Order(String orderId) {
        this.orderId = orderId;
        this.dishStack = new Stack<>();
        this.totalAmount = 0.0;
        this.createTime = LocalDateTime.now();
        this.finishTime = null;
        this.status = Status.ORDERING;
    }

    //订单操作

    /*
      加菜（入栈）
      @param dish 菜品
     */
    public void pushDish(Dish dish) {
        dishStack.push(dish);
        totalAmount += dish.getPrice();
    }

    /*
      退菜（出栈）—— 撤销最后添加的菜品
      @return 被移除的菜品，栈空返回 null
     */
    public Dish popDish() {
        Dish removed = dishStack.pop();
        if (removed != null) {
            totalAmount -= removed.getPrice();
        }
        return removed;
    }

    /*
      提交订单：锁定状态、计算总金额
     */
    public void submit() {
        this.status = Status.SUBMITTED;
    }

    /*
      完成订单（取餐）
     */
    public void complete() {
        this.status = Status.COMPLETED;
        this.finishTime = LocalDateTime.now();
    }

    //查看订单

    /*
      展示订单详情（从栈底到栈顶显示已选菜品）
     */
    public String display() {
        StringBuilder sb = new StringBuilder();
        sb.append("============================================\n");
        sb.append("  订单号: ").append(orderId).append("\n");
        sb.append("  状态: ").append(status.getLabel()).append("\n");
        sb.append("  时间: ").append(createTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        sb.append("\n");
        sb.append("--------------------------------------------\n");
        sb.append("  已选菜品:\n");

        if (dishStack.isEmpty()) {
            sb.append("    （暂无菜品）\n");
        } else {
            Dish[] dishes = dishStack.toArray(Dish.class);
            for (int i = 0; i < dishes.length; i++) {
                Dish d = dishes[i];
                sb.append(String.format("  %d. %-12s ¥%-8.2f\n",
                    i + 1, d.getName(), d.getPrice()));
            }
        }

        sb.append("--------------------------------------------\n");
        sb.append(String.format("  菜品数量: %-4d  总金额: ¥%-10.2f\n",
            dishStack.size(), totalAmount));
        sb.append("============================================");
        return sb.toString();
    }

    //Getters & Setters

    public String getOrderId() {
        return orderId;
    }

    public Stack<Dish> getDishStack() {
        return dishStack;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public LocalDateTime getFinishTime() {
        return finishTime;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public int getDishCount() {
        return dishStack.size();
    }

    /*
      获取订单日期字符串（yyyy-MM-dd）
     */
    public String getDateString() {
        return createTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    @Override
    public String toString() {
        return String.format("订单[%s] 菜品数:%d 金额:¥%.2f 状态:%s",
            orderId, dishStack.size(), totalAmount, status.getLabel());
    }
}
