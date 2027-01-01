package ua.ukiyo;

// Перевірені параметри виробу. Для прикраси без шнурка cordColorId дорівнює null.
public record CustomItem(
        int typeId,
        int designId,
        int baseColorId,
        int paletteId,
        Integer cordColorId
) {
}
