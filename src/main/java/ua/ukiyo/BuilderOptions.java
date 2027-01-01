package ua.ukiyo;

import java.util.List;

public record BuilderOptions(
        List<JewelryType> types,
        List<Design> designs,
        List<ImageOption> baseColors,
        List<ImageOption> palettes,
        List<CordColor> cordColors,
        List<CustomPrice> prices
) {

    public record JewelryType(
            int id,
            int groupId,
            String name,
            boolean hasCord
    ) {}

    public record Design(
            int id,
            int groupId,
            String name,
            String imagePath
    ) {}

    public record ImageOption(
            int id,
            String name,
            String imagePath
    ) {}

    public record CordColor(
            int id,
            String name,
            String hexCode
    ) {}

    public record CustomPrice(
            int typeId,
            int designId,
            int price
    ) {}
}