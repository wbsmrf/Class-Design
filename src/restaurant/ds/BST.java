package restaurant.ds;

import restaurant.model.Dish;

/*
  二叉排序树（BST）—— 以菜品编号为关键字
  支持插入、删除、查找、修改和中序遍历（按编号升序输出）

  删除操作处理三种情况：
    1. 叶子节点：直接删除
    2. 单子节点：用子节点替代
    3. 双子节点：用中序后继（右子树最小节点）替代
 */

public class BST {

    /* BST 节点内部类 */
    private class Node {
        Dish dish;
        Node left;
        Node right;

        Node(Dish dish) {
            this.dish = dish;
            this.left = null;
            this.right = null;
        }
    }

    private Node root;

    public BST() {
        this.root = null;
    }

    //插入

    /*
      向 BST 中插入新菜品
      @param dish 菜品对象
      @return true=插入成功, false=编号已存在
     */
    public boolean insert(Dish dish) {
        if (search(dish.getId()) != null) {
            return false; // 编号已存在，不允许重复
        }
        root = insertRec(root, dish);
        return true;
    }

    private Node insertRec(Node node, Dish dish) {
        if (node == null) {
            return new Node(dish);
        }
        if (dish.getId() < node.dish.getId()) {
            node.left = insertRec(node.left, dish);
        } else {
            node.right = insertRec(node.right, dish);
        }
        return node;
    }

    //查找

    /*
      按菜品编号查找
      @param id 菜品编号
      @return 找到的 Dish 对象，未找到返回 null
     */
    public Dish search(int id) {
        Node result = searchRec(root, id);
        return result != null ? result.dish : null;
    }

    private Node searchRec(Node node, int id) {
        if (node == null || node.dish.getId() == id) {
            return node;
        }
        if (id < node.dish.getId()) {
            return searchRec(node.left, id);
        }
        return searchRec(node.right, id);
    }

    /*
      按菜品名称模糊查找（中序遍历匹配）
      @param keyword 名称关键字
      @return 匹配的菜品列表（简单起见返回 StringBuilder 拼接）
     */
    public String searchByName(String keyword) {
        StringBuilder sb = new StringBuilder();
        searchByNameRec(root, keyword.toLowerCase(), sb);
        return sb.length() > 0 ? sb.toString() : null;
    }

    private void searchByNameRec(Node node, String keyword, StringBuilder sb) {
        if (node == null) return;
        searchByNameRec(node.left, keyword, sb);
        if (node.dish.getName().toLowerCase().contains(keyword)) {
            sb.append(node.dish.toString()).append("\n");
        }
        searchByNameRec(node.right, keyword, sb);
    }

    /**
     * 按类别筛选菜品
     * @param category 类别名
     * @return 该类别的菜品列表
     */
    public String searchByCategory(String category) {
        StringBuilder sb = new StringBuilder();
        searchByCategoryRec(root, category, sb);
        return sb.length() > 0 ? sb.toString() : null;
    }

    private void searchByCategoryRec(Node node, String category, StringBuilder sb) {
        if (node == null) return;
        searchByCategoryRec(node.left, category, sb);
        if (node.dish.getCategory().equals(category)) {
            sb.append(node.dish.toString()).append("\n");
        }
        searchByCategoryRec(node.right, category, sb);
    }

    //修改

    /**
     * 修改菜品信息（名称、价格、类别、库存）
     * @param id   菜品编号
     * @param name 新名称（null 表示不修改）
     * @param price 新价格（<0 表示不修改）
     * @param category 新类别（null 表示不修改）
     * @param stock 新库存（<0 表示不修改）
     * @return 是否修改成功
     */

    public boolean update(int id, String name, double price, String category, int stock) {
        Dish dish = search(id);
        if (dish == null) return false;

        if (name != null && !name.isEmpty()) dish.setName(name);
        if (price >= 0) dish.setPrice(price);
        if (category != null && !category.isEmpty()) dish.setCategory(category);
        if (stock >= 0) dish.setStock(stock);

        return true;
    }

    //删除

    /**
     * 从 BST 中删除指定编号的菜品
     * @param id 菜品编号
     * @return 是否删除成功
     */
    public boolean delete(int id) {
        if (search(id) == null) return false;
        root = deleteRec(root, id);
        return true;
    }

    private Node deleteRec(Node node, int id) {
        if (node == null) return null;

        if (id < node.dish.getId()) {
            node.left = deleteRec(node.left, id);
        } else if (id > node.dish.getId()) {
            node.right = deleteRec(node.right, id);
        } else {
            // 找到了要删除的节点

            // 情况1: 叶子节点
            if (node.left == null && node.right == null) {
                return null;
            }
            // 情况2: 只有右子节点
            if (node.left == null) {
                return node.right;
            }
            // 情况2: 只有左子节点
            if (node.right == null) {
                return node.left;
            }
            // 情况3: 有两个子节点 —— 找中序后继（右子树最小节点）
            Node successor = findMin(node.right);
            node.dish = successor.dish;          // 用后继节点的数据替换
            node.right = deleteRec(node.right, successor.dish.getId()); // 删除后继节点
        }
        return node;
    }

    /* 查找子树中的最小节点 */
    private Node findMin(Node node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    //遍历

    /**
     * 中序遍历 —— 按菜品编号升序输出所有菜品
     * @return 遍历结果的字符串
     */
    public String inorder() {
        StringBuilder sb = new StringBuilder();
        sb.append("========== 菜品列表（按编号升序）==========\n");
        sb.append(String.format("%-6s %-12s %-8s %-8s %-6s %s\n",
            "编号", "名称", "价格", "类别", "库存", "销量"));
        sb.append("--------------------------------------------------------------\n");
        if (root == null) {
            sb.append("（暂无菜品）\n");
        } else {
            inorderRec(root, sb);
        }
        return sb.toString();
    }

    private void inorderRec(Node node, StringBuilder sb) {
        if (node == null) return;
        inorderRec(node.left, sb);
        sb.append(String.format("%-6d %-12s ¥%-7.2f %-8s %-6d %d\n",
            node.dish.getId(),
            node.dish.getName(),
            node.dish.getPrice(),
            node.dish.getCategory(),
            node.dish.getStock(),
            node.dish.getSalesCount()));
        inorderRec(node.right, sb);
    }

    /**
     * 获取 BST 中菜品总数
     */
    public int size() {
        return sizeRec(root);
    }

    private int sizeRec(Node node) {
        if (node == null) return 0;
        return 1 + sizeRec(node.left) + sizeRec(node.right);
    }

    /**
     * 获取所有菜品（中序遍历收集到数组）
     */
    public Dish[] getAllDishes() {
        Dish[] dishes = new Dish[size()];
        int[] index = {0};
        collectRec(root, dishes, index);
        return dishes;
    }

    private void collectRec(Node node, Dish[] dishes, int[] index) {
        if (node == null) return;
        collectRec(node.left, dishes, index);
        dishes[index[0]++] = node.dish;
        collectRec(node.right, dishes, index);
    }

    /**
     * 判断 BST 是否为空
     */
    public boolean isEmpty() {
        return root == null;
    }
}
