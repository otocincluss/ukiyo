package ua.ukiyo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderService(
            OrderRepository orderRepository,
            ProductRepository productRepository
    ) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public OrderResult createOrder(OrderRequest request) {

        if (request == null) {
            throw new IllegalArgumentException("Invalid order");
        }

        String firstName = requiredText(
                request.firstName(), 50, "First name"
        );

        String lastName = requiredText(
                request.lastName(), 50, "Last name"
        );

        String phone = requiredText(
                request.phone(), 25, "Phone"
        ).replaceAll("[\\s()-]", "");

        if (phone.matches("0\\d{9}")) {
            phone = "+38" + phone;
        }

        if (!phone.matches("\\+380\\d{9}")) {
            throw new IllegalArgumentException(
                    "Invalid phone number"
            );
        }

        String email = requiredText(
                request.email(), 254, "Email"
        );

        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException(
                    "Invalid email address"
            );
        }

        String city = requiredText(
                request.city(), 100, "City"
        );

        String postOffice = requiredText(
                request.postOffice(), 150, "Post office"
        );

        String paymentMethod = request.paymentMethod();

        if (!"PREPAYMENT".equals(paymentMethod)
                && !"COD".equals(paymentMethod)) {
            throw new IllegalArgumentException(
                    "Invalid payment method"
            );
        }

        if (request.items() == null || request.items().isEmpty()) {
            throw new IllegalArgumentException("Cart is empty");
        }

        List<CheckedItem> checkedItems = new ArrayList<>();
        Set<Integer> productIds = new HashSet<>();
        Set<CustomItem> customItems = new HashSet<>();

        long total = 0;

        for (OrderRequest.Item item : request.items()) {

            if (item == null) {
                throw new IllegalArgumentException(
                        "Invalid order item"
                );
            }

            // ID індивідуального виробу створює база даних під час замовлення.
            boolean hasProduct = item.productId() != null;
            boolean hasCustom = item.custom() != null;
            if (item.customItemId() != null || hasProduct == hasCustom) {
                throw new IllegalArgumentException("Invalid order item type");
            }

            int quantity = positiveInteger(item.quantity(), "Quantity");
            Integer productId = null;
            CustomItem custom = null;
            Integer price;

            if (hasProduct) {
                productId = positiveInteger(item.productId(), "Product ID");
                if (!productIds.add(productId)) {
                    throw new IllegalArgumentException("Duplicate product in order");
                }
                price = productRepository.findPriceById(productId);
            } else {
                custom = readCustomItem(item.custom());
                if (!customItems.add(custom)) {
                    throw new IllegalArgumentException("Duplicate custom item in order");
                }
                price = orderRepository.findCustomPrice(custom);
            }

            if (price == null || price <= 0) {
                throw new IllegalArgumentException(hasProduct
                        ? "Product is unavailable"
                        : "This jewelry combination is unavailable");
            }

            long lineTotal = (long) price * quantity;

            try {
                total = Math.addExact(total, lineTotal);
            } catch (ArithmeticException exception) {
                throw new IllegalArgumentException(
                        "Order amount is too large"
                );
            }

            // Обмеження для точного представлення суми в JavaScript.
            if (total > 9_007_199_254_740_991L) {
                throw new IllegalArgumentException(
                        "Order amount is too large"
                );
            }

            checkedItems.add(
                    new CheckedItem(productId, custom, quantity, price)
            );
        }

        int customerId = orderRepository.insertCustomer(
                firstName, lastName, phone, email
        );

        int orderId = orderRepository.insertOrder(
                customerId,
                city,
                postOffice,
                paymentMethod,
                total
        );

        for (CheckedItem item : checkedItems) {
            Integer customItemId = null;
            if (item.custom() != null) {
                customItemId = orderRepository.insertCustomItem(item.custom());
            }

            orderRepository.insertOrderItem(
                    orderId,
                    item.productId(),
                    customItemId,
                    item.quantity(),
                    item.unitPrice()
            );
        }

        return new OrderResult(orderId, total);
    }

    private CustomItem readCustomItem(OrderRequest.CustomOptions options) {
        Integer cordColorId = null;
        if (options.cordColorId() != null) {
            cordColorId = positiveInteger(options.cordColorId(), "Cord color ID");
        }

        return new CustomItem(
                positiveInteger(options.typeId(), "Jewelry type ID"),
                positiveInteger(options.designId(), "Design ID"),
                positiveInteger(options.baseColorId(), "Base color ID"),
                positiveInteger(options.paletteId(), "Palette ID"),
                cordColorId
        );
    }

    private String requiredText(
            String value,
            int maxLength,
            String fieldName
    ) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " is required"
            );
        }

        String text = value.strip();

        if (text.length() > maxLength) {
            throw new IllegalArgumentException(
                    fieldName + " is too long"
            );
        }

        return text;
    }

    private int positiveInteger(
            BigDecimal value,
            String fieldName
    ) {
        if (value == null) {
            throw new IllegalArgumentException(
                    fieldName + " is required"
            );
        }

        try {
            int number = value.intValueExact();

            if (number > 0) {
                return number;
            }
        } catch (ArithmeticException exception) {
            // Значення не є допустимим цілим числом.
        }

        throw new IllegalArgumentException(
                fieldName + " must be a positive integer"
        );
    }

    private record CheckedItem(
            Integer productId,
            CustomItem custom,
            int quantity,
            int unitPrice
    ) {
    }

    public record OrderResult(
            int orderId,
            long totalAmount
    ) {
    }
}
