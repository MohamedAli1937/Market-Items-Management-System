package gl2.example.Market_Items_Management_System.controller;
 
import gl2.example.Market_Items_Management_System.model.Item;
import gl2.example.Market_Items_Management_System.service.ItemsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/items")
@CrossOrigin(origins = {"http://localhost:8080", "https://mohamedali1937.github.io"})
public class ItemsController {

    @Autowired
    private ItemsService itemsService;

    @GetMapping
    public List<Item> getAllItems(
            @RequestParam(required = false) Long id,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String supplier,
            @RequestParam(required = false) String barcode,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) Integer minQuantity,
            @RequestParam(required = false) Integer maxQuantity,
            @RequestParam(required = false) Integer minStock,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate manDateStart,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate manDateEnd,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expDateStart,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expDateEnd,
            @RequestParam(required = false) String status,
            @RequestParam(required = false, defaultValue = "7") Integer days) {

        if (id != null || name != null || type != null || category != null || supplier != null ||
            barcode != null || minPrice != null || maxPrice != null ||
            minQuantity != null || maxQuantity != null || minStock != null ||
            manDateStart != null || manDateEnd != null ||
            expDateStart != null || expDateEnd != null || status != null) {
            
            return itemsService.searchItems(id, name, type, category, supplier, barcode, 
                    minPrice, maxPrice, minQuantity, maxQuantity, minStock, 
                    manDateStart, manDateEnd, expDateStart, expDateEnd, status, days);
        }

        return itemsService.getAllItems(days);
    }

    @GetMapping("/analytics")
    public Map<String, Object> getDashboardStats(@RequestParam(required = false, defaultValue = "7") Integer days) {
        return itemsService.getDashboardStats(days);
    }

    @GetMapping("/low-stock")
    public List<Item> getLowStockItems(@RequestParam(required = false, defaultValue = "7") Integer days) {
        return itemsService.getLowStockItems(days);
    }

    @GetMapping("/restock-suggestions")
    public List<Map<String, Object>> getRestockSuggestions(@RequestParam(required = false, defaultValue = "7") Integer days) {
        return itemsService.getRestockSuggestions(days);
    }

    @GetMapping("/analytics/risk")
    public Map<String, Object> getFinancialRisk(@RequestParam(required = false, defaultValue = "7") Integer days) {
        return itemsService.getFinancialRiskAnalysis(days);
    }

    @GetMapping("/analytics/distribution")
    public List<Map<String, Object>> getCategoryValueDistribution() {
        return itemsService.getCategoryValueDistribution();
    }

    @DeleteMapping("/expired")
    public ResponseEntity<Void> clearExpiredItems() {
        itemsService.clearAllExpiredItems();
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/bulk")
    public List<Item> addBulkItems(
            @RequestBody List<Item> items,
            @RequestParam(required = false, defaultValue = "7") Integer days) {
        return itemsService.addBulkItems(items, days);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Item> getItemById(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "7") Integer days) {
        Optional<Item> item = itemsService.getItemById(id, days);
        if (item.isPresent()) {
            return ResponseEntity.ok(item.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public Item addItem(
            @RequestBody Item item,
            @RequestParam(required = false, defaultValue = "7") Integer days) {
        return itemsService.addItem(item, days);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long id) {
        itemsService.deleteItem(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Item> updateItem(
            @PathVariable Long id,
            @RequestBody Item item,
            @RequestParam(required = false, defaultValue = "7") Integer days) {

        Optional<Item> existingItem = itemsService.getItemById(id, days);
        if (existingItem.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        item.setId(id);
        Item updatedItem = itemsService.addItem(item, days);

        return ResponseEntity.ok(updatedItem);
    }

    @PostMapping("/reset")
    public ResponseEntity<Void> resetData() {
        itemsService.resetData();
        return ResponseEntity.ok().build();
    }
}
