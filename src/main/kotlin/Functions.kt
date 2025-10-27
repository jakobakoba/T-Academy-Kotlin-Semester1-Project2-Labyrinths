import java.io.File
import maze.dto.CellType
import maze.dto.Maze
import maze.dto.Path
import maze.dto.Point

fun List<String>.toMaze(): Maze {
    val inner = this.subList(1, this.size - 1).map { it.substring(1, it.length - 1) }
    val height = inner.size
    val width = inner[0].length

    val maze = Maze(Array(height) { Array(width) { CellType.WALL } })

    for (i in 0 until height) {
        for (j in 0 until width) {
            maze.cells[i][j] = when (inner[i][j]) {
                '#' -> CellType.WALL
                else -> CellType.EMPTY
            }
        }
    }
    return maze
}

fun outputMaze(maze: Maze, output: String = "console") {
    val n = maze.cells.size
    val m = maze.cells[0].size

    val sb = StringBuilder()
    repeat(m + 2) { sb.append("#") }
    sb.append("\n")

    for (i in 0 until n) {
        sb.append("#")
        for (j in 0 until m) {
            if (maze.cells[i][j] == CellType.EMPTY) {
                sb.append(" ")
            } else {
                sb.append("#")
            }
        }
        sb.append("#\n")
    }
    repeat(m + 2) {
        sb.append("#")
    }
    sb.append("\n")

    if (output == "console") {
        print(sb.toString())
    } else {
        if (!output.endsWith(".txt")) {
            println("ОШИБКА: Не удалось записать файл, ожидается txt файл.")
            return
        }
        File(output).writeText(sb.toString())
    }
}

fun outputMazePath(maze: Maze, path: Path?, start: Point, end: Point, output: String = "console") {
    val n = maze.cells.size
    val m = maze.cells[0].size

    val pathPoints = path?.points?.toSet() ?: emptySet()

    val sb = StringBuilder()
    repeat(m + 2) { sb.append("#") }
    sb.append("\n")

    for (i in 0 until n) {
        sb.append("#")
        for (j in 0 until m) {
            val point = Point(i, j)
            sb.append(
                when {
                    point == start -> "0"
                    point == end -> "X"
                    point in pathPoints -> "."
                    maze.cells[i][j] == CellType.EMPTY -> " "
                    else -> "#"
                }
            )
        }
        sb.append("#\n")
    }
    repeat(m + 2) {
        sb.append("#")
    }
    sb.append("\n")

    if (output == "console") {
        print(sb.toString())
    } else {
        if (!output.endsWith(".txt")) {
            println("ОШИБКА: Не удалось записать файл, ожидается txt файл.")
            return
        }
        File(output).writeText(sb.toString())
    }
}
