package restaurant.util;

import restaurant.model.Dish;
import restaurant.model.Order;
import restaurant.service.OrderManager;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/*
  文件持久化管理 —— 订单数据保存至文件，支持按日期读取分析（加分项）

  文件格式（CSV）：
    菜品文件: data/dishes.csv
    订单文件: data/orders_yyyy-MM-dd.csv
 */
public class FileManager {

    private static final String DATA_DIR = "data";
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    //菜品数据读写

    /*
      从 CSV 加载初始菜品数据
      格式：id,name,price,category,stock
     */
    public static List<Dish> loadDishesFromFile(String filename) {
        List<Dish> dishes = new ArrayList<>();
        File file = new File(DATA_DIR, filename);

        if (!file.exists()) {
            System.out.println("[提示] 菜品数据文件不存在，将使用默认数据。");
            return null;
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            int lineNum = 0;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue; // 跳过空行和注释

                String[] parts = line.split(",");
                if (parts.length < 5) {
                    System.out.println("[警告] 第" + lineNum + "行格式不正确，已跳过: " + line);
                    continue;
                }
                try {
                    int id = Integer.parseInt(parts[0].trim());
                    String name = parts[1].trim();
                    double price = Double.parseDouble(parts[2].trim());
                    String category = parts[3].trim();
                    int stock = Integer.parseInt(parts[4].trim());
                    dishes.add(new Dish(id, name, price, category, stock));
                } catch (NumberFormatException e) {
                    System.out.println("[警告] 第" + lineNum + "行数字格式错误，已跳过: " + line);
                }
            }
            System.out.println("[成功] 从文件加载了 " + dishes.size() + " 道菜品。");
        } catch (IOException e) {
            System.out.println("[错误] 读取菜品文件失败: " + e.getMessage());
        }
        return dishes.isEmpty() ? null : dishes;
    }

    /*
     保存菜品数据到文件
     */
    public static void saveDishesToFile(String filename, Dish[] dishes) {
        ensureDataDir();
        File file = new File(DATA_DIR, filename);

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            writer.write("# 菜品编号,名称,价格,类别,库存,销量");
            writer.newLine();
            for (Dish d : dishes) {
                writer.write(String.format("%d,%s,%.2f,%s,%d,%d",
                    d.getId(), d.getName(), d.getPrice(),
                    d.getCategory(), d.getStock(), d.getSalesCount()));
                writer.newLine();
            }
            System.out.println("[成功] 菜品数据已保存至 " + file.getPath());
        } catch (IOException e) {
            System.out.println("[错误] 保存菜品数据失败: " + e.getMessage());
        }
    }

    // 订单数据读写

    /*
      保存当天订单到文件
      格式：orderId,status,totalAmount,dishCount,createTime,finishTime,dishList
     */
    public static void saveOrdersToFile(OrderManager orderManager) {
        ensureDataDir();
        String today = LocalDate.now().format(DATE_FMT);
        File file = new File(DATA_DIR, "orders_" + today + ".csv");

        List<Order> orders = orderManager.getAllOrders();
        if (orders.isEmpty()) {
            System.out.println("[提示] 无订单数据需要保存。");
            return;
        }

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            writer.write("# 订单号,状态,总金额,菜品数,创建时间,完成时间,菜品ID列表");
            writer.newLine();
            for (Order o : orders) {
                // 收集菜品 ID 列表
                StringBuilder dishIds = new StringBuilder();
                Dish[] dishes = o.getDishStack().toArray(Dish.class);
                for (int i = 0; i < dishes.length; i++) {
                    if (i > 0) dishIds.append(";");
                    dishIds.append(dishes[i].getId());
                }

                String finishTime = o.getFinishTime() != null
                    ? o.getFinishTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                    : "";

                writer.write(String.format("%s,%s,%.2f,%d,%s,%s,%s",
                    o.getOrderId(),
                    o.getStatus().getLabel(),
                    o.getTotalAmount(),
                    o.getDishCount(),
                    o.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                    finishTime,
                    dishIds.toString()));
                writer.newLine();
            }
            System.out.println("[成功] " + orders.size() + " 条订单已保存至 " + file.getPath());
        } catch (IOException e) {
            System.out.println("[错误] 保存订单数据失败: " + e.getMessage());
        }
    }

    /*
      按日期读取订单文件并做简要分析
      @param dateStr 日期字符串（yyyy-MM-dd）
     */
    public static String analyzeOrdersByDate(String dateStr) {
        File file = new File(DATA_DIR, "orders_" + dateStr + ".csv");
        if (!file.exists()) {
            return "未找到 " + dateStr + " 的订单文件。";
        }

        int orderCount = 0;
        double totalRevenue = 0;
        List<String> orderIds = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                String[] parts = line.split(",");
                if (parts.length >= 3) {
                    orderCount++;
                    orderIds.add(parts[0]);
                    totalRevenue += Double.parseDouble(parts[2]);
                }
            }
        } catch (IOException e) {
            return "[错误] 读取订单文件失败: " + e.getMessage();
        }

        StringBuilder sb = new StringBuilder();
        sb.append("========== 历史订单分析（").append(dateStr).append("）==========\n");
        sb.append("订单数量: ").append(orderCount).append("\n");
        sb.append("总营业额: ¥").append(String.format("%.2f", totalRevenue)).append("\n");
        sb.append("平均客单价: ¥").append(String.format("%.2f",
            orderCount > 0 ? totalRevenue / orderCount : 0)).append("\n");
        sb.append("订单列表: ").append(String.join(", ", orderIds)).append("\n");
        return sb.toString();
    }

    /*
      列出 data 目录下所有订单文件
     */
    public static String listOrderFiles() {
        File dir = new File(DATA_DIR);
        if (!dir.exists() || !dir.isDirectory()) {
            return "data 目录不存在。";
        }

        File[] files = dir.listFiles((d, name) -> name.startsWith("orders_") && name.endsWith(".csv"));
        if (files == null || files.length == 0) {
            return "暂无历史订单文件。";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("========== 历史订单文件 ==========\n");
        for (File f : files) {
            String name = f.getName();
            // 提取日期: orders_yyyy-MM-dd.csv → yyyy-MM-dd
            String date = name.substring(7, 17);
            sb.append(String.format("  %s  (%d bytes)\n", date, f.length()));
        }
        return sb.toString();
    }

    /*
      确保 data 目录存在
     */
    private static void ensureDataDir() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }
}
