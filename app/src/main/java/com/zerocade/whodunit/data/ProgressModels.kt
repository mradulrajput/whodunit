package com.zerocade.whodunit.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.max

data class SolvedRecord(
    val won: Boolean,
    val guess: List<Int>,
    val hintsUsed: Int = 0
)

data class CaseProgress(
    val pos: List<Int?>,
    val marks: Set<Int>
)

data class PlayerProgressState(
    val solvedCases: Map<Int, SolvedRecord> = emptyMap(),
    val inProgress: Map<Int, CaseProgress> = emptyMap(),
    val unlockedCount: Int = INITIAL_UNLOCKED,
    val hintsRemaining: Int = INITIAL_HINTS,
    val placeRemaining: Int = INITIAL_PLACE_CHARGES,
    val hapticsEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val hasSeenTutorial: Boolean = false,
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val lastCaseId: Int = 1,
    val lastCloudSyncMs: Long = 0L
) {
    val totalSolvedCount: Int get() = solvedCases.size
    val totalWonCount: Int get() = solvedCases.values.count { it.won }

    /**
     * Ensures at least [ROLLING_UNLOCK_BUFFER] (8) unsolved cases remain open to pick from,
     * up to [TOTAL_CASES].
     */
    fun recomputeUnlocked(): PlayerProgressState {
        val targetOpen = (solvedCases.size + ROLLING_UNLOCK_BUFFER).coerceIn(INITIAL_UNLOCKED, TOTAL_CASES)
        return copy(unlockedCount = max(unlockedCount, targetOpen).coerceAtMost(TOTAL_CASES))
    }

    fun isUnlocked(caseId: Int): Boolean = caseId in 1..unlockedCount || solvedCases.containsKey(caseId)

    fun nextRecommendedCaseId(): Int {
        if (lastCaseId in 1..unlockedCount && !solvedCases.containsKey(lastCaseId)) {
            return lastCaseId
        }
        for (id in 1..unlockedCount) {
            if (!solvedCases.containsKey(id)) return id
        }
        return 1
    }

    fun toJson(): String {
        val root = JSONObject()
        root.put("unlockedCount", unlockedCount)
        root.put("hintsRemaining", hintsRemaining)
        root.put("placeRemaining", placeRemaining)
        root.put("hapticsEnabled", hapticsEnabled)
        root.put("musicEnabled", musicEnabled)
        root.put("hasSeenTutorial", hasSeenTutorial)
        root.put("streak", streak)
        root.put("bestStreak", bestStreak)
        root.put("lastCaseId", lastCaseId)
        root.put("lastCloudSyncMs", lastCloudSyncMs)

        val solvedObj = JSONObject()
        solvedCases.forEach { (id, rec) ->
            val rObj = JSONObject()
            rObj.put("won", rec.won)
            rObj.put("hintsUsed", rec.hintsUsed)
            rObj.put("guess", JSONArray(rec.guess))
            solvedObj.put(id.toString(), rObj)
        }
        root.put("solvedCases", solvedObj)

        val progObj = JSONObject()
        inProgress.forEach { (id, prog) ->
            val pObj = JSONObject()
            pObj.put("pos", JSONArray(prog.pos.map { it ?: -1 }))
            pObj.put("marks", JSONArray(prog.marks.toList()))
            progObj.put(id.toString(), pObj)
        }
        root.put("inProgress", progObj)

        return root.toString()
    }

    companion object {
        const val TOTAL_CASES = 500
        const val INITIAL_UNLOCKED = 8
        const val ROLLING_UNLOCK_BUFFER = 8
        const val INITIAL_HINTS = 5
        const val INITIAL_PLACE_CHARGES = 2

        fun fromJson(json: String): PlayerProgressState {
            val root = JSONObject(json)
            val solvedMap = HashMap<Int, SolvedRecord>()
            val solvedObj = root.optJSONObject("solvedCases")
            if (solvedObj != null) {
                val keys = solvedObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val id = k.toIntOrNull() ?: continue
                    val rObj = solvedObj.getJSONObject(k)
                    val guessArr = rObj.optJSONArray("guess") ?: JSONArray()
                    val guess = List(guessArr.length()) { idx -> guessArr.getInt(idx) }
                    solvedMap[id] = SolvedRecord(
                        won = rObj.optBoolean("won", false),
                        guess = guess,
                        hintsUsed = rObj.optInt("hintsUsed", 0)
                    )
                }
            }

            val progMap = HashMap<Int, CaseProgress>()
            val progObj = root.optJSONObject("inProgress")
            if (progObj != null) {
                val keys = progObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val id = k.toIntOrNull() ?: continue
                    val pObj = progObj.getJSONObject(k)
                    val posArr = pObj.optJSONArray("pos") ?: JSONArray()
                    val pos = List(posArr.length()) { idx ->
                        val v = posArr.getInt(idx)
                        if (v < 0) null else v
                    }
                    val marksArr = pObj.optJSONArray("marks") ?: JSONArray()
                    val marks = HashSet<Int>(marksArr.length())
                    for (m in 0 until marksArr.length()) marks.add(marksArr.getInt(m))
                    progMap[id] = CaseProgress(pos = pos, marks = marks)
                }
            }

            return PlayerProgressState(
                solvedCases = solvedMap,
                inProgress = progMap,
                unlockedCount = root.optInt("unlockedCount", INITIAL_UNLOCKED).coerceIn(INITIAL_UNLOCKED, TOTAL_CASES),
                hintsRemaining = root.optInt("hintsRemaining", INITIAL_HINTS).coerceAtLeast(0),
                placeRemaining = root.optInt("placeRemaining", INITIAL_PLACE_CHARGES).coerceAtLeast(0),
                hapticsEnabled = root.optBoolean("hapticsEnabled", true),
                musicEnabled = root.optBoolean("musicEnabled", true),
                hasSeenTutorial = root.optBoolean("hasSeenTutorial", false),
                streak = root.optInt("streak", 0).coerceAtLeast(0),
                bestStreak = root.optInt("bestStreak", 0).coerceAtLeast(0),
                lastCaseId = root.optInt("lastCaseId", 1).coerceIn(1, TOTAL_CASES),
                lastCloudSyncMs = root.optLong("lastCloudSyncMs", 0L)
            ).recomputeUnlocked()
        }

        fun merge(local: PlayerProgressState, cloud: PlayerProgressState): PlayerProgressState {
            val mergedSolved = HashMap(cloud.solvedCases)
            local.solvedCases.forEach { (id, localRec) ->
                val cloudRec = mergedSolved[id]
                if (cloudRec == null || (localRec.won && !cloudRec.won)) {
                    mergedSolved[id] = localRec
                }
            }

            val mergedProg = HashMap(cloud.inProgress)
            local.inProgress.forEach { (id, localProg) ->
                if (!mergedSolved.containsKey(id)) {
                    mergedProg[id] = localProg
                }
            }
            mergedSolved.keys.forEach { mergedProg.remove(it) }

            return PlayerProgressState(
                solvedCases = mergedSolved,
                inProgress = mergedProg,
                unlockedCount = max(local.unlockedCount, cloud.unlockedCount),
                hintsRemaining = max(local.hintsRemaining, cloud.hintsRemaining),
                placeRemaining = max(local.placeRemaining, cloud.placeRemaining),
                hapticsEnabled = local.hapticsEnabled,
                musicEnabled = local.musicEnabled,
                hasSeenTutorial = local.hasSeenTutorial || cloud.hasSeenTutorial,
                streak = max(local.streak, cloud.streak),
                bestStreak = max(local.bestStreak, cloud.bestStreak),
                lastCaseId = if (local.lastCaseId > 1) local.lastCaseId else cloud.lastCaseId,
                lastCloudSyncMs = System.currentTimeMillis()
            ).recomputeUnlocked()
        }
    }
}

class ProgressStore(context: Context) {
    private val prefs = context.getSharedPreferences("whodunit_prefs_v1", Context.MODE_PRIVATE)

    fun load(): PlayerProgressState {
        val raw = prefs.getString(KEY_STATE, null) ?: return PlayerProgressState()
        return runCatching { PlayerProgressState.fromJson(raw) }.getOrElse { PlayerProgressState() }
    }

    fun save(state: PlayerProgressState) {
        prefs.edit().putString(KEY_STATE, state.toJson()).apply()
    }

    companion object {
        private const val KEY_STATE = "player_progress_json"
    }
}
