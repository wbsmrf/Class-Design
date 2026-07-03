package restaurant;

import restaurant.ds.BST;
import restaurant.ds.Stack;
import restaurant.ds.Queue;
import restaurant.model.Dish;
import restaurant.model.Order;
import restaurant.service.*;
import restaurant.util.FileManager;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

/*
 * 餐厅点餐与订单管理系统 — 主控台入口
 *
 * 核心数据结构：
 *   二叉排序树 (BST)   — 菜品管理
 *   栈 (Stack)         — 订单菜品撤销
 *   队列 (Queue)       — 取餐叫号
 *   归并排序 (MergeSort)— 销量排名
 *   桶排序思想          — 客单价区间分布
 */
public class Main {

    private static Scanner scanner = new Scanner(System.in);

    // 服务层
    private static DishManager dishManager;
    private static OrderManager orderManager;
    private static PickupManager pickupManager;
    private static StatisticsManager statisticsManager;

    // 当前正在操作的订单
    private static Order currentOrder = null;

    public static void main(String[] args) {
        // 初始化系统
        initSystem();

        // 主菜单循环
        boolean running = true;
        while (running) {
            printMainMenu();
            String choice = readLine("请选择操作: ").trim();

            switch (choice) {
                case "1": menuDishManagement(); break;
                case "2": menuOrderProcessing(); break;
                case "3": menuPickupCalling(); break;
                case "4": menuStatistics(); break;
                case "5": menuFileOperations(); break;
                case "0":
                    running = false;
                    // 退出前保存数据
                    System.out.print("\n是否保存数据到文件？(y/n): ");
                    if (readLine("").trim().equalsIgnoreCase("y")) {
                        saveAllData();
                    }
                    break;
                default:
                    System.out.println("无效选择，请重新输入！");
            }
        }

        System.out.println("\n感谢使用餐厅点餐与订单管理系统，再见！");
        scanner.close();
    }

    // ==================== 系统初始化 ====================

    private static void initSystem() {
        System.out.println("============================================");
        System.out.println("     餐厅点餐与订单管理系统");
        System.out.println("     数据结构与算法课程设计");
        System.out.println("============================================\n");

        dishManager = new DishManager();
        orderManager = new OrderManager(dishManager);
        pickupManager = new PickupManager();
        statisticsManager = new StatisticsManager(orderManager, dishManager);

        // 加载初始菜品数据
        System.out.println("正在初始化菜品数据...");
        List<Dish> dishes = FileManager.loadDishesFromFile("dishes.csv");

        if (dishes != null) {
            // 从文件加载
            for (Dish d : dishes) {
                dishManager.addDish(d);
            }
        } else {
            // 使用默认菜品数据
            loadDefaultDishes();
        }

        System.out.println("系统初始化完成！共加载 " + dishManager.getDishCount() + " 道菜品。\n");
    }

    /*
      加载默认菜品数据（当文件不存在时使用）
     */
    private static void loadDefaultDishes() {
        dishManager.addDish(101, "宫保鸡丁",   28.00, "热菜", 50);
        dishManager.addDish(102, "鱼香肉丝",   26.00, "热菜", 45);
        dishManager.addDish(103, "麻婆豆腐",   18.00, "热菜", 60);
        dishManager.addDish(104, "糖醋里脊",   32.00, "热菜", 40);
        dishManager.addDish(105, "回锅肉",     30.00, "热菜", 35);
        dishManager.addDish(201, "凉拌黄瓜",   12.00, "凉菜", 30);
        dishManager.addDish(202, "皮蛋豆腐",   15.00, "凉菜", 25);
        dishManager.addDish(203, "口水鸡",     22.00, "凉菜", 20);
        dishManager.addDish(301, "番茄蛋汤",   10.00, "汤品", 40);
        dishManager.addDish(302, "酸辣汤",     14.00, "汤品", 35);
        dishManager.addDish(303, "紫菜蛋花汤",  8.00, "汤品", 50);
        dishManager.addDish(401, "蛋炒饭",     15.00, "主食", 60);
        dishManager.addDish(402, "扬州炒饭",   20.00, "主食", 45);
        dishManager.addDish(403, "牛肉面",     22.00, "主食", 30);
        dishManager.addDish(404, "炸酱面",     18.00, "主食", 35);
        dishManager.addDish(501, "可乐",        5.00, "饮品", 100);
        dishManager.addDish(502, "雪碧",        5.00, "饮品", 100);
        dishManager.addDish(503, "橙汁",        8.00, "饮品", 80);
        dishManager.addDish(504, "矿泉水",      3.00, "饮品", 200);
        dishManager.addDish(505, "酸梅汤",      6.00, "饮品", 60);
        System.out.println("[成功] 已加载默认菜品数据（共 " + dishManager.getDishCount() + " 道）。");
    }

    // ==================== 主菜单 ====================

    private static void printMainMenu() {
        System.out.println("\n=============================================");
        System.out.println("              主 菜 单");
        System.out.println("---------------------------------------------");
        System.out.println("  1. 菜品管理 (BST)      — 增删改查/浏览");
        System.out.println("  2. 订单处理 (Stack)    — 下单/退单");
        System.out.println("  3. 取餐叫号 (Queue)    — 队列出餐");
        System.out.println("  4. 销售统计 (Sort)     — Top10/营业额");
        System.out.println("  5. 文件管理 (File IO)  — 保存/历史分析");
        System.out.println("  0. 退出系统");
        System.out.println("=============================================");
    }

    // 模块1：菜品管理

    private static void menuDishManagement() {
        boolean back = false;
        while (!back) {
            System.out.println("\n=============================================");
            System.out.println("  菜品管理 (BST 二叉排序树)");
            System.out.println("---------------------------------------------");
            System.out.println("  1. 浏览全部菜品 (中序遍历)");
            System.out.println("  2. 按编号查询菜品");
            System.out.println("  3. 按名称模糊搜索");
            System.out.println("  4. 按类别筛选");
            System.out.println("  5. 添加新菜品");
            System.out.println("  6. 修改菜品信息");
            System.out.println("  7. 删除菜品");
            System.out.println("  0. 返回主菜单");
            System.out.println("=============================================");

            switch (readLine("请选择: ").trim()) {
                case "1":
                    System.out.println(dishManager.listAllDishes());
                    break;
                case "2":
                    searchDishById();
                    break;
                case "3":
                    String kw = readLine("请输入菜品名称关键字: ");
                    String result = dishManager.searchByName(kw);
                    System.out.println(result != null ? result : "未找到匹配的菜品。");
                    break;
                case "4":
                    String cat = readLine("请输入类别（热菜/凉菜/汤品/主食/饮品）: ");
                    String catResult = dishManager.searchByCategory(cat);
                    System.out.println(catResult != null ? catResult : "未找到该类别的菜品。");
                    break;
                case "5":
                    addNewDish();
                    break;
                case "6":
                    updateDish();
                    break;
                case "7":
                    deleteDish();
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    System.out.println("无效选择！");
            }
        }
    }

    private static void searchDishById() {
        try {
            int id = Integer.parseInt(readLine("请输入菜品编号: "));
            Dish dish = dishManager.searchById(id);
            if (dish != null) {
                System.out.println("\n查询结果：");
                System.out.println(dish.toString());
            } else {
                System.out.println("未找到编号为 " + id + " 的菜品。");
            }
        } catch (NumberFormatException e) {
            System.out.println("错误：请输入有效数字！");
        }
    }

    private static void addNewDish() {
        try {
            System.out.println("\n--- 添加新菜品 ---");
            int id = Integer.parseInt(readLine("编号: "));
            if (dishManager.searchById(id) != null) {
                System.out.println("错误：编号 " + id + " 已存在！");
                return;
            }
            String name = readLine("名称: ");
            double price = Double.parseDouble(readLine("价格: "));
            String category = readLine("类别: ");
            int stock = Integer.parseInt(readLine("库存: "));

            if (dishManager.addDish(id, name, price, category, stock)) {
                System.out.println("成功：菜品【" + name + "】已添加。");
            } else {
                System.out.println("添加失败！");
            }
        } catch (NumberFormatException e) {
            System.out.println("错误：请输入有效数字！");
        }
    }

    private static void updateDish() {
        try {
            int id = Integer.parseInt(readLine("请输入要修改的菜品编号: "));
            Dish dish = dishManager.searchById(id);
            if (dish == null) {
                System.out.println("未找到编号为 " + id + " 的菜品。");
                return;
            }
            System.out.println("当前信息: " + dish.toString());
            System.out.println("（直接回车表示不修改该项）");

            String name = readLine("新名称 [" + dish.getName() + "]: ");
            String priceStr = readLine("新价格 [" + dish.getPrice() + "]: ");
            String category = readLine("新类别 [" + dish.getCategory() + "]: ");
            String stockStr = readLine("新库存 [" + dish.getStock() + "]: ");

            double price = priceStr.isEmpty() ? -1 : Double.parseDouble(priceStr);
            int stock = stockStr.isEmpty() ? -1 : Integer.parseInt(stockStr);

            if (dishManager.updateDish(id,
                    name.isEmpty() ? null : name,
                    price,
                    category.isEmpty() ? null : category,
                    stock)) {
                System.out.println("成功：菜品信息已更新。");
            }
        } catch (NumberFormatException e) {
            System.out.println("错误：请输入有效数字！");
        }
    }

    private static void deleteDish() {
        try {
            int id = Integer.parseInt(readLine("请输入要删除的菜品编号: "));
            Dish dish = dishManager.searchById(id);
            if (dish == null) {
                System.out.println("未找到编号为 " + id + " 的菜品。");
                return;
            }
            System.out.println("确认删除以下菜品？");
            System.out.println(dish.toString());
            String confirm = readLine("确认删除？(y/n): ");
            if (confirm.equalsIgnoreCase("y")) {
                dishManager.removeDish(id);
                System.out.println("成功：菜品【" + dish.getName() + "】已删除。");
            } else {
                System.out.println("已取消删除。");
            }
        } catch (NumberFormatException e) {
            System.out.println("错误：请输入有效数字！");
        }
    }

    //模块2：订单处理

    private static void menuOrderProcessing() {
        boolean back = false;
        while (!back) {
            System.out.println("\n=============================================");
            System.out.println("  订单处理 (Stack 栈)");
            System.out.println("  当前订单: " +
                (currentOrder != null ? currentOrder.getOrderId() + " (" + currentOrder.getDishCount() + "道菜)" : "无"));
            System.out.println("---------------------------------------------");
            System.out.println("  1. 创建新订单");
            System.out.println("  2. 添加菜品到订单 (入栈)");
            System.out.println("  3. 撤销最后一道菜 (出栈)");
            System.out.println("  4. 查看当前订单详情");
            System.out.println("  5. 提交订单 -> 进入取餐队列");
            System.out.println("  6. 查看全部订单");
            System.out.println("  0. 返回主菜单");
            System.out.println("=============================================");

            switch (readLine("请选择: ").trim()) {
                case "1":
                    createNewOrder();
                    break;
                case "2":
                    addDishToCurrentOrder();
                    break;
                case "3":
                    removeLastDishFromCurrentOrder();
                    break;
                case "4":
                    viewCurrentOrder();
                    break;
                case "5":
                    submitCurrentOrder();
                    break;
                case "6":
                    System.out.println(orderManager.listAllOrders());
                    break;
                case "0":
                    // 如果有未提交的订单，提示
                    if (currentOrder != null && currentOrder.getStatus() == Order.Status.ORDERING) {
                        System.out.println("[警告] 当前有未提交的订单【" + currentOrder.getOrderId() + "】，将自动放弃。");
                        currentOrder = null;
                    }
                    back = true;
                    break;
                default:
                    System.out.println("无效选择！");
            }
        }
    }

    private static void createNewOrder() {
        if (currentOrder != null && currentOrder.getStatus() == Order.Status.ORDERING) {
            System.out.println("[警告] 当前还有未提交的订单【" + currentOrder.getOrderId() + "】，请先提交或放弃。");
            return;
        }
        currentOrder = orderManager.createOrder();
        System.out.println("[成功] 新订单已创建: " + currentOrder.getOrderId());
        System.out.println("请浏览菜品后选择添加（可输入 'menu' 查看菜品列表）。");
    }

    private static void addDishToCurrentOrder() {
        if (currentOrder == null) {
            System.out.println("[警告] 请先创建订单！");
            return;
        }
        if (currentOrder.getStatus() != Order.Status.ORDERING) {
            System.out.println("[警告] 该订单已提交，无法修改！");
            return;
        }

        // 显示菜品列表供参考
        System.out.println(dishManager.listAllDishes());

        String input = readLine("请输入要添加的菜品编号（或输入 'done' 结束）: ");
        if (input.equalsIgnoreCase("done")) return;

        try {
            int dishId = Integer.parseInt(input);
            String result = orderManager.addDishToOrder(currentOrder, dishId);
            System.out.println(result);
        } catch (NumberFormatException e) {
            System.out.println("错误：请输入有效编号！");
        }
    }

    private static void removeLastDishFromCurrentOrder() {
        if (currentOrder == null) {
            System.out.println("[警告] 请先创建订单！");
            return;
        }
        System.out.println(orderManager.removeLastDish(currentOrder));
    }

    private static void viewCurrentOrder() {
        if (currentOrder == null) {
            System.out.println("[提示] 当前没有进行中的订单。");
            return;
        }
        System.out.println(currentOrder.display());
    }

    private static void submitCurrentOrder() {
        if (currentOrder == null) {
            System.out.println("[警告] 请先创建订单！");
            return;
        }
        System.out.println(currentOrder.display());
        String confirm = readLine("确认提交订单？(y/n): ");
        if (confirm.equalsIgnoreCase("y")) {
            String result = orderManager.submitOrder(currentOrder);
            System.out.println(result);

            if (result.startsWith("成功")) {
                // 提交后自动加入取餐队列
                String queueResult = pickupManager.enqueue(currentOrder);
                System.out.println(queueResult);
                currentOrder = null; // 清空当前订单引用
            }
        }
    }

    // 模块3：取餐叫号

    private static void menuPickupCalling() {
        boolean back = false;
        while (!back) {
            System.out.println("\n=============================================");
            System.out.println("  取餐叫号 (Queue 队列)");
            System.out.println("  等待取餐: " + pickupManager.getWaitingCount() + " 单");
            System.out.println("  已叫号:   " + pickupManager.getCallNumber() + " 单");
            System.out.println("---------------------------------------------");
            System.out.println("  1. 查看取餐队列");
            System.out.println("  2. 叫号出餐 (Dequeue)");
            System.out.println("  3. 查看下一取餐订单");
            System.out.println("  0. 返回主菜单");
            System.out.println("=============================================");

            switch (readLine("请选择: ").trim()) {
                case "1":
                    System.out.println(pickupManager.viewQueue());
                    break;
                case "2":
                    System.out.println(pickupManager.callNext());
                    break;
                case "3":
                    System.out.println(pickupManager.peekNext());
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    System.out.println("无效选择！");
            }
        }
    }

    //模块4：销售统计

    private static void menuStatistics() {
        boolean back = false;
        while (!back) {
            System.out.println("\n=============================================");
            System.out.println("  销售统计 (排序算法)");
            System.out.println("---------------------------------------------");
            System.out.println("  1. 查看营业概览 (总营业额/平均客单价)");
            System.out.println("  2. 查看各订单金额");
            System.out.println("  3. 日销量 Top 10 (归并排序)");
            System.out.println("  4. 客单价区间分布 (桶排序)");
            System.out.println("  5. 生成完整统计报告");
            System.out.println("  0. 返回主菜单");
            System.out.println("=============================================");

            switch (readLine("请选择: ").trim()) {
                case "1":
                    System.out.println(statisticsManager.displayTotalRevenue());
                    break;
                case "2":
                    System.out.println(statisticsManager.displayOrderAmounts());
                    break;
                case "3":
                    System.out.println(statisticsManager.displayTop10());
                    break;
                case "4":
                    System.out.println(statisticsManager.displaySpendingDistribution());
                    break;
                case "5":
                    System.out.println(statisticsManager.fullReport());
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    System.out.println("无效选择！");
            }
        }
    }

    //模块5：文件管理

    private static void menuFileOperations() {
        boolean back = false;
        while (!back) {
            System.out.println("\n=============================================");
            System.out.println("  文件管理 (File IO 加分项)");
            System.out.println("---------------------------------------------");
            System.out.println("  1. 保存当前数据到文件");
            System.out.println("  2. 查看历史订单文件列表");
            System.out.println("  3. 按日期读取并分析历史订单");
            System.out.println("  0. 返回主菜单");
            System.out.println("=============================================");

            switch (readLine("请选择: ").trim()) {
                case "1":
                    saveAllData();
                    break;
                case "2":
                    System.out.println(FileManager.listOrderFiles());
                    break;
                case "3":
                    String dateStr = readLine("请输入日期 (如 2026-06-18): ");
                    System.out.println(FileManager.analyzeOrdersByDate(dateStr));
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    System.out.println("无效选择！");
            }
        }
    }

    //辅助方法

    /*
      保存所有数据到文件
     */
    private static void saveAllData() {
        System.out.println("\n正在保存数据...");
        FileManager.saveDishesToFile("dishes.csv", dishManager.getAllDishes());
        FileManager.saveOrdersToFile(orderManager);
        System.out.println("数据保存完成。");
    }

    /*
      读取一行用户输入
     */
    private static String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }
}
