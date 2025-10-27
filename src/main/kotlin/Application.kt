import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory
import java.io.File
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

@Command(
    name = "generate"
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
        if (width <= 0 || height <= 0){
            println("ОШИБКА: размеры лабиринта не должны быть 0 или отрицательными")
            return
        }
        val maze = when (algorithm) {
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
    name = "solve"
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

        val startPoint = start

        val endPoint = end

        val path = when (algorithm.lowercase()) {
            "dijkstra" -> DijkstraSolver().solve(maze, startPoint, endPoint)
            "astar" -> AStarSolver().solve(maze, startPoint, endPoint)
            else -> {
                println("ОШИБКА: неправильный алгоритм. Ожидается 'dijkstra' или 'astar'")
                return
            }
        }
        outputMazePath(maze, path, startPoint, endPoint, output)
    }
}

fun main(args: Array<String>) {
    CommandLine(Application()).execute(*args)
}
