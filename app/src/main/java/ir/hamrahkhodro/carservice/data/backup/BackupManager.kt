package ir.hamrahkhodro.carservice.data.backup

import ir.hamrahkhodro.carservice.data.db.CarDao
import ir.hamrahkhodro.carservice.data.model.DocumentReminder
import ir.hamrahkhodro.carservice.data.model.ServiceItem
import ir.hamrahkhodro.carservice.data.model.ServiceRecord
import ir.hamrahkhodro.carservice.data.model.Vehicle
import org.json.JSONArray
import org.json.JSONObject

object BackupManager {

    private const val BACKUP_VERSION = 1

    suspend fun exportToJson(dao: CarDao): String {
        val root = JSONObject()
        root.put("version", BACKUP_VERSION)
        root.put("exportedAtMillis", System.currentTimeMillis())

        val vehiclesArr = JSONArray()
        val vehicles = dao.getAllVehiclesOnce()
        for (v in vehicles) {
            val vObj = JSONObject().apply {
                put("name", v.name)
                put("presetId", v.presetId)
                put("plateNumber", v.plateNumber)
                put("modelYear", v.modelYear)
                put("currentOdometerKm", v.currentOdometerKm)
                put("createdAtMillis", v.createdAtMillis)
            }

            val servicesArr = JSONArray()
            val services = dao.getServicesForVehicleOnce(v.id)
            val serviceKeyById = mutableMapOf<Long, String>()
            for (s in services) {
                serviceKeyById[s.id] = s.key
                servicesArr.put(
                    JSONObject().apply {
                        put("key", s.key)
                        put("title", s.title)
                        put("category", s.category)
                        put("iconKey", s.iconKey)
                        put("description", s.description)
                        put("standardIntervalKm", s.standardIntervalKm)
                        put("activeIntervalKm", s.activeIntervalKm)
                        put("standardIntervalMonths", s.standardIntervalMonths ?: JSONObject.NULL)
                        put("activeIntervalMonths", s.activeIntervalMonths ?: JSONObject.NULL)
                        put("lastServiceKm", s.lastServiceKm ?: JSONObject.NULL)
                        put("lastServiceMillis", s.lastServiceMillis ?: JSONObject.NULL)
                        put("lastNote", s.lastNote)
                        put("isCustom", s.isCustom)
                        put("isCritical", s.isCritical)
                        put("sortOrder", s.sortOrder)
                    }
                )
            }
            vObj.put("services", servicesArr)

            val recordsArr = JSONArray()
            for (r in dao.getRecordsForVehicleOnce(v.id)) {
                recordsArr.put(
                    JSONObject().apply {
                        put("serviceKey", serviceKeyById[r.serviceItemId] ?: "")
                        put("serviceTitle", r.serviceTitle)
                        put("odometerKm", r.odometerKm)
                        put("performedAtMillis", r.performedAtMillis)
                        put("costToman", r.costToman)
                        put("note", r.note)
                    }
                )
            }
            vObj.put("records", recordsArr)

            val remindersArr = JSONArray()
            for (rem in dao.getRemindersForVehicleOnce(v.id)) {
                remindersArr.put(
                    JSONObject().apply {
                        put("docType", rem.docType)
                        put("title", rem.title)
                        put("expiryMillis", rem.expiryMillis ?: JSONObject.NULL)
                        put("notifyDaysBefore", rem.notifyDaysBefore)
                        put("note", rem.note)
                    }
                )
            }
            vObj.put("reminders", remindersArr)

            vehiclesArr.put(vObj)
        }
        root.put("vehicles", vehiclesArr)
        return root.toString(2)
    }

    suspend fun importFromJson(dao: CarDao, jsonString: String): Long {
        val root = JSONObject(jsonString)
        val vehiclesArr = root.getJSONArray("vehicles")
        if (vehiclesArr.length() == 0) {
            throw IllegalArgumentException("فایل پشتیبان خالی است.")
        }

        dao.clearAllVehicles()
        var firstVehicleId = 1L

        for (i in 0 until vehiclesArr.length()) {
            val vObj = vehiclesArr.getJSONObject(i)
            val newVehicleId = dao.insertVehicle(
                Vehicle(
                    name = vObj.getString("name"),
                    presetId = vObj.optString("presetId", "general"),
                    plateNumber = vObj.optString("plateNumber", ""),
                    modelYear = vObj.optString("modelYear", ""),
                    currentOdometerKm = vObj.optInt("currentOdometerKm", 0),
                    createdAtMillis = vObj.optLong("createdAtMillis", System.currentTimeMillis())
                )
            )
            if (i == 0) firstVehicleId = newVehicleId

            val servicesArr = vObj.optJSONArray("services") ?: JSONArray()
            val keyToNewServiceId = mutableMapOf<String, Long>()
            for (j in 0 until servicesArr.length()) {
                val sObj = servicesArr.getJSONObject(j)
                val key = sObj.getString("key")
                val sid = dao.insertService(
                    ServiceItem(
                        vehicleId = newVehicleId,
                        key = key,
                        title = sObj.getString("title"),
                        category = sObj.getString("category"),
                        iconKey = sObj.optString("iconKey", "wrench"),
                        description = sObj.optString("description", ""),
                        standardIntervalKm = sObj.getInt("standardIntervalKm"),
                        activeIntervalKm = sObj.getInt("activeIntervalKm"),
                        standardIntervalMonths = if (sObj.isNull("standardIntervalMonths")) null else sObj.getInt("standardIntervalMonths"),
                        activeIntervalMonths = if (sObj.isNull("activeIntervalMonths")) null else sObj.getInt("activeIntervalMonths"),
                        lastServiceKm = if (sObj.isNull("lastServiceKm")) null else sObj.getInt("lastServiceKm"),
                        lastServiceMillis = if (sObj.isNull("lastServiceMillis")) null else sObj.getLong("lastServiceMillis"),
                        lastNote = sObj.optString("lastNote", ""),
                        isCustom = sObj.optBoolean("isCustom", false),
                        isCritical = sObj.optBoolean("isCritical", false),
                        sortOrder = sObj.optInt("sortOrder", j)
                    )
                )
                keyToNewServiceId[key] = sid
            }

            val recordsArr = vObj.optJSONArray("records") ?: JSONArray()
            val newRecords = mutableListOf<ServiceRecord>()
            for (k in 0 until recordsArr.length()) {
                val rObj = recordsArr.getJSONObject(k)
                val sKey = rObj.optString("serviceKey", "")
                val sid = keyToNewServiceId[sKey] ?: 0L
                newRecords.add(
                    ServiceRecord(
                        vehicleId = newVehicleId,
                        serviceItemId = sid,
                        serviceTitle = rObj.getString("serviceTitle"),
                        odometerKm = rObj.getInt("odometerKm"),
                        performedAtMillis = rObj.optLong("performedAtMillis", System.currentTimeMillis()),
                        costToman = rObj.optLong("costToman", 0L),
                        note = rObj.optString("note", "")
                    )
                )
            }
            if (newRecords.isNotEmpty()) dao.insertRecords(newRecords)

            val remindersArr = vObj.optJSONArray("reminders") ?: JSONArray()
            val newReminders = mutableListOf<DocumentReminder>()
            for (m in 0 until remindersArr.length()) {
                val remObj = remindersArr.getJSONObject(m)
                newReminders.add(
                    DocumentReminder(
                        vehicleId = newVehicleId,
                        docType = remObj.getString("docType"),
                        title = remObj.getString("title"),
                        expiryMillis = if (remObj.isNull("expiryMillis")) null else remObj.getLong("expiryMillis"),
                        notifyDaysBefore = remObj.optInt("notifyDaysBefore", 30),
                        note = remObj.optString("note", "")
                    )
                )
            }
            if (newReminders.isNotEmpty()) dao.insertReminders(newReminders)
        }
        return firstVehicleId
    }
}
