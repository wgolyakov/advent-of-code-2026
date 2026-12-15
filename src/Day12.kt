private enum class Dir(val dx: Int, val dy: Int) {
	Right(1, 0),
	Down(0, 1),
	Left(-1, 0),
	Up(0, -1);

	fun back() = when(this) {
		Right -> Left
		Down -> Up
		Left -> Right
		Up -> Down
	}
}

fun main() {
	data class Point(val x: Int, val y: Int) {
		override fun toString(): String = "($x,$y)"
		fun move(to: Dir) = Point(x + to.dx, y + to.dy)
	}

	data class RPoint(val x: Int, val y: Int, val dir: Dir) {
		override fun toString(): String = "($x,$y,$dir)"
		fun move(to: Dir) = if (to == dir) RPoint(x + to.dx, y + to.dy, to.back()) else RPoint(x, y, to)
	}

	data class RDir(val dir: Dir, val door: Int) {
		override fun toString(): String = "[$dir,$door]"
	}

	fun parse(input: List<String>): Pair<Map<Char, List<String>>, Map<Char, List<String>>> {
		val recursiveMap = mutableMapOf<Char, List<String>>()
		val mundaneMap = mutableMapOf<Char, List<String>>()
		var grid = mutableListOf<String>()
		var room = 'T'
		for (line in input + "") {
			if (line.startsWith("Room")) {
				room = line[6]
			} else if (line == "") {
				if (grid.isNotEmpty()) {
					if (room in recursiveMap) mundaneMap[room] = grid else recursiveMap[room] = grid
					grid = mutableListOf()
				}
			} else {
				grid.add(line)
			}
		}
		return recursiveMap to mundaneMap
	}

	fun point(dir: Dir, grid: List<String>): Point {
		val yc = grid.size / 2
		val xc = grid[yc].length / 2
		return Point(xc + xc * dir.dx, yc + yc * dir.dy)
	}

	fun measureGridDistances(from: Dir, grid: List<String>, dirDistances: MutableMap<Pair<Dir, Dir>, Long>) {
		val start = point(from, grid)
		val queue = mutableListOf(start)
		val distances = Array(grid.size) { y -> IntArray(grid[y].length) { -1 } }
		distances[start.y][start.x] = 0
		while (queue.isNotEmpty()) {
			val p = queue.removeFirst()
			val neighbors = Dir.entries.map { p.move(it) }.filter {
				it.y >= 0 && it.y <= grid.lastIndex &&
				it.x >= 0 && it.x <= grid[it.y].lastIndex &&
				grid[it.y][it.x] != '#' &&
				distances[it.y][it.x] == -1
			}
			for (next in neighbors) {
				distances[next.y][next.x] = distances[p.y][p.x] + 1
				queue.add(next)
			}
		}
		for (to in Dir.entries) {
			val toPoint = point(to, grid)
			dirDistances[from to to] = distances[toPoint.y][toPoint.x].toLong()
		}
	}

	fun measureMundaneDistances(mundaneMap: Map<Char, List<String>>): Map<Char, Map<Pair<Dir, Dir>, Long>> {
		val mundaneDistances = mutableMapOf<Char, Map<Pair<Dir, Dir>, Long>>()
		for ((room, grid) in mundaneMap) {
			val dirDistances = mutableMapOf<Pair<Dir, Dir>, Long>()
			for (from in Dir.entries) measureGridDistances(from, grid, dirDistances)
			mundaneDistances[room] = dirDistances
		}
		return mundaneDistances
	}

	fun rPoint(rDir: RDir, map: List<String>): RPoint {
		val yc = map.size / 2
		val xc = map[yc].length / 2
		return if (rDir.dir.dy == 0) {
			RPoint(xc + xc * rDir.dir.dx, rDir.door, rDir.dir)
		} else {
			RPoint(rDir.door, yc + yc * rDir.dir.dy, rDir.dir)
		}
	}

	fun measureMapDistancesAll(from: RDir, map: List<String>, rDistances: MutableMap<Pair<RDir, RDir>, Int>,
							   mundaneDistances: Map<Char, Map<Pair<Dir, Dir>, Long>>) {
		val start = rPoint(from, map)
		val queue = mutableListOf(start)
		val distances = Array(map.size) { y -> Array(map[y].length) { IntArray(Dir.entries.size) { -1 } } }
		distances[start.y][start.x][start.dir.ordinal] = 0
		while (queue.isNotEmpty()) {
			val p = queue.removeFirst()
			val dirDistances = mundaneDistances[map[p.y][p.x]]!!
			val neighbors = Dir.entries.filter { dirDistances[p.dir to it] != -1L }.map { p.move(it) }.filter {
				it.y >= 0 && it.y <= map.lastIndex &&
				it.x >= 0 && it.x <= map[it.y].lastIndex &&
				distances[it.y][it.x][it.dir.ordinal] == -1
			}
			for (next in neighbors) {
				val dist = if (next.x == p.x && next.y == p.y) dirDistances[p.dir to next.dir]!!.toInt() else 1
				distances[next.y][next.x][next.dir.ordinal] = distances[p.y][p.x][p.dir.ordinal] + dist
				queue.add(next)
			}
		}
		for (toDir in Dir.entries) {
			for (toDoor in map.indices) {
				val to = RDir(toDir, toDoor)
				val toPoint = rPoint(to, map)
				rDistances[from to to] = distances[toPoint.y][toPoint.x][toPoint.dir.ordinal]
			}
		}
	}

	fun measureRecursiveDistancesAll(
		recursiveMap: Map<Char, List<String>>,
		mundaneDistances: Map<Char, Map<Pair<Dir, Dir>, Long>>
	): Map<Char, Map<Pair<RDir, RDir>, Int>> {
		val recursiveDistances = mutableMapOf<Char, Map<Pair<RDir, RDir>, Int>>()
		for ((room, map) in recursiveMap) {
			val rDistances = mutableMapOf<Pair<RDir, RDir>, Int>()
			for (fromDir in Dir.entries) {
				for (fromDoor in map.indices) {
					val from = RDir(fromDir, fromDoor)
					measureMapDistancesAll(from, map, rDistances, mundaneDistances)
				}
			}
			recursiveDistances[room] = rDistances
		}
		return recursiveDistances
	}

	fun checkMinDistanceInCenter(fromDir: Dir, toDir: Dir, center: Int, rDistances: Map<Pair<RDir, RDir>, Int>) {
		val minDist = rDistances.filterKeys { (from, to) -> from.dir == fromDir && to.dir == toDir }.filterValues { it != -1 }.minByOrNull { it.value }
		if (minDist != null) {
			val (from, to) = minDist.key
			check(from.door == center)
			check(to.door == center)
		}
	}

	fun checkMinDistancesInCenter(recursiveDistancesAll: Map<Char, Map<Pair<RDir, RDir>, Int>>, center: Int) {
		for ((_, rDistances) in recursiveDistancesAll) {
			checkMinDistanceInCenter(Dir.Left, Dir.Right, center, rDistances)
			checkMinDistanceInCenter(Dir.Left, Dir.Up, center, rDistances)
			checkMinDistanceInCenter(Dir.Left, Dir.Down, center, rDistances)
			checkMinDistanceInCenter(Dir.Up, Dir.Down, center, rDistances)
			checkMinDistanceInCenter(Dir.Up, Dir.Right, center, rDistances)
			checkMinDistanceInCenter(Dir.Down, Dir.Right, center, rDistances)
		}
	}

	fun rPoint(dir: Dir, map: List<String>): RPoint {
		val yc = map.size / 2
		val xc = map[yc].length / 2
		return RPoint(xc + xc * dir.dx, yc + yc * dir.dy, dir)
	}

	fun measureMapDistances(from: Dir, map: List<String>, rDistances: MutableMap<Pair<Dir, Dir>, Long>,
							prevLevelDistances: Map<Char, Map<Pair<Dir, Dir>, Long>>) {
		val start = rPoint(from, map)
		val queue = mutableListOf(start)
		val distances = Array(map.size) { y -> Array(map[y].length) { LongArray(Dir.entries.size) { -1 } } }
		distances[start.y][start.x][start.dir.ordinal] = 0
		while (queue.isNotEmpty()) {
			val p = queue.removeFirst()
			val dirDistances = prevLevelDistances[map[p.y][p.x]]!!
			val neighbors = Dir.entries.filter { dirDistances[p.dir to it] != -1L }.map { p.move(it) }.filter {
				it.y >= 0 && it.y <= map.lastIndex &&
				it.x >= 0 && it.x <= map[it.y].lastIndex &&
				distances[it.y][it.x][it.dir.ordinal] == -1L
			}
			for (next in neighbors) {
				val dist = if (next.x == p.x && next.y == p.y) dirDistances[p.dir to next.dir]!! else 1
				distances[next.y][next.x][next.dir.ordinal] = distances[p.y][p.x][p.dir.ordinal] + dist
				queue.add(next)
			}
		}
		for (to in Dir.entries) {
			val toPoint = rPoint(to, map)
			rDistances[from to to] = distances[toPoint.y][toPoint.x][toPoint.dir.ordinal]
		}
	}

	fun measureRecursiveDistances(
		recursiveMap: Map<Char, List<String>>,
		prevLevelDistances: Map<Char, Map<Pair<Dir, Dir>, Long>>
	): Map<Char, Map<Pair<Dir, Dir>, Long>> {
		val recursiveDistances = mutableMapOf<Char, Map<Pair<Dir, Dir>, Long>>()
		for ((room, map) in recursiveMap) {
			val rDistances = mutableMapOf<Pair<Dir, Dir>, Long>()
			for (from in Dir.entries) measureMapDistances(from, map, rDistances, prevLevelDistances)
			recursiveDistances[room] = rDistances
		}
		return recursiveDistances
	}

	fun part1(input: List<String>): Long {
		val (recursiveMap, mundaneMap) = parse(input)
		val mundaneDistances = measureMundaneDistances(mundaneMap)
		val recursiveDistancesAll = measureRecursiveDistancesAll(recursiveMap, mundaneDistances)
		checkMinDistancesInCenter(recursiveDistancesAll, recursiveMap['T']!!.size / 2)
		var recursiveDistances = mundaneDistances
		repeat(9) {
			recursiveDistances = measureRecursiveDistances(recursiveMap, recursiveDistances)
		}
		return recursiveDistances['T']!![Dir.Left to Dir.Right]!!
	}

	val testInput = readInput("Day12_test")
	println("part1: ${part1(testInput)}")
	check(part1(testInput) == 19472200L)

	val input = readInput("Day12")
	part1(input).println() // 940915655951060
}
