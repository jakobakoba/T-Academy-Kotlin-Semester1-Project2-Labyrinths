import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory
import java.io.File
import maze.dto.CellType
import maze.generate.DFSGenerator
import maze.generate.PrimGenerator
import org.slf4j.LoggerFactory
import picocli.CommandLine
import picocli.CommandLine.Command
import picocli.CommandLine.Option

@Command(
    name = "Maze",
    subcommands = [Generate::class],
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

        val sb = StringBuilder()
        repeat(width + 2) {
            sb.append("#")
        }
        sb.append("\n")
        for (i in 0 until maze.cells.size) {
            sb.append("#")
            for (j in 0 until maze.cells[0].size) {
                if (maze.cells[i][j] == CellType.PATH) {
                    sb.append(" ")
                } else {
                    sb.append("#")
                }
            }
            sb.append("#\n")
        }
        repeat(width + 2) {
            sb.append("#")
        }
        sb.append("\n")

        if (output == "console") {
            print(sb.toString())
        } else {
            File(output).writeText(sb.toString())
        }
    }
}

fun main(args: Array<String>) {
    CommandLine(Application()).execute(*args)
}
