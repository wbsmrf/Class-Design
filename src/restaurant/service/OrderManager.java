package restaurant.service;

import restaurant.model.Dish;
import restaurant.model.Order;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 订单管理服务 —— 负责下单、退单、订单查询
 */
public class OrderManager {

    private List<Order> allOrders;       // 所有订单（含进行中和已完成）
    private int dailySequence;           // 当日序号
    private String currentDate;          // 当前日期字符串
    private DishManager dishManager;     // 菜品管理引用

    public OrderManager(DishManager dishManager) {
        this.allOrders = new ArrayList<>();
        this.dailySequence = 0;
        this.currentDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        this.dishManager = dishManager;
    }

    /**
     * 生成订单号：年月日-序号（如 20260618-001）
     */
    public String generateOrderId() {
        // 检查是否跨天，重置序号
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        if (!today.equals(currentDate)) {
            currentDate = today;
            dailySequence = 0;
        }
        dailySequence++;
        return String.format("%s-%03d", currentDate, dailySequence);
    }

    /**
     * 创建新订单
     * @return 新订单对象
     */
    public Order createOrder() {
        String orderId = generateOrderId();
        Order order = new Order(orderId);
        allOrders.add(order);
        return order;
    }

    /**
     * 向订单添加菜品（入栈）
     * @return 操作结果消息
     */
    public String addDishToOrder(Order order, int dishId) {
        if (order.getStatus() != Order.Status.ORDERING) {
            return "错误：该订单已提交，无法添加菜品！";
        }

        Dish dish = dishManager.searchById(dishId);
        if (dish == null) {
            return "错误：菜品编号 " + dishId + " 不存在！";
        }
        if (dish.getStock() <= 0) {
            return "错误：菜品【" + dish.getName() + "】库存不足！";
        }

        order.pushDish(dish);
        return "成功：已将【" + dish.getName() + "】加入订单，当前金额 ¥" +
               String.format("%.2f", order.getTotalAmount());
    }

    /**
     * 撤销订单中最后一道菜（出栈）
     * @return 操作结果消息
     */
    public String removeLastDish(Order order) {
        if (order.getStatus() != Order.Status.ORDERING) {
            return "错误：该订单已提交，无法退菜！";
        }

        Dish removed = order.popDish();
        if (removed == null) {
            return "提示：订单中已无菜品可退！";
        }
        return "成功：已撤销【" + removed.getName() + "】，当前金额 ¥" +
               String.format("%.2f", order.getTotalAmount());
    }

    /**
     * 提交订单：锁定状态，库存扣减，销量增加
     * @return 操作结果消息
     */
    public String submitOrder(Order order) {
        if (order.getStatus() != Order.Status.ORDERING) {
            return "错误：该订单已提交过！";
        }
        if (order.getDishCount() == 0) {
            return "错误：订单为空，请先添加菜品！";
        }

        // 扣减库存、增加销量
        Dish[] dishes = order.getDishStack().toArray(Dish.class);
        for (Dish d : dishes) {
            dishManager.reduceStock(d.getId(), 1);
            dishManager.incrementSales(d.getId());
        }

        order.submit();
        return "成功：订单【" + order.getOrderId() + "】已提交，总金额 ¥" +
               String.format("%.2f", order.getTotalAmount());
    }

    /**
     * 按订单号查找订单
     */
    public Order findOrderById(String orderId) {
        for (Order order : allOrders) {
            if (order.getOrderId().equals(orderId)) {
                return order;
            }
        }
        return null;
    }

    /**
     * 获取所有订单
     */
    public List<Order> getAllOrders() {
        return allOrders;
    }

    /**
     * 获取已提交的订单（等待取餐 + 已完成）
     */
    public List<Order> getSubmittedOrders() {
        List<Order> result = new ArrayList<>();
        for (Order order : allOrders) {
            if (order.getStatus() == Order.Status.SUBMITTED ||
                order.getStatus() == Order.Status.COMPLETED) {
                result.add(order);
            }
        }
        return result;
    }

    /**
     * 获取已完成的订单
     */
    public List<Order> getCompletedOrders() {
        List<Order> result = new ArrayList<>();
        for (Order order : allOrders) {
            if (order.getStatus() == Order.Status.COMPLETED) {
                result.add(order);
            }
        }
        return result;
    }

    /**
     * 按日期筛选已完成订单
     */
    public List<Order> getCompletedOrdersByDate(String dateStr) {
        List<Order> result = new ArrayList<>();
        for (Order order : allOrders) {
            if (order.getStatus() == Order.Status.COMPLETED &&
                order.getDateString().equals(dateStr)) {
                result.add(order);
            }
        }
        return result;
    }

    /**
     * 展示所有订单概要
     */
    public String listAllOrders() {
        if (allOrders.isEmpty()) {
            return "暂无订单记录。";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("========== 全部订单 ==========\n");
        for (Order order : allOrders) {
            sb.append(order.toString()).append("\n");
        }
        return sb.toString();
    }
}
