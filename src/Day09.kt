import Day09.Direction.Down
import Day09.Direction.Left
import Day09.Direction.Right
import Day09.Direction.Up
import kotlin.text.StringBuilder
import kotlin.text.set

class Day09 {
	private enum class Direction(val dx: Int, val dy: Int) {
		Right(1, 0),
		Down(0, 1),
		Left(-1, 0),
		Up(0, -1);
	}

	private data class Point(val x: Int, val y: Int) {
		override fun toString(): String = "($x,$y)"
		fun move(direction: Direction) = Point(x + direction.dx, y + direction.dy)
	}

	private class EmptySpace {
		val points = mutableListOf<Point>()
		val variants = mutableListOf<String>()
		var currentVariant = -1
		override fun toString(): String = points.firstOrNull()?.toString() ?: "()"

		fun reset() {
			currentVariant = -1
		}

		fun hasNextVariant(): Boolean {
			return currentVariant < variants.lastIndex
		}

		fun applyNextVariant(grid: List<StringBuilder>) {
			currentVariant++
			val variant = variants[currentVariant]
			for ((i, p) in points.withIndex()) grid[p.y][p.x] = variant[i]
		}

		fun addVariant(grid: List<StringBuilder>) {
			val variant = StringBuilder(".".repeat(points.size))
			for ((i, p) in points.withIndex()) variant[i] = grid[p.y][p.x]
			variants.add(variant.toString())
		}

		fun clear(grid: List<StringBuilder>) {
			for ((x, y) in points) grid[y][x] = '.'
		}
	}

	private fun deduceShapes(grid: List<StringBuilder>) {
		val yMax = grid.lastIndex
		val xMax = grid[0].lastIndex
		do {
			var changed = false
			for ((y, row) in grid.withIndex()) {
				for ((x, c) in row.withIndex()) {
					if (c != '.') continue
					val canUp = y > 0 && grid[y - 1][x] in setOf('.', '|', 'F', '7')
					val canDown = y < yMax && grid[y + 1][x] in setOf('.', '|', 'L', 'J')
					val canLeft = x > 0 && grid[y][x - 1] in setOf('.', '-', 'F', 'L')
					val canRight = x < xMax && grid[y][x + 1] in setOf('.', '-', '7', 'J')
					val up = canUp && grid[y - 1][x] != '.'
					val down = canDown && grid[y + 1][x] != '.'
					val left = canLeft && grid[y][x - 1] != '.'
					val right = canRight && grid[y][x + 1] != '.'
					val r = if ((up && down) || (canUp && canDown && !canLeft && !canRight)) '|'
					else if ((left && right) || (!canUp && !canDown && canLeft && canRight)) '-'
					else if ((down && right) || (!canUp && canDown && !canLeft && canRight)) 'F'
					else if ((down && left) || (!canUp && canDown && canLeft && !canRight)) '7'
					else if ((up && right) || (canUp && !canDown && !canLeft && canRight)) 'L'
					else if ((up && left) || (canUp && !canDown && canLeft && !canRight)) 'J'
					else '.'
					if (r != '.') {
						grid[y][x] = r
						changed = true
					}
				}
			}
		} while (changed)
	}

	private fun evalPrintTime(grid: List<StringBuilder>): Long {
		var time = 0L
		for ((y, row) in grid.withIndex()) {
			for ((x, c) in row.withIndex()) {
				if (c == '.' || c == '#') continue
				val t = when (c) {
					'|' -> 2
					'-' -> 3
					'F' -> 5
					'7' -> 7
					'L' -> 11
					'J' -> 13
					else -> error("Unknown trace: $c")
				}
				val positionFactor = 1 + y + x * 1000
				time += t * positionFactor
			}
		}
		return time
	}

	private fun countGoodTiles(grid: List<StringBuilder>) = grid.sumOf { row -> row.count { it != '#' } }

	private fun choosePrevDirection(trace: Char): Direction {
		return when (trace) {
			'|' -> Up
			'-' -> Right
			'F' -> Up
			'7' -> Right
			'L' -> Left
			'J' -> Down
			else -> error("Unknown trace: $trace")
		}
	}

	private fun determineDirection(prevDirection: Direction, trace: Char): Direction {
		return when (trace) {
			'|' -> prevDirection
			'-' -> prevDirection
			'F' -> if (prevDirection == Up) Right else Down
			'7' -> if (prevDirection == Right) Down else Left
			'L' -> if (prevDirection == Left) Up else Right
			'J' -> if (prevDirection == Down) Left else Up
			else -> error("Unknown trace: $trace")
		}
	}

	private fun canMoveTo(dir: Direction, p: Point, grid: List<StringBuilder>): Boolean {
		if (p.y < 0 || p.y >= grid.size) return false
		if (p.x < 0 || p.x >= grid[p.y].length) return false
		val c = grid[p.y][p.x]
		return when (c) {
			'.' -> false
			'|' -> dir == Up || dir == Down
			'-' -> dir == Left || dir == Right
			'F' -> dir == Up || dir == Left
			'7' -> dir == Up || dir == Right
			'L' -> dir == Down || dir == Left
			'J' -> dir == Down || dir == Right
			else -> false
		}
	}

	private fun nextTrace(trace: Char): Char {
		return when (trace) {
			'.' -> '|'
			'|' -> '-'
			'-' -> 'F'
			'F' -> '7'
			'7' -> 'L'
			'L' -> 'J'
			'J' -> '.'
			else -> error("Unknown trace: $trace")
		}
	}

	private fun fitTraces(c: Char, dir: Direction, r: Char): Boolean {
		return when (dir) {
			Right -> when (c) {
				'|', '7', 'J', '#' -> r in listOf('.', '|', 'F', 'L', '#')
				'-', 'F', 'L' -> r in listOf('.', '-', '7', 'J')
				'.' -> true
				else -> error("Unknown trace: $c")
			}
			Down -> when (c) {
				'|', 'F', '7' -> r in listOf('.', '|', 'L', 'J')
				'-', 'L', 'J', '#' -> r in listOf('.', '-', 'F', '7', '#')
				'.' -> true
				else -> error("Unknown trace: $c")
			}
			Left -> when (c) {
				'|', 'F', 'L', '#' -> r in listOf('.', '|', '7', 'J', '#')
				'-', '7', 'J' -> r in listOf('.', '-', 'F', 'L')
				'.' -> true
				else -> error("Unknown trace: $c")
			}
			Up -> when (c) {
				'|', 'L', 'J' -> r in listOf('.', '|', 'F', '7')
				'-', 'F', '7', '#' -> r in listOf('.', '-', 'L', 'J', '#')
				'.' -> true
				else -> error("Unknown trace: $c")
			}
		}
	}

	private fun fit(c: Char, p: Point, grid: List<StringBuilder>): Boolean {
		for (dir in Direction.entries) {
			val n = p.move(dir)
			val r = if (n.y >= 0 && n.y <= grid.lastIndex && n.x >= 0 && n.x <= grid[n.y].lastIndex)
				grid[n.y][n.x] else '#'
			if (!fitTraces(c, dir, r)) return false
		}
		return true
	}

	private fun fillEmptySpace(emptySpace: EmptySpace, grid: List<StringBuilder>): Boolean {
		val points = emptySpace.points
		var i = 0
		while (i < points.size) {
			val p = points[i]
			val c = nextTrace(grid[p.y][p.x])
			grid[p.y][p.x] = c
			if (c == '.') {
				i--
				if (i < 0) return false
			} else if (fit(c, p, grid)) {
				i++
			}
		}
		return true
	}

	private fun changeEmptySpace(emptySpace: EmptySpace, grid: List<StringBuilder>): Boolean {
		val points = emptySpace.points
		var i = points.lastIndex
		while (i >= 0) {
			val p = points[i]
			val c = nextTrace(grid[p.y][p.x])
			grid[p.y][p.x] = c
			if (c == '.') {
				i--
			} else if (fit(c, p, grid))  {
				i++
				if (i > points.lastIndex) return true
			}
		}
		return false
	}

	private fun generateEmptySpaceVariants(emptySpace: EmptySpace, grid: List<StringBuilder>, maxLoopSize: Int) {
		if (!fillEmptySpace(emptySpace, grid)) error("Can't fill empty space: $emptySpace")
		if (!hasLoop(emptySpace, grid, maxLoopSize)) emptySpace.addVariant(grid)
		while (changeEmptySpace(emptySpace, grid)) {
			if (!hasLoop(emptySpace, grid, maxLoopSize)) emptySpace.addVariant(grid)
		}
		emptySpace.clear(grid)
	}

	private fun createEmptySpace(p: Point, grid: List<StringBuilder>): EmptySpace {
		val emptySpace = EmptySpace()
		val start = Point(p.x, p.y)
		val queue = mutableListOf(start)
		val visited = mutableSetOf(start)
		while (queue.isNotEmpty()) {
			val curr = queue.removeFirst()
			emptySpace.points.add(curr)
			val neighbours = Direction.entries.map { curr.move(it) }.filter {
				it !in visited &&
				it.y >= 0 && it.y <= grid.lastIndex &&
				it.x >= 0 && it.x <= grid[it.y].lastIndex &&
				grid[it.y][it.x] == '.'
			}
			for (next in neighbours) {
				visited.add(next)
				queue.add(next)
			}
		}
		return emptySpace
	}

	private fun hasLoop(emptySpace: EmptySpace, grid: List<StringBuilder>, maxLoopSize: Int): Boolean {
		val checked = mutableSetOf<Point>()
		for (start in emptySpace.points) {
			if (start in checked) continue
			var p = start
			var direction = choosePrevDirection(grid[start.y][start.x])
			var len = 1
			while (true) {
				checked.add(p)
				direction = determineDirection(direction, grid[p.y][p.x])
				p = p.move(direction)
				if (!canMoveTo(direction, p, grid)) break
				if (p == start) return len < maxLoopSize
				len++
			}
		}
		return false
	}

	private fun createEmptySpaces(grid: List<StringBuilder>, maxLoopSize: Int): Map<Point, EmptySpace> {
		val emptySpaces = mutableMapOf<Point, EmptySpace>()
		for ((y, row) in grid.withIndex()) {
			for ((x, c) in row.withIndex()) {
				if (c != '.') continue
				val p = Point(x, y)
				if (p in emptySpaces) continue
				val emptySpace = createEmptySpace(p, grid)
				for (p in emptySpace.points) emptySpaces[p] = emptySpace
				generateEmptySpaceVariants(emptySpace, grid, maxLoopSize)
				emptySpace.reset()
			}
		}
		return emptySpaces
	}

	private fun findLoops(grid: List<StringBuilder>): MutableList<MutableSet<Point>> {
		val loops = mutableListOf<MutableSet<Point>>()
		val checked = mutableSetOf<Point>()
		for ((y, row) in grid.withIndex()) {
			for ((x, c) in row.withIndex()) {
				if (c == '#') continue
				val start = Point(x, y)
				if (start in checked) continue
				val loop = mutableSetOf<Point>()
				var p = start
				var direction = choosePrevDirection(c)
				do {
					checked.add(p)
					loop.add(p)
					direction = determineDirection(direction, grid[p.y][p.x])
					p = p.move(direction)
					if (!canMoveTo(direction, p, grid)) error("Not loop: $p")
				} while (p != start)
				loops.add(loop)
			}
		}
		return loops
	}

	// 0 - 1    0   1
	//       => |   |
	// 2 - 3    2   3
	private fun tryConnectLoopsHor(ps: Array<Point>, cs: List<Char>, grid: List<StringBuilder>): Boolean {
		val rs = CharArray(4)
		rs[0] = when (cs[0]) {
			'-' -> '7'
			'L' -> '|'
			'J' -> return false
			else -> error("Wrong trace")
		}
		rs[1] = when (cs[1]) {
			'-' -> 'F'
			'L' -> return false
			'J' -> '|'
			else -> error("Wrong trace")
		}
		rs[2] = when (cs[2]) {
			'-' -> 'J'
			'F' -> '|'
			'7' -> return false
			else -> error("Wrong trace")
		}
		rs[3] = when (cs[3]) {
			'-' -> 'L'
			'F' -> return false
			'7' -> '|'
			else -> error("Wrong trace")
		}
		for ((i, r) in rs.withIndex()) grid[ps[i].y][ps[i].x] = r
		return true
	}

	// 0   1    0 - 1
	// |   | =>
	// 2   3    2 - 3
	private fun tryConnectLoopsVer(ps: Array<Point>, cs: List<Char>, grid: List<StringBuilder>): Boolean {
		val rs = CharArray(4)
		rs[0] = when (cs[0]) {
			'|' -> 'L'
			'7' -> '-'
			'J' -> return false
			else -> error("Wrong trace")
		}
		rs[1] = when (cs[1]) {
			'|' -> 'J'
			'F' -> '-'
			'L' -> return false
			else -> error("Wrong trace")
		}
		rs[2] = when (cs[2]) {
			'|' -> 'F'
			'7' -> return false
			'J' -> '-'
			else -> error("Wrong trace")
		}
		rs[3] = when (cs[3]) {
			'|' -> '7'
			'F' -> return false
			'L' -> '-'
			else -> error("Wrong trace")
		}
		for ((i, r) in rs.withIndex()) grid[ps[i].y][ps[i].x] = r
		return true
	}

	private fun tryConnectLoops(grid: List<StringBuilder>, emptySpaces: Map<Point, EmptySpace>): Boolean {
		val loops = findLoops(grid)
		if (loops.size <= 1) return true
		val loopsMap = mutableMapOf<Point, MutableSet<Point>>()
		for (loop in loops) {
			for (p in loop) loopsMap[p] = loop
		}
		for (y in 0 .. grid.size - 2) {
			for (x in 0 .. grid[y].length - 2) {
				// 0 1
				// 2 3
				val ps = arrayOf(
					Point(x, y),
					Point(x + 1, y),
					Point(x, y + 1),
					Point(x + 1, y + 1)
				)
				if (ps.any { it !in emptySpaces }) continue
				val cs = ps.map { grid[it.y][it.x] }
				if (cs.any { it == '#' }) continue
				val ls = ps.map { loopsMap[it]!! }
				if (ls[0] === ls[1] && ls[2] === ls[3] && ls[0] !== ls[2]) {
					if (tryConnectLoopsHor(ps, cs, grid)) {
						ls[0].addAll(ls[2])
						for (p in ls[2]) loopsMap[p] = ls[0]
						loops.remove(ls[2])
						if (loops.size <= 1) return true
					}
				} else if (ls[0] === ls[2] && ls[1] === ls[3] && ls[0] !== ls[1]) {
					if (tryConnectLoopsVer(ps, cs, grid)) {
						ls[0].addAll(ls[1])
						for (p in ls[1]) loopsMap[p] = ls[0]
						loops.remove(ls[1])
						if (loops.size <= 1) return true
					}
				}
			}
		}
		return loops.size <= 1
	}

	private fun repairAllTraces(grid: List<StringBuilder>) {
		val maxLoopSize = countGoodTiles(grid)
		val emptySpaces = createEmptySpaces(grid, maxLoopSize)
		for (emptySpace in emptySpaces.values.toSet()) {
			if (emptySpace.hasNextVariant()) emptySpace.applyNextVariant(grid) else
				error("No good variant for empty space: $emptySpace")
		}
		val connected = tryConnectLoops(grid, emptySpaces)
		if (!connected) error("Can't connect loops")
	}

	fun part1(input: List<String>): Long {
		val grid = input.map { StringBuilder(it) }
		deduceShapes(grid)
		return evalPrintTime(grid)
	}

	fun part2(input: List<String>): Long {
		val grid = input.map { StringBuilder(it) }
		deduceShapes(grid)
		repairAllTraces(grid)
		return evalPrintTime(grid)
	}
}

fun main() {
	val testInput = readInput("Day09_test")
	val testInput2 = readInput("Day09_test2")
	val testInput3 = readInput("Day09_test3")
	val testInput4 = readInput("Day09_test4")
	check(Day09().part1(testInput) == 290521L)
	check(Day09().part1(testInput2) == 50104L)
	check(Day09().part1(testInput3) == 1853455L)

	check(Day09().part2(testInput) == 662985L)
	check(Day09().part2(testInput2) == 50104L)
	check(Day09().part2(testInput3) == 2663193L)
	check(Day09().part2(testInput4) == 678490L)

	val input = readInput("Day09")
	Day09().part1(input).println() // 7968858132
	Day09().part2(input).println() // 8735546897
}
