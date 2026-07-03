package restaurant.service;

import restaurant.ds.BST;
import restaurant.model.Dish;

/**
 * 菜品管理服务 —— 封装 BST 操作，提供菜品 CRUD 功能
 */
public class DishManager {

    private BST dishTree;

    public DishManager() {
        this.dishTree = new BST();
    }

    // 菜品操作

    /**
     * 添加菜品
     */
    public boolean addDish(Dish dish) {
        return dishTree.insert(dish);
    }

    /**
     * 添加菜品（参数形式）
     */
    public boolean addDish(int id, String name, double price, String category, int stock) {
        return dishTree.insert(new Dish(id, name, price, category, stock));
    }

    /**
     * 删除菜品
     */
    public boolean removeDish(int id) {
        return dishTree.delete(id);
    }

    /**
     * 修改菜品
     */
    public boolean updateDish(int id, String name, double price, String category, int stock) {
        return dishTree.update(id, name, price, category, stock);
    }

    /**
     * 按编号查询菜品
     */
    public Dish searchById(int id) {
        return dishTree.search(id);
    }

    /**
     * 按名称模糊查询
     */
    public String searchByName(String keyword) {
        return dishTree.searchByName(keyword);
    }

    /**
     * 按类别查询
     */
    public String searchByCategory(String category) {
        return dishTree.searchByCategory(category);
    }

    /**
     * 中序遍历输出所有菜品（按编号升序）
     */
    public String listAllDishes() {
        return dishTree.inorder();
    }

    /**
     * 获取所有菜品数组
     */
    public Dish[] getAllDishes() {
        return dishTree.getAllDishes();
    }

    /**
     * 菜品数量
     */
    public int getDishCount() {
        return dishTree.size();
    }

    /**
     * 判断是否为空
     */
    public boolean isEmpty() {
        return dishTree.isEmpty();
    }

    /**
     * 扣减菜品库存
     */
    public boolean reduceStock(int dishId, int count) {
        Dish dish = dishTree.search(dishId);
        if (dish != null) {
            return dish.reduceStock(count);
        }
        return false;
    }

    /**
     * 回补菜品库存（退单用）
     */
    public void addStock(int dishId, int count) {
        Dish dish = dishTree.search(dishId);
        if (dish != null) {
            dish.addStock(count);
        }
    }

    /**
     * 增加菜品销量
     */
    public void incrementSales(int dishId) {
        Dish dish = dishTree.search(dishId);
        if (dish != null) {
            dish.incrementSales();
        }
    }

    /**
     * 获取 BST 实例（供统计模块使用）
     */
    public BST getDishTree() {
        return dishTree;
    }
}
