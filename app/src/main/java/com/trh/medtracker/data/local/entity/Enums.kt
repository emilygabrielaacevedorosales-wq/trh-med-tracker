package com.trh.medtracker.data.local.entity

import kotlinx.serialization.Serializable

// @Serializable
enum class MedicationType(val displayName: String, val iconName: String) {
    ESTRADIOL("Estradiol", "ic_estrogen"),
    PROGESTERONE("Progesterona", "ic_progesterone"),
    TESTOSTERONE("Testosterona", "ic_testosterone"),
    ANTI_ANDROGEN("Antiandrógeno", "ic_anti_androgen"),
    GNRH_ANALOG("Análogo GnRH", "ic_gnrh"),
    OTHER("Otro", "ic_medication")
}

// @Serializable
enum class Route(val displayName: String, val iconName: String) {
    ORAL("Oral", "ic_route_oral"),
    SUBLINGUAL("Sublingual", "ic_route_sublingual"),
    TRANSDERMAL_PATCH("Parche transdérmico", "ic_route_patch"),
    TRANSDERMAL_GEL("Gel transdérmico", "ic_route_gel"),
    INJECTION_IM("Inyección IM", "ic_route_im"),
    INJECTION_SC("Inyección SC", "ic_route_sc"),
    SUBCUTANEOUS_IMPLANT("Implante subcutáneo", "ic_route_implant"),
    NASAL("Nasal", "ic_route_nasal"),
    VAGINAL("Vaginal", "ic_route_vaginal"),
    RECTAL("Rectal", "ic_route_rectal")
}

// @Serializable
enum class FrequencyUnit(val displayName: String, val shortName: String) {
    DAILY("Diario", "día"),
    WEEKLY("Semanal", "sem"),
    BIWEEKLY("Quincenal", "15d"),
    MONTHLY("Mensual", "mes"),
    EVERY_X_DAYS("Cada X días", "días"),
    CUSTOM("Personalizado", "custom")
}

// @Serializable
enum class DoseStatus(val displayName: String, val colorRes: Int, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    PENDING("Pendiente", 0xFFFF9800, androidx.compose.material.icons.filled.Schedule),      // Amber
    TAKEN("Tomada", 0xFF4CAF50, androidx.compose.material.icons.filled.CheckCircle),           // Green
    MISSED("No tomada", 0xFFF44336, androidx.compose.material.icons.filled.Close),       // Red
    SKIPPED("Omitida", 0xFF9E9E9E, androidx.compose.material.icons.filled.Remove),        // Grey
    PARTIAL("Parcial", 0xFF2196F3, androidx.compose.material.icons.filled.Remove)         // Blue
}

// @Serializable
enum class InjectionSite(val displayName: String, val bodyRegion: String, val rotationOrder: Int) {
    GLUTEUS_LEFT("Glúteo izquierdo", "gluteus", 0),
    GLUTEUS_RIGHT("Glúteo derecho", "gluteus", 1),
    THIGH_LEFT("Muslo izquierdo", "thigh", 2),
    THIGH_RIGHT("Muslo derecho", "thigh", 3),
    ABDOMEN_LOWER_LEFT("Abdomen inferior izq.", "abdomen", 4),
    ABDOMEN_LOWER_RIGHT("Abdomen inferior der.", "abdomen", 5),
    ARM_LEFT("Brazo izquierdo", "arm", 6),
    ARM_RIGHT("Brazo derecho", "arm", 7)
}

// @Serializable
enum class LabUnit(val symbol: String) {
    PG_ML("pg/mL"),
    NG_ML("ng/mL"),
    NG_DL("ng/dL"),
    PMOL_L("pmol/L"),
    NMOL_L("nmol/L"),
    IU_L("IU/L"),
    U_L("U/L"),
    MG_DL("mg/dL"),
    G_DL("g/dL"),
    MMOL_L("mmol/L"),
    PERCENT("%"),
    RATIO("ratio"),
    CELLS_UL("cells/µL"),
    THOUSAND_UL("K/µL"),
    MILLION_UL("M/µL"),
    FL("fL"),
    PG("pg")
}

// @Serializable
enum class AlertSeverity(val displayName: String, val priority: Int) {
    INFO("Información", 0),
    WARNING("Advertencia", 1),
    CRITICAL("Crítico", 2)
}

// @Serializable
enum class SyncStatus(val displayName: String) {
    SYNCED("Sincronizado"),
    PENDING("Pendiente"),
    CONFLICT("Conflicto"),
    ERROR("Error")
}

// @Serializable
enum class AppTheme(val displayName: String) {
    SYSTEM("Sistema"),
    LIGHT("Claro"),
    DARK("Oscuro")
}

// @Serializable
enum class NotificationTiming(val displayName: String, val minutesBefore: Int) {
    AT_TIME("En la hora exacta", 0),
    MIN_15("15 min antes", 15),
    MIN_30("30 min antes", 30),
    HOUR_1("1 hora antes", 60),
    HOUR_2("2 horas antes", 120)
}