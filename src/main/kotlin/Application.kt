import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory
import java.io.File
import maze.dto.CellType
import maze.dto.Maze
import maze.generate.DFSGenerator
import maze.generate.PrimGenerator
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

fun printOrSaveMaze(maze: Maze, output: String = "console") {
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
        printOrSaveMaze(maze, output)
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
//        val paths = if (algorithm == "astar") {
//            AStarSolver().solve(maze, start, end)
//        } else {
//            DijkstraSolver().solve(maze, start, end)
//        }

        printOrSaveMaze(maze, output)
    }
}

fun main(args: Array<String>) {
    CommandLine(Application()).execute(*args)
}
