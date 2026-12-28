package ua.ukiyo;

import java.math.BigDecimal;

public record Product(
        int id, int typeId, String typeName, String name, String description, double price, String imagePath
) {
}