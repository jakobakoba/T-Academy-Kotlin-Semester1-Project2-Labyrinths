import kotlin.system.exitProcess
import maze.dto.Point
import picocli.CommandLine

class CoordinateConverter : CommandLine.ITypeConverter<Point> {
    override fun convert(value: String): Point {
        val units = value.split(",")
        if (units.size != 2) {
            println("Invalid point format: '$value', expected format: x,y")
            exitProcess(1)
        }
        val x = units[0].toIntOrNull()
        val y = units[1].toIntOrNull()

        if (x == null || y == null) {
            println("Invalid point format: '$value', expected format: x,y")
            exitProcess(1)
        }

        if (x <= 0 || y <= 0) {
            println("Координаты не должны быть отрицательными!")
            exitProcess(1)
        }

        return Point(x - 1, y - 1)
    }
}
