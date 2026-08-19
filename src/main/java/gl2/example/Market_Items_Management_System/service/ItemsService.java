package gl2.example.Market_Items_Management_System.service;
 
import gl2.example.Market_Items_Management_System.model.Item;
import gl2.example.Market_Items_Management_System.repository.ItemsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ItemsService {

    @Autowired
    private ItemsRepository itemsRepository;

    // ---- Dynamic field computation ----

    private void calculateDynamicFields(Item item, int expiringDays) {
        if (item.getExpiryDate() != null) {
            long days = ChronoUnit.DAYS.between(LocalDate.now(), item.getExpiryDate());
            item.setDaysUntilExpiry(days);

            if (days < 0) {
                item.setStatus("EXPIRED");
            } else if (days <= expiringDays) {
                item.setStatus("EXPIRING_SOON");
            } else {
                item.setStatus("VALID");
            }
        }
    }

    private List<Item> enrichAll(List<Item> items, int expiringDays) {
        items.forEach(item -> calculateDynamicFields(item, expiringDays));
        return items;
    }

    // ---- CRUD operations ----

    public List<Item> getAllItems(int expiringDays) {
        return enrichAll(itemsRepository.findAll(), expiringDays);
    }

    public Optional<Item> getItemById(Long id, int expiringDays) {
        Optional<Item> item = itemsRepository.findById(id);
        item.ifPresent(i -> calculateDynamicFields(i, expiringDays));
        return item;
    }

    public Item addItem(Item item, int expiringDays) {
        Item saved = itemsRepository.save(item);
        calculateDynamicFields(saved, expiringDays);
        return saved;
    }

    public void deleteItem(Long id) {
        itemsRepository.deleteById(id);
    }

    // ---- Search ----

    public List<Item> searchItems(Long id, String name, String type, String category, String supplier,
                                  String barcode, Double minPrice, Double maxPrice,
                                  Integer minQuantity, Integer maxQuantity, Integer minStock,
                                  LocalDate manDateStart, LocalDate manDateEnd,
                                  LocalDate expDateStart, LocalDate expDateEnd,
                                  String status, int expiringDays) {
        LocalDate today = LocalDate.now();
        LocalDate soonLimit = today.plusDays(expiringDays);
        
        return enrichAll(itemsRepository.searchItems(id, name, type, category, supplier,
                barcode, minPrice, maxPrice, minQuantity, maxQuantity, minStock,
                manDateStart, manDateEnd, expDateStart, expDateEnd, status, today, soonLimit), expiringDays);
    }

    // ---- Dashboard Statistics ----

    public Map<String, Object> getDashboardStats(int expiringDays) {
        LocalDate today = LocalDate.now();
        LocalDate soonLimit = today.plusDays(expiringDays);

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalProducts", itemsRepository.count());
        stats.put("expiredProducts", itemsRepository.countByExpiryDateBefore(today));
        stats.put("expiringSoonProducts", itemsRepository.countByExpiryDateBetween(today, soonLimit));
        stats.put("lowStockProducts", itemsRepository.countLowStock());
        stats.put("thresholdDaysUsed", expiringDays);

        return stats;
    }

    public List<Item> getLowStockItems(int expiringDays) {
        return enrichAll(itemsRepository.findLowStock(), expiringDays);
    }

    // ---- Advanced Intelligence & Bulk Operations ----

    public List<Map<String, Object>> getRestockSuggestions(int expiringDays) {
        List<Item> lowStockItems = itemsRepository.findLowStock();
        List<Map<String, Object>> suggestions = new ArrayList<>();

        for (Item item : lowStockItems) {
            Map<String, Object> suggestion = new HashMap<>();
            suggestion.put("itemName", item.getName());
            suggestion.put("barcode", item.getBarcode());
            suggestion.put("currentQuantity", item.getQuantity());
            suggestion.put("minStock", item.getMinStock());
            
            // Suggest buying enough to reach 2x minStock
            int recommendedPurchase = (item.getMinStock() * 2) - item.getQuantity();
            suggestion.put("recommendedPurchase", Math.max(0, recommendedPurchase));
            suggestion.put("supplier", item.getSupplier());
            
            suggestions.add(suggestion);
        }
        return suggestions;
    }

    public Map<String, Object> getFinancialRiskAnalysis(int expiringDays) {
        LocalDate today = LocalDate.now();
        LocalDate soonLimit = today.plusDays(expiringDays);

        Double expiredValue = itemsRepository.calculateTotalValueExpired(today);
        Double atRiskValue = itemsRepository.calculateTotalValueAtRisk(today, soonLimit);

        Map<String, Object> risk = new HashMap<>();
        risk.put("currency", "USD");
        risk.put("valueExpired", expiredValue != null ? expiredValue : 0.0);
        risk.put("valueAtRisk", atRiskValue != null ? atRiskValue : 0.0);
        risk.put("totalRiskValue", (expiredValue != null ? expiredValue : 0.0) + (atRiskValue != null ? atRiskValue : 0.0));
        risk.put("thresholdDaysUsed", expiringDays);

        return risk;
    }

    public void clearAllExpiredItems() {
        itemsRepository.deleteByExpiryDateBefore(LocalDate.now());
    }

    public List<Item> addBulkItems(List<Item> items, int expiringDays) {
        List<Item> savedItems = itemsRepository.saveAll(items);
        return enrichAll(savedItems, expiringDays);
    }

    public List<Map<String, Object>> getCategoryValueDistribution() {
        List<Object[]> results = itemsRepository.getCategoryValueDistribution();
        List<Map<String, Object>> distribution = new ArrayList<>();

        double totalInventoryValue = 0;
        for (Object[] row : results) {
            totalInventoryValue += (Double) row[1];
        }

        for (Object[] row : results) {
            Map<String, Object> entry = new HashMap<>();
            String category = (String) row[0];
            double value = (Double) row[1];
            double percentage = (totalInventoryValue > 0) ? (value / totalInventoryValue) * 100 : 0;

            entry.put("category", category);
            entry.put("totalValue", value);
            entry.put("percentage", Math.round(percentage * 100.0) / 100.0); // round to 2 decimals
            distribution.add(entry);
        }
        return distribution;
    }

    public void resetData() {
        itemsRepository.deleteAll();
        seedData();
    }

    private void seedData() {
        // VALID items
        itemsRepository.save(new Item(null, "Milk", "Dairy", "Food", 2.5, 100, 20, "DairyFarm", "123456789", LocalDate.now().minusDays(2), LocalDate.now().plusDays(10)));
        itemsRepository.save(new Item(null, "Eggs", "Dairy", "Food", 3.0, 200, 50, "ChickenCoop", "112233445", LocalDate.now().minusDays(5), LocalDate.now().plusDays(20)));
        itemsRepository.save(new Item(null, "Orange Juice", "Beverage", "Drink", 4.0, 80, 15, "CitrusCo", "556677889", LocalDate.now().minusDays(10), LocalDate.now().plusDays(60)));
        itemsRepository.save(new Item(null, "Yogurt", "Dairy", "Food", 1.2, 120, 30, "DairyFarm", "445566778", LocalDate.now().minusDays(3), LocalDate.now().plusDays(15)));
        itemsRepository.save(new Item(null, "Apples", "Produce", "Food", 0.5, 300, 50, "OrchardInc", "223344556", LocalDate.now().minusDays(4), LocalDate.now().plusDays(14)));
        itemsRepository.save(new Item(null, "Pasta", "Pantry", "Food", 1.8, 150, 40, "CarbLover", "334455667", LocalDate.now().minusDays(30), LocalDate.now().plusMonths(6)));
        itemsRepository.save(new Item(null, "Tomato Sauce", "Pantry", "Food", 2.2, 90, 20, "SauceBoss", "778899001", LocalDate.now().minusDays(40), LocalDate.now().plusMonths(12)));
        itemsRepository.save(new Item(null, "Cereal", "Pantry", "Food", 3.5, 60, 15, "GrainCorp", "667788990", LocalDate.now().minusDays(20), LocalDate.now().plusMonths(8)));
        itemsRepository.save(new Item(null, "Cheese", "Dairy", "Food", 4.5, 75, 10, "CheeseMakers", "554433221", LocalDate.now().minusDays(15), LocalDate.now().plusMonths(2)));
        itemsRepository.save(new Item(null, "Shampoo", "Personal Care", "Non-Food", 6.0, 50, 15, "CleanCo", "112211221", LocalDate.now().minusDays(100), LocalDate.now().plusYears(2)));
        itemsRepository.save(new Item(null, "Bottled Water", "Beverage", "Drink", 0.8, 500, 100, "AquaPure", "778877887", LocalDate.now().minusDays(5), LocalDate.now().plusMonths(6)));

        // EXPIRING_SOON items
        itemsRepository.save(new Item(null, "Bread", "Bakery", "Food", 1.5, 50, 10, "LocalBakery", "987654321", LocalDate.now().minusDays(3), LocalDate.now().plusDays(3)));
        itemsRepository.save(new Item(null, "Chicken Breast", "Meat", "Food", 7.5, 40, 10, "MeatPackers", "998877665", LocalDate.now().minusDays(1), LocalDate.now().plusDays(2)));
        itemsRepository.save(new Item(null, "Fresh Salmon", "Seafood", "Food", 12.0, 15, 5, "OceanCatch", "887766554", LocalDate.now().minusDays(2), LocalDate.now().plusDays(1)));

        // EXPIRED items
        itemsRepository.save(new Item(null, "Old Yogurt", "Dairy", "Food", 1.0, 30, 10, "DairyFarm", "111222333", LocalDate.now().minusDays(30), LocalDate.now().minusDays(5)));
        itemsRepository.save(new Item(null, "Expired Juice", "Beverage", "Drink", 2.0, 10, 5, "CitrusCo", "444555666", LocalDate.now().minusDays(60), LocalDate.now().minusDays(10)));

        // LOW STOCK items
        itemsRepository.save(new Item(null, "Soap", "Personal Care", "Non-Food", 1.0, 3, 50, "CleanCo", "334433443", LocalDate.now().minusDays(120), LocalDate.now().plusYears(3)));
        itemsRepository.save(new Item(null, "Frozen Pizza", "Frozen", "Food", 5.5, 2, 10, "IceMeals", "990011223", LocalDate.now().minusDays(60), LocalDate.now().plusMonths(4)));
    }
}
