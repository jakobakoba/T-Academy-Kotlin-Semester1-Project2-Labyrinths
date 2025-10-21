import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory
import java.io.File
import maze.dto.CellType
import maze.dto.Maze
import maze.dto.Path
import maze.dto.Point
import maze.generate.DFSGenerator
import maze.generate.PrimGenerator
import maze.solve.AStarSolver
import maze.solve.DijkstraSolver
import org.slf4j.LoggerFactory
import picocli.CommandLine
import picocli.CommandLine.Command
import picocli.CommandLine.Option

@Command(
    name = "Maze",
    subcommands = [Generate::class, Solve::class],
    version = ["1.0"],
    mixinStandardHelpOptions = true,
)
class Application : Runnable {
    override fun run() {
//        val config = loadConfig()
//        LOGGER.info("Config content: $config")

        // ... your logic here
    }

    //    private fun loadConfig(): AppConfig {
//        if (configPath == null) return AppConfig(fontSize)
//
//        return try {
//            YAML_READER.readValue(configPath, AppConfig::class.java)
//        } catch (e: IOException) {
//            throw IOException("Failed to read config file: ${configPath?.absolutePath}", e)
//        }
//    }
//
//    data class AppConfig(
//        val fontSize: Int,
//        val words: List<String>,
//    )
    companion object {
        private val LOGGER = LoggerFactory.getLogger(Application::class.java)
        private val YAML_READER = ObjectMapper(YAMLFactory()).findAndRegisterModules().reader()
    }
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
        File(output).writeText(sb.toString())
    }
}

@Command(
    name = "generate"
)
class Generate : Runnable {
    @Option(names = ["--algorithm"], required = true)
    private var algorithm = "dfs"

    @Option(names = ["--width"], required = true)
    private var width = 0

    @Option(names = ["--height"], required = true)
    private var height = 0

    @Option(names = ["--output"])
    private var output = "console"

    override fun run() {
        val maze = when (algorithm) {
            "dfs" -> {
                DFSGenerator().generate(width, height)
            }

            "prim" -> {
                PrimGenerator().generate(width, height)
            }

            else -> {
                error("incorrect algorithm")
            }
        }
        outputMaze(maze, output)
    }
}

private fun List<String>.toMaze(): Maze {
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

@Command(
    name = "solve"
)
class Solve : Runnable {
    @Option(names = ["--algorithm"], required = true)
    private var algorithm = "astar"

    @Option(names = ["--file"], required = true)
    private var file = ""

    @Option(names = ["--start"], required = true)
    private var start = ""

    @Option(names = ["--end"], required = true)
    private var end = ""

    @Option(names = ["--output"])
    private var output = "console"

    override fun run() {
        val maze: Maze = File(file).readLines().toMaze()
        val startPoint = start.toPoint()
        val endPoint = end.toPoint()
        val path = if (algorithm == "dijkstra") {
            DijkstraSolver().solve(maze, startPoint, endPoint)
        } else {
            AStarSolver().solve(maze, startPoint, endPoint)
        }
        outputMazePath(maze, path, startPoint, endPoint, output)
    }
}

private fun String.toPoint(): Point {
    val (a, b) = this.split(",").map { it.toInt() }
    return Point(a - 1, b - 1)
}

fun main(args: Array<String>) {
    CommandLine(Application()).execute(*args)
}
