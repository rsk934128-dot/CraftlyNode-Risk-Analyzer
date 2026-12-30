package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.nodeAuditDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "node_audit_preferences")

data class StoredAuditWorkspace(
  val darkTheme: Boolean = true,
  val hasCompletedWizard: Boolean = false,
  val lastBackupTimestampMs: Long = 0L,
  val profiles: List<AuditProfile> = listOf(AuditProfile()),
  val activeProfileId: String = "default_craftly",
)

class AuditPreferencesRepository(private val context: Context) {

  private object Keys {
    val DARK_THEME = booleanPreferencesKey("dark_theme")
    val WIZARD_DONE = booleanPreferencesKey("wizard_completed_v1")
    val LAST_BACKUP_MS = androidx.datastore.preferences.core.longPreferencesKey("last_backup_ms_v1")
    val PROFILES_JSON = stringPreferencesKey("audit_profiles_json_v2")
    val ACTIVE_PROFILE_ID = stringPreferencesKey("active_profile_id_v2")

    // Legacy v1 single-profile keys
    val CALC_WATTS = floatPreferencesKey("calc_watts")
    val CALC_HOURS = floatPreferencesKey("calc_hours")
    val CALC_RATE = floatPreferencesKey("calc_rate")
    val CALC_PAYOUT = floatPreferencesKey("calc_payout")
    val CALC_CURRENCY = stringPreferencesKey("calc_currency")

    fun checkKey(itemId: String) = stringPreferencesKey("check_status_$itemId")
    fun noteKey(categoryId: String) = stringPreferencesKey("category_note_$categoryId")
  }

  val workspaceFlow: Flow<StoredAuditWorkspace> =
    context.nodeAuditDataStore.data.map { prefs ->
      val darkTheme = prefs[Keys.DARK_THEME] ?: true
      val wizardDone = prefs[Keys.WIZARD_DONE] ?: false
      val lastBackupMs = prefs[Keys.LAST_BACKUP_MS] ?: 0L
      val rawJson = prefs[Keys.PROFILES_JSON]

      val parsedProfiles =
        if (!rawJson.isNullOrBlank()) decodeProfiles(rawJson) else emptyList()

      val profiles =
        if (parsedProfiles.isNotEmpty()) parsedProfiles else listOf(migrateLegacyProfile(prefs))

      val storedActiveId = prefs[Keys.ACTIVE_PROFILE_ID]
      val activeId =
        if (profiles.any { it.id == storedActiveId }) storedActiveId!! else profiles.first().id

      StoredAuditWorkspace(
        darkTheme = darkTheme,
        hasCompletedWizard = wizardDone,
        lastBackupTimestampMs = lastBackupMs,
        profiles = profiles,
        activeProfileId = activeId,
      )
    }

  suspend fun setDarkTheme(darkTheme: Boolean) {
    context.nodeAuditDataStore.edit { it[Keys.DARK_THEME] = darkTheme }
  }

  suspend fun setWizardCompleted(completed: Boolean) {
    context.nodeAuditDataStore.edit { it[Keys.WIZARD_DONE] = completed }
  }

  suspend fun setLastBackupTimestamp(timestampMs: Long) {
    context.nodeAuditDataStore.edit { it[Keys.LAST_BACKUP_MS] = timestampMs }
  }

  suspend fun saveWorkspace(profiles: List<AuditProfile>, activeProfileId: String) {
    val safeProfiles = if (profiles.isEmpty()) listOf(AuditProfile()) else profiles
    val safeActiveId =
      if (safeProfiles.any { it.id == activeProfileId }) activeProfileId else safeProfiles.first().id
    val encoded = encodeProfilesArray(safeProfiles).toString()
    context.nodeAuditDataStore.edit { prefs ->
      prefs[Keys.PROFILES_JSON] = encoded
      prefs[Keys.ACTIVE_PROFILE_ID] = safeActiveId
    }
  }

  fun exportBackupJson(profiles: List<AuditProfile>, activeProfileId: String, darkTheme: Boolean): String {
    val root = JSONObject()
    root.put("app", "NodeAudit")
    root.put("schemaVersion", 3)
    root.put("exportedAtMs", System.currentTimeMillis())
    root.put("darkTheme", darkTheme)
    root.put("activeProfileId", activeProfileId)
    root.put("profiles", encodeProfilesArray(profiles))
    return root.toString(2)
  }

  fun parseBackupJson(rawJson: String): Result<List<AuditProfile>> {
    return runCatching {
      val trimmed = rawJson.trim()
      require(trimmed.isNotEmpty()) { "ফাইলটি খালি" }
      val profilesArray =
        if (trimmed.startsWith("[")) {
          JSONArray(trimmed)
        } else {
          val obj = JSONObject(trimmed)
          require(obj.has("profiles")) { "বৈধ NodeAudit ব্যাকআপ ফরম্যাট নয়" }
          obj.getJSONArray("profiles")
        }
      val decoded = decodeProfiles(profilesArray.toString())
      require(decoded.isNotEmpty()) { "কোনো বৈধ প্রোফাইল পাওয়া যায়নি" }
      decoded
    }
  }

  private fun migrateLegacyProfile(prefs: Preferences): AuditProfile {
    val statuses =
      NodeAuditContent.allChecklistItems.associate { item ->
        val raw = prefs[Keys.checkKey(item.id)]
        val status = CheckStatus.entries.firstOrNull { it.name == raw } ?: CheckStatus.PENDING
        item.id to status
      }
    val notes =
      NodeAuditContent.checklistCategories
        .associate { category -> category.id to (prefs[Keys.noteKey(category.id)] ?: "") }
        .filterValues { it.isNotBlank() }

    val currency =
      CurrencyMode.entries.firstOrNull { it.name == prefs[Keys.CALC_CURRENCY] } ?: CurrencyMode.BDT

    return AuditProfile(
      id = "default_craftly",
      name = "Craftly Robot পাইলট",
      platformName = "Craftly Robot",
      hardwareLabel = "অফিস পিসি (${(prefs[Keys.CALC_WATTS] ?: 150f).toInt()}W)",
      checkStatuses = statuses,
      categoryNotes = notes,
      calculator =
        CalculatorState(
          watts = prefs[Keys.CALC_WATTS] ?: 150f,
          dailyHours = prefs[Keys.CALC_HOURS] ?: 8f,
          electricityRate = prefs[Keys.CALC_RATE] ?: currency.defaultRate,
          monthlyPayout = prefs[Keys.CALC_PAYOUT] ?: 0f,
          currency = currency,
          monthlyDepreciation = currency.defaultDepreciation,
        ),
    )
  }

  private fun encodeProfilesArray(profiles: List<AuditProfile>): JSONArray {
    val array = JSONArray()
    profiles.forEach { profile ->
      val obj = JSONObject()
      obj.put("id", profile.id)
      obj.put("name", profile.name)
      obj.put("platformName", profile.platformName)
      obj.put("hardwareLabel", profile.hardwareLabel)
      obj.put("createdAtMs", profile.createdAtMs)

      val statusesObj = JSONObject()
      profile.checkStatuses.forEach { (id, status) -> statusesObj.put(id, status.name) }
      obj.put("checkStatuses", statusesObj)

      val notesObj = JSONObject()
      profile.categoryNotes.forEach { (catId, note) ->
        if (note.isNotBlank()) notesObj.put(catId, note)
      }
      obj.put("categoryNotes", notesObj)

      val weightsObj = JSONObject()
      profile.categoryWeights.forEach { (catId, w) -> weightsObj.put(catId, w.toDouble()) }
      obj.put("categoryWeights", weightsObj)

      val customArr = JSONArray()
      profile.customChecklistItems.forEach { item ->
        val itemObj = JSONObject()
        itemObj.put("id", item.id)
        itemObj.put("categoryId", item.categoryId)
        itemObj.put("questionBn", item.questionBn)
        itemObj.put("guidanceBn", item.guidanceBn)
        itemObj.put("severityWeight", item.severityWeight)
        customArr.put(itemObj)
      }
      obj.put("customChecklistItems", customArr)

      val snapArr = JSONArray()
      profile.snapshots.forEach { snap ->
        val sObj = JSONObject()
        sObj.put("id", snap.id)
        sObj.put("timestampMs", snap.timestampMs)
        sObj.put("readinessPercent", snap.readinessPercent)
        sObj.put("verifiedCount", snap.verifiedCount)
        sObj.put("flaggedCount", snap.flaggedCount)
        sObj.put("naCount", snap.naCount)
        sObj.put("monthlyTotalCost", snap.monthlyTotalCost.toDouble())
        sObj.put("netMonthlyBalance", snap.netMonthlyBalance.toDouble())
        sObj.put("verdict", snap.verdict.name)
        sObj.put("note", snap.note)
        snapArr.put(sObj)
      }
      obj.put("snapshots", snapArr)

      val evidenceObj = JSONObject()
      profile.evidencePaths.forEach { (itemId, paths) ->
        if (paths.isNotEmpty()) {
          val pArr = JSONArray()
          paths.forEach { pArr.put(it) }
          evidenceObj.put(itemId, pArr)
        }
      }
      obj.put("evidencePaths", evidenceObj)

      val calc = profile.calculator
      val calcObj = JSONObject()
      calcObj.put("watts", calc.watts.toDouble())
      calcObj.put("dailyHours", calc.dailyHours.toDouble())
      calcObj.put("electricityRate", calc.electricityRate.toDouble())
      calcObj.put("monthlyPayout", calc.monthlyPayout.toDouble())
      calcObj.put("currency", calc.currency.name)
      calcObj.put("includeDepreciation", calc.includeDepreciation)
      calcObj.put("monthlyDepreciation", calc.monthlyDepreciation.toDouble())
      calcObj.put("useTieredSlab", calc.useTieredSlab)
      calcObj.put("householdBaseUnits", calc.householdBaseUnits.toDouble())
      obj.put("calculator", calcObj)

      array.put(obj)
    }
    return array
  }

  private fun decodeProfiles(rawJson: String): List<AuditProfile> {
    return runCatching {
      val array = JSONArray(rawJson)
      buildList {
        for (i in 0 until array.length()) {
          val obj = array.optJSONObject(i) ?: continue
          val customItems = mutableListOf<ChecklistItem>()
          val customArr = obj.optJSONArray("customChecklistItems")
          if (customArr != null) {
            for (j in 0 until customArr.length()) {
              val itemObj = customArr.optJSONObject(j) ?: continue
              val q = itemObj.optString("questionBn")
              if (q.isBlank()) continue
              customItems.add(
                ChecklistItem(
                  id = itemObj.optString("id").ifBlank { "custom_${i}_$j" },
                  categoryId = itemObj.optString("categoryId", "resource_thermal"),
                  questionBn = q,
                  guidanceBn = itemObj.optString("guidanceBn"),
                  severityWeight = itemObj.optInt("severityWeight", 8).coerceIn(2, 20),
                  isCustom = true,
                )
              )
            }
          }

          val statusesObj = obj.optJSONObject("checkStatuses")
          val statusMap = mutableMapOf<String, CheckStatus>()
          (NodeAuditContent.allChecklistItems + customItems).forEach { item ->
            val rawStatus = statusesObj?.optString(item.id)
            statusMap[item.id] =
              CheckStatus.entries.firstOrNull { it.name == rawStatus } ?: CheckStatus.PENDING
          }

          val notesObj = obj.optJSONObject("categoryNotes")
          val notesMap = mutableMapOf<String, String>()
          if (notesObj != null) {
            val keys = notesObj.keys()
            while (keys.hasNext()) {
              val key = keys.next()
              notesMap[key] = notesObj.optString(key)
            }
          }

          val weightsObj = obj.optJSONObject("categoryWeights")
          val weightsMap = mutableMapOf<String, Float>()
          if (weightsObj != null) {
            val keys = weightsObj.keys()
            while (keys.hasNext()) {
              val key = keys.next()
              weightsMap[key] = weightsObj.optDouble(key, 1.0).toFloat().coerceIn(0.5f, 2.0f)
            }
          }

          val snapshotsList = mutableListOf<AuditSnapshot>()
          val snapArr = obj.optJSONArray("snapshots")
          if (snapArr != null) {
            for (k in 0 until snapArr.length()) {
              val sObj = snapArr.optJSONObject(k) ?: continue
              snapshotsList.add(
                AuditSnapshot(
                  id = sObj.optString("id").ifBlank { "snap_${i}_$k" },
                  timestampMs = sObj.optLong("timestampMs", System.currentTimeMillis()),
                  readinessPercent = sObj.optInt("readinessPercent", 0).coerceIn(0, 100),
                  verifiedCount = sObj.optInt("verifiedCount", 0),
                  flaggedCount = sObj.optInt("flaggedCount", 0),
                  naCount = sObj.optInt("naCount", 0),
                  monthlyTotalCost = sObj.optDouble("monthlyTotalCost", 0.0).toFloat(),
                  netMonthlyBalance = sObj.optDouble("netMonthlyBalance", 0.0).toFloat(),
                  verdict =
                    DecisionVerdict.entries.firstOrNull { it.name == sObj.optString("verdict") }
                      ?: DecisionVerdict.HOLD_AND_VERIFY,
                  note = sObj.optString("note"),
                )
              )
            }
          }

          val evidenceObj = obj.optJSONObject("evidencePaths")
          val evidenceMap = mutableMapOf<String, List<String>>()
          if (evidenceObj != null) {
            val keys = evidenceObj.keys()
            while (keys.hasNext()) {
              val key = keys.next()
              val arr = evidenceObj.optJSONArray(key) ?: continue
              val paths = mutableListOf<String>()
              for (pIdx in 0 until arr.length()) {
                val pStr = arr.optString(pIdx)
                if (pStr.isNotBlank()) paths.add(pStr)
              }
              if (paths.isNotEmpty()) evidenceMap[key] = paths
            }
          }

          val calcObj = obj.optJSONObject("calculator")
          val currency =
            CurrencyMode.entries.firstOrNull { it.name == calcObj?.optString("currency") }
              ?: CurrencyMode.BDT
          val calculator =
            CalculatorState(
              watts = (calcObj?.optDouble("watts", 150.0) ?: 150.0).toFloat(),
              dailyHours = (calcObj?.optDouble("dailyHours", 8.0) ?: 8.0).toFloat(),
              electricityRate =
                (calcObj?.optDouble("electricityRate", currency.defaultRate.toDouble())
                    ?: currency.defaultRate.toDouble())
                  .toFloat(),
              monthlyPayout = (calcObj?.optDouble("monthlyPayout", 0.0) ?: 0.0).toFloat(),
              currency = currency,
              includeDepreciation = calcObj?.optBoolean("includeDepreciation", false) ?: false,
              monthlyDepreciation =
                (calcObj?.optDouble("monthlyDepreciation", currency.defaultDepreciation.toDouble())
                    ?: currency.defaultDepreciation.toDouble())
                  .toFloat(),
              useTieredSlab = calcObj?.optBoolean("useTieredSlab", false) ?: false,
              householdBaseUnits = (calcObj?.optDouble("householdBaseUnits", 150.0) ?: 150.0).toFloat(),
            )

          val id = obj.optString("id").ifBlank { "profile_$i" }
          val name = obj.optString("name").ifBlank { "অডিট প্রোফাইল ${i + 1}" }
          add(
            AuditProfile(
              id = id,
              name = name,
              platformName = obj.optString("platformName").ifBlank { "P2P AI" },
              hardwareLabel = obj.optString("hardwareLabel").ifBlank { "অফিস পিসি" },
              createdAtMs = obj.optLong("createdAtMs", System.currentTimeMillis()),
              checkStatuses = statusMap,
              categoryNotes = notesMap,
              categoryWeights = weightsMap,
              customChecklistItems = customItems,
              evidencePaths = evidenceMap,
              snapshots = snapshotsList,
              calculator = calculator,
            )
          )
        }
      }
    }.getOrDefault(emptyList())
  }
}
