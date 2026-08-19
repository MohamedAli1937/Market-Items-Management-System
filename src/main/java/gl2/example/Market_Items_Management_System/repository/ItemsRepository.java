package gl2.example.Market_Items_Management_System.repository;
 
import gl2.example.Market_Items_Management_System.model.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ItemsRepository extends JpaRepository<Item, Long> {

    // Multi-criteria search with all attributes supported
    @Query("SELECT i FROM Item i WHERE " +
           "(:id IS NULL OR i.id = :id) AND " +
           "(:name IS NULL OR LOWER(i.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:type IS NULL OR LOWER(i.type) LIKE LOWER(CONCAT('%', :type, '%'))) AND " +
           "(:category IS NULL OR LOWER(i.category) LIKE LOWER(CONCAT('%', :category, '%'))) AND " +
           "(:supplier IS NULL OR LOWER(i.supplier) LIKE LOWER(CONCAT('%', :supplier, '%'))) AND " +
           "(:barcode IS NULL OR i.barcode = :barcode) AND " +
           "(:minPrice IS NULL OR i.price >= :minPrice) AND " +
           "(:maxPrice IS NULL OR i.price <= :maxPrice) AND " +
           "(:minQuantity IS NULL OR i.quantity >= :minQuantity) AND " +
           "(:maxQuantity IS NULL OR i.quantity <= :maxQuantity) AND " +
           "(:minStock IS NULL OR i.minStock = :minStock) AND " +
           "(:manDateStart IS NULL OR i.manufactureDate >= :manDateStart) AND " +
           "(:manDateEnd IS NULL OR i.manufactureDate <= :manDateEnd) AND " +
           "(:expDateStart IS NULL OR i.expiryDate >= :expDateStart) AND " +
           "(:expDateEnd IS NULL OR i.expiryDate <= :expDateEnd) AND " +
           "(:status IS NULL OR (" +
           "(:status = 'EXPIRED' AND i.expiryDate < :today) OR " +
           "(:status = 'EXPIRING_SOON' AND i.expiryDate >= :today AND i.expiryDate <= :soonLimit) OR " +
           "(:status = 'VALID' AND i.expiryDate > :soonLimit)" +
           "))")
    List<Item> searchItems(
            @Param("id") Long id,
            @Param("name") String name,
            @Param("type") String type,
            @Param("category") String category,
            @Param("supplier") String supplier,
            @Param("barcode") String barcode,
            @Param("minPrice") Double minPrice,
            @Param("maxPrice") Double maxPrice,
            @Param("minQuantity") Integer minQuantity,
            @Param("maxQuantity") Integer maxQuantity,
            @Param("minStock") Integer minStock,
            @Param("manDateStart") LocalDate manDateStart,
            @Param("manDateEnd") LocalDate manDateEnd,
            @Param("expDateStart") LocalDate expDateStart,
            @Param("expDateEnd") LocalDate expDateEnd,
            @Param("status") String status,
            @Param("today") LocalDate today,
            @Param("soonLimit") LocalDate soonLimit);

    // Dashboard statistics queries
    long countByExpiryDateBefore(LocalDate date);

    long countByExpiryDateBetween(LocalDate startDate, LocalDate endDate);

    @Query("SELECT COUNT(i) FROM Item i WHERE i.quantity < i.minStock")
    long countLowStock();

    @Query("SELECT i FROM Item i WHERE i.quantity < i.minStock")
    List<Item> findLowStock();

    @org.springframework.transaction.annotation.Transactional
    @org.springframework.data.jpa.repository.Modifying
    void deleteByExpiryDateBefore(LocalDate date);

    @Query("SELECT SUM(i.price * i.quantity) FROM Item i WHERE i.expiryDate < :date")
    Double calculateTotalValueExpired(@Param("date") LocalDate date);

    @Query("SELECT SUM(i.price * i.quantity) FROM Item i WHERE i.expiryDate >= :today AND i.expiryDate <= :limit")
    Double calculateTotalValueAtRisk(@Param("today") LocalDate today, @Param("limit") LocalDate limit);

    @Query("SELECT i.category, SUM(i.price * i.quantity) FROM Item i GROUP BY i.category")
    List<Object[]> getCategoryValueDistribution();
}
