import java.io.ByteArrayOutputStream
import java.io.PrintStream
import maze.dto.Symbols
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import picocli.CommandLine

class SolveTest {
    private val outContent = ByteArrayOutputStream()

    @BeforeEach
    fun setUp() {
        System.setOut(PrintStream(outContent))
        outContent.reset()
    }

    @Test
    fun `solve command prints error if file does not exist`() {
        val args = arrayOf(
            "solve",
            "--algorithm=astar",
            "--file=aaa.txt",
            "--start=1,1",
            "--end=1,1",
        )
        CommandLine(Application()).execute(*args)
        assertTrue(outContent.toString().contains("не существует!"))
    }

    @Test
    fun `solve command prints error if start coordinate is without comma`() {
        val args = arrayOf(
            "solve",
            "--algorithm=astar",
            "--file=test1MazeDfs.txt",
            "--start=1 1",
            "--end=5,2",
        )
        CommandLine(Application()).execute(*args)
        assertTrue(outContent.toString().contains("Invalid point format: '1 1', expected format: x,y"))
    }

    @Test
    fun `solve command prints error if end coordinate is without comma`() {
        val args = arrayOf(
            "solve",
            "--algorithm=astar",
            "--file=test1MazeDfs.txt",
            "--start=1,1",
            "--end=5 2",
        )
        CommandLine(Application()).execute(*args)
        assertTrue(outContent.toString().contains("Invalid point format: '5 2', expected format: x,y"))
    }

    @Test
    fun `solve command prints error if start position outside of maze`() {
        val args = arrayOf(
            "solve",
            "--algorithm=astar",
            "--file=test1MazeDfs.txt",
            "--start=-1,1",
            "--end=5,2",
        )
        CommandLine(Application()).execute(*args)
        assertTrue(outContent.toString().contains("ОШИБКА: 'start' находится за пределами лабиринта"))
    }

    @Test
    fun `solve command prints error if end position outside of maze`() {
        val args = arrayOf(
            "solve",
            "--algorithm=astar",
            "--file=test1MazeDfs.txt",
            "--start=1,1",
            "--end=-5,2",
        )
        CommandLine(Application()).execute(*args)
        assertTrue(outContent.toString().contains("ОШИБКА: 'end' находится за пределами лабиринта"))
    }

    @Test
    fun `solve command prints error if start position is a WALL`() {
        val args = arrayOf(
            "solve",
            "--algorithm=astar",
            "--file=test1MazeDfs.txt",
            "--start=1,2",
            "--end=5,2",
        )
        CommandLine(Application()).execute(*args)
        assertTrue(outContent.toString().contains("ОШИБКА: 'start' является СТЕНОЙ"))
    }

    @Test
    fun `solve command prints error if end position is a WALL`() {
        val args = arrayOf(
            "solve",
            "--algorithm=astar",
            "--file=test1MazeDfs.txt",
            "--start=1,1",
            "--end=2,2",
        )
        CommandLine(Application()).execute(*args)
        assertTrue(outContent.toString().contains("ОШИБКА: 'end' является СТЕНОЙ"))
    }

    @Test
    fun `solve command prints solution with dijkstra`() {
        val args = arrayOf(
            "solve",
            "--algorithm=dijkstra",
            "--file=test1MazeDfs.txt",
            "--start=1,1",
            "--end=7,7",
        )
        CommandLine(Application()).execute(*args)
        val output = outContent.toString()
        assertTrue(output.contains(Symbols.PATH_SYMBOL))
        assertTrue(output.contains(Symbols.START))
        assertTrue(output.contains(Symbols.END))
    }

    @Test
    fun `solve command prints solution with astar`() {
        val args = arrayOf(
            "solve",
            "--algorithm=astar",
            "--file=test1MazeDfs.txt",
            "--start=1,1",
            "--end=7,7",
        )
        CommandLine(Application()).execute(*args)
        val output = outContent.toString()
        assertTrue(output.contains(Symbols.PATH_SYMBOL))
        assertTrue(output.contains(Symbols.START))
        assertTrue(output.contains(Symbols.END))
    }
}
