import maze.dto.Point
import picocli.CommandLine

class CoordinateConverter : CommandLine.ITypeConverter<Point> {
    override fun convert(value: String): Point {
        val units = value.split(",")
        if (units.size != 2) {
            println("Invalid point format: '$value', expected format: x,y")
            return Point(-400, -400)
        }
        val row = units[0].toIntOrNull()
        val col = units[1].toIntOrNull()

        if (row == null || col == null) {
            println("Invalid point format: '$value', expected format: x,y")
            return Point(-400, -400)
        }
        return Point(row - 1, col - 1)
    }
}
