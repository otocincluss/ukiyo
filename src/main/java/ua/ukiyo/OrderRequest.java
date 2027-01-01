package ua.ukiyo;

import java.math.BigDecimal;
import java.util.List;

public record OrderRequest(
        String firstName,
        String lastName,
        String phone,
        String email,
        String city,
        String postOffice,
        String paymentMethod,
        List<Item> items
) {
    public record Item(
            BigDecimal productId,
            BigDecimal customItemId,
            CustomOptions custom,
            BigDecimal quantity
    ) {
    }

    public record CustomOptions(
            BigDecimal typeId,
            BigDecimal designId,
            BigDecimal baseColorId,
            BigDecimal paletteId,
            BigDecimal cordColorId
    ) {
    }
}
