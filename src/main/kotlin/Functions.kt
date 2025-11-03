import java.io.File
import maze.dto.CellType
import maze.dto.Maze
import maze.dto.Path
import maze.dto.Point
import maze.dto.Symbols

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
    repeat(m + 2) { sb.append(Symbols.WALL_SYMBOL) }
    sb.append("\n")

    for (i in 0 until n) {
        sb.append(Symbols.WALL_SYMBOL)
        for (j in 0 until m) {
            if (maze.cells[i][j] == CellType.EMPTY) {
                sb.append(Symbols.EMPTY)
            } else {
                sb.append(Symbols.WALL_SYMBOL)
            }
        }
        sb.append(Symbols.WALL_SYMBOL).append("\n")
    }
    repeat(m + 2) {
        sb.append(Symbols.WALL_SYMBOL)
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
    repeat(m + 2) { sb.append(Symbols.WALL_SYMBOL) }
    sb.append("\n")

    for (i in 0 until n) {
        sb.append(Symbols.WALL_SYMBOL)
        for (j in 0 until m) {
            val point = Point(i, j)
            sb.append(
                when {
                    point == start -> Symbols.START
                    point == end -> Symbols.END
                    point in pathPoints -> Symbols.PATH_SYMBOL
                    maze.cells[i][j] == CellType.EMPTY -> Symbols.EMPTY
                    else -> Symbols.WALL_SYMBOL
                },
            )
        }
        sb.append(Symbols.WALL_SYMBOL).append("\n")
    }
    repeat(m + 2) {
        sb.append(Symbols.WALL_SYMBOL)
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
