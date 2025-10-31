import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory
import java.io.File
import maze.dto.CellType
import maze.dto.Maze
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
    name = "maze-app",
    subcommands = [Generate::class, Solve::class],
    description = ["Maze generator and solver CLI application."],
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

@Command(
    name = "generate",
    description = ["Generate a maze with specified algorithm and dimensions."]
)
class Generate : Runnable {
    @Option(names = ["-a", "--algorithm"], required = true)
    private var algorithm = "dfs"

    @Option(names = ["-w", "--width"], required = true)
    private var width = 0

    @Option(names = ["-h", "--height"], required = true)
    private var height = 0

    @Option(names = ["-o", "--output"])
    private var output = "console"

    override fun run() {
        if (width <= 0 || height <= 0) {
            println("ОШИБКА: размеры лабиринта не должны быть 0 или отрицательными")
            return
        }
        val maze = when (algorithm.lowercase()) {
            "dfs" -> {
                DFSGenerator().generate(width, height)
            }

            "prim" -> {
                PrimGenerator().generate(width, height)
            }

            else -> {
                println("ОШИБКА: неправильный алгоритм. Ожидается 'dfs' или 'prim'")
                return
            }
        }
        outputMaze(maze, output)
    }
}

@Command(
    name = "solve",
    description = ["Solve a maze with specified algorithm and points."]
)
class Solve : Runnable {
    @Option(names = ["-a", "--algorithm"], required = true)
    private var algorithm = "astar"

    @Option(names = ["-f", "--file"], required = true)
    private var file = ""

    @Option(names = ["-s", "--start"], required = true, converter = [CoordinateConverter::class])
    private var start = Point(0, 0)

    @Option(names = ["-e", "--end"], required = true, converter = [CoordinateConverter::class])
    private var end = Point(0, 0)

    @Option(names = ["-o", "--output"])
    private var output = "console"

    override fun run() {
        val maze: Maze = try {
            val fileObject = File(file)
            if (!fileObject.exists()) {
                println("Файл '$file' не существует!")
                return
            }
            fileObject.readLines().toMaze()
        } catch (_: Exception) {
            println("Не удалось прочитать файл '$file'")
            return
        }

        if (start == Point(-400, -400)) {
            return
        }

        if (end == Point(-400, -400)) {
            return
        }

        if (start.row !in 0 until maze.cells.size || start.col !in 0 until maze.cells.first().size) {
            println("ОШИБКА: 'start' находится за пределами лабиринта")
            return
        }
        if (maze.cells[start.row][start.col] == CellType.WALL) {
            println("ОШИБКА: 'start' является СТЕНОЙ")
            return
        }

        if (end.row !in 0 until maze.cells.size || end.col !in 0 until maze.cells.first().size) {
            println("ОШИБКА: 'end' находится за пределами лабиринта")
            return
        }
        if (maze.cells[end.row][end.col] == CellType.WALL) {
            println("ОШИБКА: 'end' является СТЕНОЙ")
            return
        }

        val path = when (algorithm.lowercase()) {
            "dijkstra" -> DijkstraSolver().solve(maze, start, end)
            "astar" -> AStarSolver().solve(maze, start, end)
            else -> {
                println("ОШИБКА: неправильный алгоритм. Ожидается 'dijkstra' или 'astar'")
                return
            }
        }
        outputMazePath(maze, path, start, end, output)
    }
}

fun main(args: Array<String>) {
    CommandLine(Application()).execute(*args)
}
