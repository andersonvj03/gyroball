package com.andersonvj.gyroball.core.maze

/** Grid cell coordinate. */
data class Cell(val col: Int, val row: Int)

/** Cardinal directions with their wall bit and grid offsets. */
enum class Dir(val bit: Int, val dc: Int, val dr: Int) {
    N(1, 0, -1), E(2, 1, 0), S(4, 0, 1), W(8, -1, 0);

    val opposite: Dir
        get() = when (this) {
            N -> S
            E -> W
            S -> N
            W -> E
        }
}

/**
 * Rectangular maze. Each cell stores a wall bitmask (N=1, E=2, S=4, W=8).
 * Invariant: walls are symmetric between neighbours and the outer border is always closed.
 */
class Maze(val cols: Int, val rows: Int) {
    private val walls = IntArray(cols * rows) { ALL }

    fun index(col: Int, row: Int) = row * cols + col
    fun inBounds(col: Int, row: Int) = col in 0 until cols && row in 0 until rows

    fun hasWall(col: Int, row: Int, dir: Dir): Boolean = walls[index(col, row)] and dir.bit != 0

    /** Removes the wall between (col,row) and its neighbour in [dir]. */
    fun carve(col: Int, row: Int, dir: Dir) {
        val nc = col + dir.dc
        val nr = row + dir.dr
        require(inBounds(nc, nr)) { "Cannot carve the outer border" }
        walls[index(col, row)] = walls[index(col, row)] and dir.bit.inv()
        walls[index(nc, nr)] = walls[index(nc, nr)] and dir.opposite.bit.inv()
    }

    /** Number of open sides of a cell (1 = dead end). */
    fun openings(col: Int, row: Int): Int = 4 - Integer.bitCount(walls[index(col, row)])

    /**
     * Breadth-first distances (in steps) from [from] to every cell; unreachable or blocked cells are -1.
     * [blocked] cells cannot be entered.
     */
    fun distancesFrom(from: Cell, blocked: Set<Cell> = emptySet()): IntArray {
        val dist = IntArray(cols * rows) { -1 }
        val queue = IntArray(cols * rows)
        var head = 0
        var tail = 0
        dist[index(from.col, from.row)] = 0
        queue[tail++] = index(from.col, from.row)
        while (head < tail) {
            val cur = queue[head++]
            val c = cur % cols
            val r = cur / cols
            for (d in Dir.entries) {
                if (hasWall(c, r, d)) continue
                val nc = c + d.dc
                val nr = r + d.dr
                val ni = index(nc, nr)
                if (dist[ni] != -1 || Cell(nc, nr) in blocked) continue
                dist[ni] = dist[cur] + 1
                queue[tail++] = ni
            }
        }
        return dist
    }

    /** Shortest path from [from] to [to] (inclusive), or empty list if unreachable. */
    fun shortestPath(from: Cell, to: Cell, blocked: Set<Cell> = emptySet()): List<Cell> {
        val dist = distancesFrom(from, blocked)
        if (dist[index(to.col, to.row)] < 0) return emptyList()
        val path = ArrayList<Cell>()
        var cur = to
        path += cur
        while (cur != from) {
            val d = dist[index(cur.col, cur.row)]
            cur = Dir.entries.first { dir ->
                !hasWall(cur.col, cur.row, dir) &&
                    dist[index(cur.col + dir.dc, cur.row + dir.dr)] == d - 1
            }.let { Cell(cur.col + it.dc, cur.row + it.dr) }
            path += cur
        }
        path.reverse()
        return path
    }

    /** Stable fingerprint of the wall layout (used by determinism tests). */
    fun fingerprint(): Long = walls.fold(1125899906842597L) { h, w -> 31 * h + w }

    companion object {
        const val ALL = 15
    }
}
