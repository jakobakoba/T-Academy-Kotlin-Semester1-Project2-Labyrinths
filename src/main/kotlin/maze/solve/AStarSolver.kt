package maze.solve

import maze.dto.Maze
import maze.dto.Path
import maze.dto.Point


class AStarSolver : Solver {
    override fun solve(maze: Maze, start: Point, end: Point): Path? {
        return Path(listOf(Point(0, 0)))
    }
}
