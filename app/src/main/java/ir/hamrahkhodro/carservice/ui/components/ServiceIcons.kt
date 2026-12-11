package ir.hamrahkhodro.carservice.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AirlineSeatReclineNormal
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DiscFull
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.OilBarrel
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.TireRepair
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.ui.graphics.vector.ImageVector

object ServiceIcons {

    fun iconFor(iconKey: String): ImageVector = when (iconKey) {
        "oil" -> Icons.Rounded.OilBarrel
        "filter" -> Icons.Rounded.FilterAlt
        "air" -> Icons.Rounded.Air
        "belt" -> Icons.Rounded.Sync
        "ac" -> Icons.Rounded.AcUnit
        "fuel" -> Icons.Rounded.LocalGasStation
        "spark" -> Icons.Rounded.ElectricBolt
        "brake" -> Icons.Rounded.DiscFull
        "gearbox" -> Icons.Rounded.Settings
        "coolant" -> Icons.Rounded.Thermostat
        "brake_fluid" -> Icons.Rounded.WaterDrop
        "tire" -> Icons.Rounded.TireRepair
        "steering" -> Icons.Rounded.RadioButtonChecked
        "battery" -> Icons.Rounded.BatteryChargingFull
        "wiper" -> Icons.Rounded.CleaningServices
        "engine" -> Icons.Rounded.Speed
        "abs" -> Icons.Rounded.Warning
        "airbag" -> Icons.Rounded.AirlineSeatReclineNormal
        "shield" -> Icons.Rounded.Shield
        "car" -> Icons.Rounded.DirectionsCar
        else -> Icons.Rounded.Build
    }

    val selectableIcons: List<Pair<String, String>> = listOf(
        "wrench" to "آچار عمومی",
        "oil" to "روغن و مایعات",
        "filter" to "فیلتر",
        "belt" to "تسمه",
        "spark" to "برق و جرقه",
        "brake" to "ترمز",
        "tire" to "لاستیک",
        "battery" to "باتری",
        "ac" to "کولر و تهویه",
        "gearbox" to "گیربکس"
    )
}
