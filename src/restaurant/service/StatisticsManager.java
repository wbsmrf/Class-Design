package restaurant.service;

import restaurant.model.Dish;
import restaurant.model.Order;

import java.util.*;

/**
 * 销售统计服务 —— 订单金额统计、菜品销量排名、客单价区间分布
 */
public class StatisticsManager {

    private OrderManager orderManager;
    private DishManager dishManager;

    public StatisticsManager(OrderManager orderManager, DishManager dishManager) {
        this.orderManager = orderManager;
        this.dishManager = dishManager;
    }

    /**
     * 统计每个已完成订单的金额
     * @return 订单号→金额 的映射
     */
    public Map<String, Double> getOrderAmounts() {
        Map<String, Double> amounts = new LinkedHashMap<>();
        List<Order> completed = orderManager.getCompletedOrders();
        for (Order order : completed) {
            amounts.put(order.getOrderId(), order.getTotalAmount());
        }
        return amounts;
    }

    /**
     * 输出每个订单金额
     */
    public String displayOrderAmounts() {
        Map<String, Double> amounts = getOrderAmounts();
        if (amounts.isEmpty()) {
            return "暂无已完成订单。";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("========== 各订单金额 ==========\n");
        for (Map.Entry<String, Double> entry : amounts.entrySet()) {
            sb.append(String.format("  %s → ¥%.2f\n", entry.getKey(), entry.getValue()));
        }
        return sb.toString();
    }

    /**
     * 获取每个菜品销量（从 BST 中读取 salesCount）
     */
    public Map<Integer, Dish> getDishSales() {
        Map<Integer, Dish> sales = new LinkedHashMap<>();
        Dish[] dishes = dishManager.getAllDishes();
        for (Dish d : dishes) {
            if (d.getSalesCount() > 0) {
                sales.put(d.getId(), d);
            }
        }
        return sales;
    }

    /*
      日销量 Top 10 —— 使用排序算法按销量降序排序
      @return 销量前10的菜品列表
     */
    public List<Dish> getTop10Dishes() {
        Dish[] allDishes = dishManager.getAllDishes();

        // 使用归并排序（自定义实现）按销量降序排列
        mergeSort(allDishes, 0, allDishes.length - 1);

        List<Dish> top10 = new ArrayList<>();
        int limit = Math.min(10, allDishes.length);
        for (int i = 0; i < limit; i++) {
            if (allDishes[i].getSalesCount() > 0) {
                top10.add(allDishes[i]);
            }
        }
        return top10;
    }

    /*
      归并排序 —— 按 salesCount 降序
     */
    private void mergeSort(Dish[] arr, int left, int right) {
        if (left < right) {
            int mid = left + (right - left) / 2;
            mergeSort(arr, left, mid);
            mergeSort(arr, mid + 1, right);
            merge(arr, left, mid, right);
        }
    }

    private void merge(Dish[] arr, int left, int mid, int right) {
        int n1 = mid - left + 1;
        int n2 = right - mid;

        Dish[] L = new Dish[n1];
        Dish[] R = new Dish[n2];

        for (int i = 0; i < n1; i++) L[i] = arr[left + i];
        for (int j = 0; j < n2; j++) R[j] = arr[mid + 1 + j];

        int i = 0, j = 0, k = left;
        while (i < n1 && j < n2) {
            // 按销量降序排列
            if (L[i].getSalesCount() >= R[j].getSalesCount()) {
                arr[k++] = L[i++];
            } else {
                arr[k++] = R[j++];
            }
        }
        while (i < n1) arr[k++] = L[i++];
        while (j < n2) arr[k++] = R[j++];
    }

    /**
     * 输出日销量 Top 10
     */
    public String displayTop10() {
        List<Dish> top10 = getTop10Dishes();
        if (top10.isEmpty()) {
            return "暂无销售数据，无法生成 Top 10 排名。";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("========== 日销量 TOP 10 ==========\n");
        sb.append(String.format("%-4s %-6s %-12s %-8s %-8s\n",
            "排名", "编号", "名称", "价格", "销量"));
        sb.append("--------------------------------------\n");
        for (int i = 0; i < top10.size(); i++) {
            Dish d = top10.get(i);
            sb.append(String.format("  %-3d %-6d %-12s ¥%-7.2f %d\n",
                i + 1, d.getId(), d.getName(), d.getPrice(), d.getSalesCount()));
        }
        return sb.toString();
    }

    /*
      计算总营业额
      @return 所有已完成订单的金额总和
     */
    public double getTotalRevenue() {
        double total = 0;
        List<Order> completed = orderManager.getCompletedOrders();
        for (Order order : completed) {
            total += order.getTotalAmount();
        }
        return total;
    }

    /**
     * 输出总营业额
     */
    public String displayTotalRevenue() {
        double total = getTotalRevenue();
        int orderCount = orderManager.getCompletedOrders().size();
        return String.format(
            "========== 营业概览 ==========\n" +
            "已完成订单数: %d\n" +
            "总营业额: ¥%.2f\n" +
            "平均客单价: ¥%.2f\n" +
            "================================",
            orderCount, total,
            orderCount > 0 ? total / orderCount : 0.0
        );
    }

    /*
      客单价区间分布（扩展功能）
      使用桶排序思想，按金额范围分桶计数

      区间划分：0-30 / 30-60 / 60-100 / 100-150 / 150-200 / 200+
     */
    public String displaySpendingDistribution() {
        // 定义客单价区间
        double[] boundaries = {0, 30, 60, 100, 150, 200, Double.MAX_VALUE};
        String[] labels = {"0-30元", "30-60元", "60-100元", "100-150元", "150-200元", "200元以上"};

        int[] buckets = new int[labels.length];
        List<Order> completed = orderManager.getCompletedOrders();

        if (completed.isEmpty()) {
            return "暂无已完成订单，无法统计客单价分布。";
        }

        // 桶排序分配
        for (Order order : completed) {
            double amount = order.getTotalAmount();
            for (int i = 0; i < boundaries.length - 1; i++) {
                if (amount >= boundaries[i] && amount < boundaries[i + 1]) {
                    buckets[i]++;
                    break;
                }
            }
        }

        int total = completed.size();
        StringBuilder sb = new StringBuilder();
        sb.append("========== 客单价区间分布 ==========\n");
        sb.append(String.format("%-12s %-8s %-8s %s\n", "区间", "订单数", "占比", "柱状图"));
        sb.append("--------------------------------------\n");
        for (int i = 0; i < labels.length; i++) {
            double pct = (total > 0) ? (buckets[i] * 100.0 / total) : 0;
            StringBuilder bar = new StringBuilder();
            int barLen = (int) (pct / 2); // 每2%一个字符
            for (int j = 0; j < barLen; j++) bar.append("█");
            sb.append(String.format("%-12s %-8d %-7.1f%% %s\n",
                labels[i], buckets[i], pct, bar.toString()));
        }
        sb.append("--------------------------------------\n");
        sb.append("总订单数: ").append(total).append("\n");
        return sb.toString();
    }

    /*
      完整统计报告
     */
    public String fullReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n");
        sb.append(displayTotalRevenue()).append("\n\n");
        sb.append(displayOrderAmounts()).append("\n\n");
        sb.append(displayTop10()).append("\n\n");
        sb.append(displaySpendingDistribution());
        return sb.toString();
    }
}
