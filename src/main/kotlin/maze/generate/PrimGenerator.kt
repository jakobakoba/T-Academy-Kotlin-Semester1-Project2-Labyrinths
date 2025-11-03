package maze.generate

import maze.dto.CellType
import maze.dto.Maze
import maze.dto.Point

class PrimGenerator : Generator {
    override fun generate(width: Int, height: Int): Maze {
        val maze = Maze(Array(height) { Array(width) { CellType.WALL } })

        val randomRow = (0 until height step 2).toList().random()
        val randomCol = (0 until width step 2).toList().random()
        maze.cells[randomRow][randomCol] = CellType.EMPTY

        val check = mutableListOf<Point>()
        if (randomRow - 2 >= 0) {
            check.add(Point(randomRow - 2, randomCol))
        }
        if (randomRow + 2 < height) {
            check.add(Point(randomRow + 2, randomCol))
        }
        if (randomCol - 2 >= 0) {
            check.add(Point(randomRow, randomCol - 2))
        }
        if (randomCol + 2 < width) {
            check.add(Point(randomRow, randomCol + 2))
        }
        while (check.isNotEmpty()) {
            val index = (0 until check.size).random()
            val cell = check[index]

            val r = cell.row
            val c = cell.col

            maze.cells[r][c] = CellType.EMPTY

            check.removeAt(index)

            val dirs = mutableListOf(
                "up",
                "down",
                "left",
                "right",
            )
            while (dirs.isNotEmpty()) {
                val dirIndex = (0 until dirs.size).random()
                val chosen = dirs[dirIndex]

                when (chosen) {
                    "up" -> {
                        if (r - 2 >= 0 && maze.cells[r - 2][c] == CellType.EMPTY) {
                            maze.cells[r - 1][c] = CellType.EMPTY
                            break
                        }
                    }

                    "down" -> {
                        if (r + 2 < height && maze.cells[r + 2][c] == CellType.EMPTY) {
                            maze.cells[r + 1][c] = CellType.EMPTY
                            break
                        }
                    }

                    "left" -> {
                        if (c - 2 >= 0 && maze.cells[r][c - 2] == CellType.EMPTY) {
                            maze.cells[r][c - 1] = CellType.EMPTY
                            break
                        }
                    }

                    "right" -> {
                        if (c + 2 < width && maze.cells[r][c + 2] == CellType.EMPTY) {
                            maze.cells[r][c + 1] = CellType.EMPTY
                            break
                        }
                    }
                }
                dirs.removeAt(dirIndex)
            }

            if (r - 2 >= 0 && maze.cells[r - 2][c] == CellType.WALL) {
                check.add(Point(r - 2, c))
            }

            if (r + 2 < height && maze.cells[r + 2][c] == CellType.WALL) {
                check.add(Point(r + 2, c))
            }

            if (c - 2 >= 0 && maze.cells[r][c - 2] == CellType.WALL) {
                check.add(Point(r, c - 2))
            }
            if (c + 2 < width && maze.cells[r][c + 2] == CellType.WALL) {
                check.add(Point(r, c + 2))
            }
        }
        return maze
    }
}
