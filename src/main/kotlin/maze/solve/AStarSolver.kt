package maze.solve

import java.util.PriorityQueue
import kotlin.math.abs
import maze.dto.CellType
import maze.dto.Maze
import maze.dto.Path
import maze.dto.Point

class AStarSolver : Solver {
    override fun solve(maze: Maze, start: Point, end: Point): Path? {
        val height = maze.cells.size
        val width = maze.cells[0].size

        val distances = Array(height) { IntArray(width) { Int.MAX_VALUE } }
        distances[start.row][start.col] = 0

        val pq = PriorityQueue<Pair<Point, Int>>(compareBy { it.second })
        pq.add(Pair(start, heuristic(start, end)))

        val previous = mutableMapOf<Point, Point?>()
        previous[start] = null

        while (pq.isNotEmpty()) {
            val cur = pq.poll()
            if (cur.first == end) break

            val r = cur.first.row
            val c = cur.first.col
            val directions = listOf(
                Pair(r + 1, c),
                Pair(r - 1, c),
                Pair(r, c + 1),
                Pair(r, c - 1),
            )

            for ((nr, nc) in directions) {
                if (nr !in 0 until height || nc !in 0 until width || maze.cells[nr][nc] == CellType.WALL) {
                    continue
                }
                if (distances[nr][nc] > distances[r][c] + 1) {
                    distances[nr][nc] = distances[r][c] + 1
                    val nextPoint = Point(nr, nc)
                    previous[nextPoint] = cur.first
                    val heuristic = heuristic(nextPoint, end)
                    pq.add(Pair(nextPoint, distances[nr][nc] + heuristic))
                }
            }
        }
        val path = mutableListOf<Point?>()
        var i = previous[end] ?: return null
        while (i != start) {
            path.add(i)
            i = previous[i] ?: return null
        }
        path.reverse()
        return Path(path)
    }
}

private fun heuristic(a: Point, b: Point): Int {
    return abs(a.row - b.row) + abs(a.col - b.col)
}
