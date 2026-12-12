private enum class Direction(val dx: Int, val dy: Int) {
	Right(1, 0),
	Down(0, 1),
	Left(-1, 0),
	Up(0, -1);
}

fun main() {
	data class Point(val x: Int, val y: Int) {
		var c: Char = '#'
		var distance = -1
		constructor(x: Int, y: Int, c: Char) : this(x, y) { this.c = c }
		override fun toString(): String = "($x,$y)"
		fun move(direction: Direction) = Point(x + direction.dx, y + direction.dy)
		fun move(direction: Direction, map: Array<Array<Point>>) = map[y + direction.dy][x + direction.dx]
	}

	data class State(val points: List<Point>) {
		var insCount = 0
		override fun toString(): String = "$points,$insCount"
		operator fun get(pointIndex: Int) = points[pointIndex]
		fun distance() = points.sumOf { it.distance }

		fun move(direction: Direction, map: Array<Array<Point>>) = State(points.map {
			val p = it.move(direction, map)
			if (p.c == '#') it else p
		})
	}

	fun parse(input: List<String>): List<List<String>> {
		val grids = mutableListOf<List<String>>()
		var grid = mutableListOf<String>()
		for (line in input) {
			if (line == "") {
				grids.add(grid)
				grid = mutableListOf()
				continue
			}
			grid.add(line)
		}
		grids.add(grid)
		return grids
	}

	fun findRobots(grid: List<String>): List<Point> {
		val robots = mutableListOf<Point>()
		for ((y, row) in grid.withIndex()) {
			for ((x, c) in row.withIndex()) {
				if (c == '@') robots.add(Point(x, y))
			}
		}
		return robots
	}

	fun minNumberOfInstructions(start: Point, grid: List<String>): Int {
		val queue = mutableListOf(start)
		val distances = Array(grid.size) { IntArray(grid[0].length) { -1 } }
		distances[start.y][start.x] = 0
		while (queue.isNotEmpty()) {
			val p = queue.removeFirst()
			if (grid[p.y][p.x] == 'S') return distances[p.y][p.x]
			val neighbours = Direction.entries.map { p.move(it) }.filter {
				distances[it.y][it.x] == -1 && grid[it.y][it.x] != '#'
			}
			for (next in neighbours) {
				distances[next.y][next.x] = distances[p.y][p.x] + 1
				queue.add(next)
			}
		}
		error("Shelter not found for robot: $start")
	}

	fun findObjects(type: Char, map: Array<Array<Point>>): List<Point> {
		val objects = mutableListOf<Point>()
		for (row in map) {
			for (p in row) {
				if (p.c == type) objects.add(p)
			}
		}
		return objects
	}

	fun countDistances(start: Point, map: Array<Array<Point>>) {
		val queue = mutableListOf(start)
		start.distance = 0
		while (queue.isNotEmpty()) {
			val p = queue.removeFirst()
			val neighbours = Direction.entries.map { p.move(it, map) }.filter {
				it.distance == -1 && it.c != '#'
			}
			for (next in neighbours) {
				next.distance = p.distance + 1
				queue.add(next)
			}
		}
	}

	fun distChange(s1: State, s2: State): List<Int> {
		return s1.points.withIndex().map { (i, p1) -> s2[i].distance - p1.distance }
	}

	fun minBroadcastInstructions(map: Array<Array<Point>>): Int {
		val robots = findObjects('@', map)
		val shelters = findObjects('S', map)
		val start = State(robots)
		val end = State(shelters)
		val visited = mutableSetOf(start)
		val queue = mutableListOf(start)
		var minDist = start.distance()
		while (queue.isNotEmpty()) {
			val curr = queue.removeFirst()
			val dist = curr.distance()
			if (dist < minDist) minDist = dist
			if (curr == end) return curr.insCount
			val neighbors = Direction.entries.map { curr.move(it, map) }
				.filter { it !in visited }
				.filter { nb -> !distChange(curr, nb).all { it > 0 } }
				// Main trick: Discarding states with too large distances (20 chosen experimentally)
				.filter { it.distance() < minDist + 20 }
			for (next in neighbors) {
				next.insCount = curr.insCount + 1
				visited.add(next)
				queue.add(next)
			}
		}
		error("Solution not found")
	}

	fun part1(input: List<String>): Long {
		val grids = parse(input)
		var result = 1L
		for (grid in grids) {
			val robots = findRobots(grid)
			val sum = robots.sumOf { minNumberOfInstructions(it, grid) }
			result *= sum
		}
		return result
	}

	fun part2(input: List<String>): Long {
		val grids = parse(input)
		var result = 1L
		for (grid in grids) {
			val map = Array(grid.size) { y -> Array(grid[y].length) { x -> Point(x, y, grid[y][x]) } }
			val shelters = findObjects('S', map)
			for (shelter in shelters) countDistances(shelter, map)
			result *= minBroadcastInstructions(map)
		}
		return result
	}

	val testInput = readInput("Day10_test")
	check(part1(testInput) == 28L * 36 * 48) // 48384
	check(part2(testInput) == 21L * 16 * 34) // 11424

	val input = readInput("Day10")
	part1(input).println() // 47448391680
	part2(input).println() // 872606600
}
