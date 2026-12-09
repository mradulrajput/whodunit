package com.zerocade.whodunit.data

import android.content.Context
import com.zerocade.whodunit.engine.BedCell
import com.zerocade.whodunit.engine.BedDir
import com.zerocade.whodunit.engine.BedPart
import com.zerocade.whodunit.engine.Clue
import com.zerocade.whodunit.engine.DifficultyTier
import com.zerocade.whodunit.engine.ExplanationStep
import com.zerocade.whodunit.engine.FurnitureType
import com.zerocade.whodunit.engine.PuzzleCase
import org.json.JSONArray

object CaseRepository {
    @Volatile
    private var cachedCases: List<PuzzleCase>? = null

    fun loadAll(context: Context): List<PuzzleCase> {
        cachedCases?.let { return it }
        synchronized(this) {
            cachedCases?.let { return it }
            val jsonStr = context.assets.open("cases_500.json").bufferedReader().use { it.readText() }
            val parsed = parseCasesJson(jsonStr)
            cachedCases = parsed
            return parsed
        }
    }

    fun getCase(context: Context, id: Int): PuzzleCase {
        val all = loadAll(context)
        return all.firstOrNull { it.id == id } ?: all.first()
    }

    fun parseCasesJson(jsonStr: String): List<PuzzleCase> {
        val arr = JSONArray(jsonStr)
        val out = ArrayList<PuzzleCase>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)

            val roomNamesArr = o.getJSONArray("roomNames")
            val roomNames = List(roomNamesArr.length()) { idx -> roomNamesArr.getString(idx) }

            val roomArr = o.getJSONArray("room")
            val room = IntArray(roomArr.length()) { idx -> roomArr.getInt(idx) }

            val objArr = o.getJSONArray("obj")
            val obj = List(objArr.length()) { idx ->
                val key = objArr.getString(idx)
                if (key.isEmpty()) null else FurnitureType.fromKey(key)
            }

            val bedArr = o.getJSONArray("bed")
            val bed = HashMap<Int, BedCell>(bedArr.length())
            for (b in 0 until bedArr.length()) {
                val entry = bedArr.getJSONArray(b)
                val cell = entry.getInt(0)
                val part = if (entry.getInt(1) == 0) BedPart.HEAD else BedPart.FOOT
                val dir = if (entry.getInt(2) == 0) BedDir.H else BedDir.V
                bed[cell] = BedCell(part, dir)
            }

            val peopleArr = o.getJSONArray("people")
            val people = List(peopleArr.length()) { idx -> peopleArr.getString(idx) }

            val solArr = o.getJSONArray("solution")
            val solution = IntArray(solArr.length()) { idx -> solArr.getInt(idx) }

            val cluesArr = o.getJSONArray("clues")
            val clues = List(cluesArr.length()) { idx ->
                val c = cluesArr.getJSONArray(idx)
                val person = c.getInt(0)
                val type = c.getString(1)
                val rawArg = c.get(2)
                if (rawArg is String) {
                    Clue(person = person, type = type, argStr = rawArg)
                } else {
                    Clue(person = person, type = type, argInt = (rawArg as Number).toInt())
                }
            }

            val stepsArr = o.getJSONArray("steps")
            val steps = List(stepsArr.length()) { idx ->
                val st = stepsArr.getJSONObject(idx)
                val outArr = st.getJSONArray("out")
                val ruledOut = List(outArr.length()) { j -> outArr.getInt(j) }
                val snapArr = st.getJSONArray("snap")
                val snap = List(snapArr.length()) { j -> snapArr.getInt(j) }
                ExplanationStep(
                    title = st.getString("title"),
                    text = st.getString("text"),
                    focusPerson = st.getInt("p"),
                    placedCell = st.getInt("cell"),
                    ruledOutCells = ruledOut,
                    posSnapshot = snap
                )
            }

            out.add(
                PuzzleCase(
                    id = o.getInt("id"),
                    seed = o.getLong("seed"),
                    venue = o.getString("venue"),
                    rows = o.getInt("R"),
                    cols = o.getInt("C"),
                    irregular = o.getBoolean("irregular"),
                    tier = DifficultyTier.fromString(o.getString("tier")),
                    score = o.getDouble("score"),
                    roomNames = roomNames,
                    room = room,
                    obj = obj,
                    bed = bed,
                    people = people,
                    victim = o.getInt("victim"),
                    murderer = o.getInt("murderer"),
                    solution = solution,
                    clues = clues,
                    steps = steps
                )
            )
        }
        return out
    }
}
