import java.io.ByteArrayOutputStream
import java.io.PrintStream
import kotlin.io.path.createTempFile
import kotlin.io.path.deleteExisting
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import maze.generate.DFSGenerator
import maze.generate.PrimGenerator
import org.junit.jupiter.api.BeforeEach
import picocli.CommandLine

class GenerateTest {
    private val outContent = ByteArrayOutputStream()

    @BeforeEach
    fun setUp() {
        System.setOut(PrintStream(outContent))
        outContent.reset()
    }

    @Test
    fun `generate command generates maze with correct size`() {
        val maze = DFSGenerator().generate(5, 4)
        assertEquals(4, maze.cells.size)
        assertEquals(5, maze.cells.first().size)
    }

    @Test
    fun `prim generate function generates maze with correct size`() {
        val maze = PrimGenerator().generate(5, 4)
        assertEquals(4, maze.cells.size)
        assertEquals(5, maze.cells.first().size)
    }

    @Test
    fun `generate command prints error with incorrect algorithm parameter`() {
        val args = arrayOf(
            "generate",
            "--algorithm=asd",
            "--width=5",
            "--height=4",
        )
        CommandLine(Application()).execute(*args)
        assertTrue(outContent.toString().contains("ОШИБКА: неправильный алгоритм"))
    }

    @Test
    fun `generate command prints error with incorrect width parameter`() {
        val args = arrayOf(
            "generate",
            "--algorithm=asd",
            "--width=-1",
            "--height=4",
        )
        CommandLine(Application()).execute(*args)
        assertTrue(outContent.toString().contains("ОШИБКА: размеры лабиринта не должны быть 0 или отрицательными"))
    }

    @Test
    fun `generate command prints error with incorrect height parameter`() {
        val args = arrayOf(
            "generate",
            "--algorithm=asd",
            "--width=5",
            "--height=-1",
        )
        CommandLine(Application()).execute(*args)
        assertTrue(outContent.toString().contains("ОШИБКА: размеры лабиринта не должны быть 0 или отрицательными"))
    }

    @Test
    fun `generate command saves maze to file`() {
        val file = createTempFile(prefix = "testing", suffix = ".txt").apply { deleteExisting() }
        val args = arrayOf(
            "generate",
            "--algorithm=dfs",
            "--width=3",
            "--height=3",
            "--output=$file",
        )

        CommandLine(Application()).execute(*args)

        assertTrue(file.exists(), "Файл должен быть создан")
        assertTrue(file.readText().isNotBlank(), "Файл не должен быть пустым")

        file.deleteExisting()
    }

    @Test
    fun `generate command prints error if the file does not exists`() {
        val args = arrayOf(
            "generate",
            "--algorithm=dfs",
            "--width=3",
            "--height=3",
            "--output=asd",
        )
        CommandLine(Application()).execute(*args)

        assertTrue(outContent.toString().contains("ОШИБКА: Не удалось записать файл, ожидается txt файл."))
    }
}
