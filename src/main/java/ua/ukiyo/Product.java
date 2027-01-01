package ua.ukiyo;

public record Product(
        int id,
        int typeId,
        String typeName,
        String name,
        String description,
        int price,
        String imagePath
) {
}