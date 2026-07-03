package restaurant.model;

/**
 * 菜品实体类
 * 以菜品编号(id)为关键字建立二叉排序树
 */

public class Dish {
    private int id;              // 菜品编号（BST 关键字）
    private String name;         // 菜品名称
    private double price;        // 菜品价格
    private String category;     // 菜品类别（如：热菜、凉菜、汤品、主食、饮品）
    private int stock;           // 库存数量
    private int salesCount;      // 累计销量（统计用）

    public Dish() {}

    public Dish(int id, String name, double price, String category, int stock) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.category = category;
        this.stock = stock;
        this.salesCount = 0;
    }

    // ==================== Getters & Setters ====================

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public int getSalesCount() {
        return salesCount;
    }

    public void setSalesCount(int salesCount) {
        this.salesCount = salesCount;
    }

    /*
      销量 +1（每售出一份调用）
     */
    public void incrementSales() {
        this.salesCount++;
    }

    /*
      库存扣减
      @param count 扣减数量
      @return 是否扣减成功
     */
    public boolean reduceStock(int count) {
        if (this.stock >= count) {
            this.stock -= count;
            return true;
        }
        return false;
    }

    /*
      库存增加（退单时回补）
     */
    public void addStock(int count) {
        this.stock += count;
    }

    @Override
    public String toString() {
        return String.format(
            "【%d】%-10s | 价格: ¥%-6.2f | 类别: %-6s | 库存: %-4d | 销量: %d",
            id, name, price, category, stock, salesCount
        );
    }
}
