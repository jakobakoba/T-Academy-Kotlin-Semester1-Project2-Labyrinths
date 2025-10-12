package maze.generate

import maze.dto.CellType
import maze.dto.Maze
import maze.dto.Point

class DFSGenerator : Generator {
    override fun generate(width: Int, height: Int): Maze {
        val maze = Maze(Array(height) { Array(width) { CellType.WALL } })
        val stack = mutableListOf<Point>()

        val randomRow = (0 until height).random()
        val randomCol = (0 until width).random()

        stack.add(Point(randomRow, randomCol))
        maze.cells[randomRow][randomCol] = CellType.PATH

        while (stack.isNotEmpty()) {
            val cur = stack.removeLast()

            val neighbors = listOf(
                Pair(1, 0),
                Pair(-1, 0),
                Pair(0, 1),
                Pair(0, -1)
            )

            for ((r, c) in neighbors.shuffled()) {
                val nr = cur.row + r
                val nc = cur.col + c
                if (nr !in 0 until height || nc !in 0 until width || maze.cells[nr][nc] == CellType.PATH) {
                    continue
                }
                maze.cells[nr][nc] = CellType.PATH
                stack.add(Point(nr, nc))
            }
        }
        return maze
    }
}
