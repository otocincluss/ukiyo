package ua.ukiyo;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class OrderRepository {

    private final JdbcTemplate jdbc;

    public OrderRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public int insertCustomer(
            String firstName,
            String lastName,
            String phone,
            String email
    ) {
        return insertAndGetId("""
                INSERT INTO customers
                (first_name, last_name, phone, email)
                VALUES (?, ?, ?, ?)
                """,
                firstName, lastName, phone, email
        );
    }

    public int insertOrder(
            int customerId,
            String city,
            String postOffice,
            String paymentMethod,
            long totalAmount
    ) {
        return insertAndGetId("""
                INSERT INTO orders
                (customer_id, city, post_office,
                 payment_method, total_amount)
                VALUES (?, ?, ?, ?, ?)
                """,
                customerId, city, postOffice,
                paymentMethod, totalAmount
        );
    }

    // Ціна існує лише для сумісної пари типу й дизайну.
    // Додатково перевіряємо наявність обраних кольорів і палітри.
    public Integer findCustomPrice(CustomItem item) {
        List<BigDecimal> prices = jdbc.queryForList("""
                SELECT p.price
                FROM custom_prices p
                JOIN jewelry_types t ON t.id = p.type_id
                JOIN designs d ON d.id = p.design_id AND d.group_id = t.group_id
                JOIN base_colors b ON b.id = ?
                JOIN palettes a ON a.id = ?
                LEFT JOIN cord_colors c ON c.id = ?
                WHERE p.type_id = ? AND p.design_id = ?
                  AND ((t.has_cord = 1 AND c.id IS NOT NULL)
                    OR (t.has_cord = 0 AND ? IS NULL))
                """,
                BigDecimal.class,
                item.baseColorId(), item.paletteId(), item.cordColorId(),
                item.typeId(), item.designId(), item.cordColorId()
        );

        if (prices.isEmpty()) {
            return null;
        }

        try {
            return prices.getFirst().intValueExact();
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("Invalid custom jewelry price");
        }
    }

    public int insertCustomItem(CustomItem item) {
        return insertAndGetId("""
                INSERT INTO custom_items
                (type_id, design_id, base_color_id, palette_id, cord_color_id)
                VALUES (?, ?, ?, ?, ?)
                """,
                item.typeId(), item.designId(), item.baseColorId(),
                item.paletteId(), item.cordColorId()
        );
    }

    public void insertOrderItem(
            int orderId,
            Integer productId,
            Integer customItemId,
            int quantity,
            int unitPrice
    ) {
        jdbc.update("""
                INSERT INTO order_items
                (order_id, product_id, custom_item_id, quantity, unit_price)
                VALUES (?, ?, ?, ?, ?)
                """,
                orderId, productId, customItemId, quantity, unitPrice
        );
    }

    private int insertAndGetId(
            String sql,
            Object... values
    ) {
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbc.update(connection -> {
            PreparedStatement statement =
                    connection.prepareStatement(
                            sql,
                            Statement.RETURN_GENERATED_KEYS
                    );

            for (int i = 0; i < values.length; i++) {
                statement.setObject(i + 1, values[i]);
            }

            return statement;
        }, keyHolder);

        Number key = keyHolder.getKey();

        if (key == null) {
            throw new IllegalStateException(
                    "Could not obtain generated ID"
            );
        }

        return key.intValue();
    }
}
