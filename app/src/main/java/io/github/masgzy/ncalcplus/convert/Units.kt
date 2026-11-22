package io.github.masgzy.ncalcplus.convert

import io.github.masgzy.ncalcplus.R

object Units {

    /** factor converts this unit to the category's base unit. */
    data class UnitDef(val symbol: String, val factor: Double)

    data class Category(val nameRes: Int, val units: List<UnitDef>, val temperature: Boolean = false)

    val categories: List<Category> = listOf(
        Category(
            R.string.unit_cat_length,
            listOf(
                UnitDef("m", 1.0), UnitDef("km", 1000.0), UnitDef("cm", 0.01), UnitDef("mm", 0.001),
                UnitDef("µm", 1.0E-6), UnitDef("nmi", 1852.0), UnitDef("mi", 1609.344),
                UnitDef("yd", 0.9144), UnitDef("ft", 0.3048), UnitDef("in", 0.0254),
            ),
        ),
        Category(
            R.string.unit_cat_mass,
            listOf(
                UnitDef("kg", 1.0), UnitDef("g", 0.001), UnitDef("mg", 1.0E-6), UnitDef("t", 1000.0),
                UnitDef("lb", 0.45359237), UnitDef("oz", 0.028349523125), UnitDef("ct", 0.0002),
            ),
        ),
        Category(
            R.string.unit_cat_temperature,
            listOf(UnitDef("°C", 1.0), UnitDef("°F", 1.0), UnitDef("K", 1.0)),
            temperature = true,
        ),
        Category(
            R.string.unit_cat_area,
            listOf(
                UnitDef("m²", 1.0), UnitDef("km²", 1.0E6), UnitDef("cm²", 1.0E-4), UnitDef("mm²", 1.0E-6),
                UnitDef("ha", 1.0E4), UnitDef("acre", 4046.8564224), UnitDef("ft²", 0.09290304),
                UnitDef("in²", 6.4516E-4),
            ),
        ),
        Category(
            R.string.unit_cat_volume,
            listOf(
                UnitDef("L", 1.0), UnitDef("mL", 0.001), UnitDef("m³", 1000.0), UnitDef("cm³", 0.001),
                UnitDef("gal", 3.785411784), UnitDef("qt", 0.946352946), UnitDef("pt", 0.473176473),
                UnitDef("fl oz", 0.0295735295625), UnitDef("ft³", 28.316846592), UnitDef("tbsp", 0.0147867648),
            ),
        ),
        Category(
            R.string.unit_cat_speed,
            listOf(
                UnitDef("m/s", 1.0), UnitDef("km/h", 1.0 / 3.6), UnitDef("mph", 0.44704),
                UnitDef("kn", 1852.0 / 3600.0), UnitDef("ft/s", 0.3048),
            ),
        ),
        Category(
            R.string.unit_cat_time,
            listOf(
                UnitDef("s", 1.0), UnitDef("ms", 0.001), UnitDef("min", 60.0), UnitDef("h", 3600.0),
                UnitDef("d", 86400.0), UnitDef("wk", 604800.0), UnitDef("yr", 31557600.0),
            ),
        ),
        Category(
            R.string.unit_cat_data,
            listOf(
                UnitDef("bit", 0.125), UnitDef("B", 1.0), UnitDef("KB", 1.0E3), UnitDef("KiB", 1024.0),
                UnitDef("MB", 1.0E6), UnitDef("MiB", 1048576.0), UnitDef("GB", 1.0E9),
                UnitDef("GiB", 1073741824.0), UnitDef("TB", 1.0E12),
            ),
        ),
    )

    fun convert(category: Category, from: UnitDef, to: UnitDef, value: Double): Double =
        if (category.temperature) {
            convertTemperature(from.symbol, to.symbol, value)
        } else {
            value * from.factor / to.factor
        }

    private fun convertTemperature(from: String, to: String, value: Double): Double {
        val celsius = when (from) {
            "°C" -> value
            "°F" -> (value - 32.0) * 5.0 / 9.0
            else -> value - 273.15
        }
        return when (to) {
            "°C" -> celsius
            "°F" -> celsius * 9.0 / 5.0 + 32.0
            else -> celsius + 273.15
        }
    }
}
