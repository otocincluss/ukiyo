package ua.ukiyo;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class ProductRepository {

    private final JdbcTemplate jdbc;

    public ProductRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final String SELECT_PRODUCTS = """
            SELECT p.id,
                   p.type_id,
                   t.name AS type_name,
                   p.name,
                   p.description,
                   p.price,
                   p.image_path
            FROM products p
            JOIN jewelry_types t ON p.type_id = t.id
            """;

    private final RowMapper<Product> productMapper =
            (rs, rowNum) -> new Product(
                    rs.getInt("id"),
                    rs.getInt("type_id"),
                    rs.getString("type_name"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getInt("price"),
                    rs.getString("image_path")
            );

    public List<Product> findAll() {
        return jdbc.query(
                SELECT_PRODUCTS + " ORDER BY p.id",
                productMapper
        );
    }

    public List<Product> findByTypeId(int typeId) {
        return jdbc.query(
                SELECT_PRODUCTS + " WHERE p.type_id = ? ORDER BY p.id",
                productMapper,
                typeId
        );
    }
    public Integer findPriceById(int productId) {
        List<Integer> prices = jdbc.query(
                "SELECT price FROM products WHERE id = ?",
                (rs, rowNum) -> rs.getInt("price"),
                productId
        );

        return prices.isEmpty() ? null : prices.get(0);
    }
}