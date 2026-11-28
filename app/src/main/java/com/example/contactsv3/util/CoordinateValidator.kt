package com.example.contactsv3.util

/** Validation des coordonnées GPS saisies (testable sans Android). */
object CoordinateValidator {

    enum class Error { NONE, LAT_NOT_NUMBER, LON_NOT_NUMBER, LAT_RANGE, LON_RANGE, INCOMPLETE }

    data class Result(val error: Error, val latitude: Double?, val longitude: Double?) {
        val ok: Boolean get() = error == Error.NONE
    }

    private fun parse(s: String): Double? {
        val v = s.trim().replace(',', '.').toDoubleOrNull() ?: return null
        return if (v.isNaN() || v.isInfinite()) null else v
    }

    /** Deux champs vides = « pas de position » (valide). Un seul rempli = erreur. */
    fun validate(latText: String, lonText: String): Result {
        val latEmpty = latText.isBlank()
        val lonEmpty = lonText.isBlank()
        if (latEmpty && lonEmpty) return Result(Error.NONE, null, null)
        if (latEmpty || lonEmpty) return Result(Error.INCOMPLETE, null, null)
        val lat = parse(latText) ?: return Result(Error.LAT_NOT_NUMBER, null, null)
        val lon = parse(lonText) ?: return Result(Error.LON_NOT_NUMBER, null, null)
        if (lat < -90.0 || lat > 90.0) return Result(Error.LAT_RANGE, null, null)
        if (lon < -180.0 || lon > 180.0) return Result(Error.LON_RANGE, null, null)
        return Result(Error.NONE, lat, lon)
    }

    fun isValid(lat: Double?, lon: Double?): Boolean =
        lat != null && lon != null && lat in -90.0..90.0 && lon in -180.0..180.0
}
