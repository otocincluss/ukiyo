package ua.ukiyo;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class BuilderRepository {

    private final JdbcTemplate jdbcTemplate;

    public BuilderRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public BuilderOptions findAll() {

        var types = jdbcTemplate.query(
                "SELECT * FROM jewelry_types ORDER BY id",
                (rs, rowNum) -> new BuilderOptions.JewelryType(
                        rs.getInt("id"),
                        rs.getInt("group_id"),
                        rs.getString("name"),
                        rs.getBoolean("has_cord")
                )
        );

        var designs = jdbcTemplate.query(
                "SELECT * FROM designs ORDER BY id",
                (rs, rowNum) -> new BuilderOptions.Design(
                        rs.getInt("id"),
                        rs.getInt("group_id"),
                        rs.getString("name"),
                        rs.getString("image_path")
                )
        );

        var baseColors = jdbcTemplate.query(
                "SELECT * FROM base_colors ORDER BY id",
                (rs, rowNum) -> new BuilderOptions.ImageOption(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("image_path")
                )
        );

        var palettes = jdbcTemplate.query(
                "SELECT * FROM palettes ORDER BY id",
                (rs, rowNum) -> new BuilderOptions.ImageOption(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("image_path")
                )
        );

        var cordColors = jdbcTemplate.query(
                "SELECT * FROM cord_colors ORDER BY id",
                (rs, rowNum) -> new BuilderOptions.CordColor(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("hex_code")
                )
        );

        var prices = jdbcTemplate.query(
                """
                SELECT type_id, design_id, price
                FROM custom_prices
                ORDER BY type_id, design_id
                """,
                (rs, rowNum) -> new BuilderOptions.CustomPrice(
                        rs.getInt("type_id"),
                        rs.getInt("design_id"),
                        rs.getInt("price")
                )
        );

        return new BuilderOptions(
                types,
                designs,
                baseColors,
                palettes,
                cordColors,
                prices
        );
    }
}