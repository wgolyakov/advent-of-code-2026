import kotlin.math.sqrt

fun main() {
	data class Point(val x: Int, val y: Int)

	fun parse(input: List<String>): Map<Int, Set<Int>> {
		val manual = mutableMapOf<Int, Set<Int>>()
		for (line in input) {
			val id = line.substringBefore('-').toInt()
			val ids = line.substringAfter('-').split(',').map { it.toInt() }.toMutableSet()
			manual[id] = ids
		}
		return manual
	}

	fun createGraph(manual: Map<Int, Set<Int>>): Map<Int, Set<Int>> {
		val graph = mutableMapOf<Int, MutableSet<Int>>()
		for ((id, ids) in manual) {
			graph.getOrPut(id) { mutableSetOf() }.addAll(ids)
			for (k in ids) graph.getOrPut(k) { mutableSetOf() }.add(id)
		}
		return graph
	}

	fun bfsCorner(corner: Int, cornerIndex: Int, graph: Map<Int, Set<Int>>, distances: Map<Int, IntArray>) {
		val queue = mutableListOf<Int>()
		distances[corner]!![cornerIndex] = 0
		queue.add(corner)
		while (queue.isNotEmpty()) {
			val curr = queue.removeFirst()
			for (next in graph[curr]!!) {
				val nextDist = distances[next]!!
				if (nextDist[cornerIndex] == -1) {
					nextDist[cornerIndex] = distances[curr]!![cornerIndex] + 1
					queue.add(next)
				}
			}
		}
	}

	fun findPoint(id: Int, grid: Array<IntArray>): Point {
		for ((x, col) in grid.withIndex()) {
			for ((y, n) in col.withIndex()) {
				if (n == id) return Point(x, y)
			}
		}
		error("Id $id not found")
	}

	fun fillGrid(graph: Map<Int, Set<Int>>, corner: Int, cornerNeighborIndex: Int): Array<IntArray> {
		val gridSize = sqrt(graph.size.toDouble()).toInt()
		val grid = Array(gridSize) { IntArray(gridSize) }
		var id = corner
		grid[0][0] = id
		val used = mutableSetOf(id)
		id = graph[id]!!.sorted()[cornerNeighborIndex]
		grid[1][0] = id
		used.add(id)
		for (x in 2 until gridSize) {
			id = graph[id]!!.first { it !in used && graph[it]!!.size <= 3 }
			grid[x][0] = id
			used.add(id)
		}
		for (y in 0 .. gridSize - 2) {
			for (x in 0 until gridSize) {
				val curr = grid[x][y]
				val up = graph[curr]!!.first { it !in used }
				grid[x][y + 1] = up
				used.add(up)
			}
		}
		return grid
	}

	fun part1(input: List<String>): Int {
		val manual = parse(input)
		val graph = createGraph(manual)
		val corners = graph.filter { (_, v) -> v.size == 2 }.keys.toList()
		val distances = graph.keys.associateWith { IntArray(4) { -1 } }
		for ((cornerIndex, corner) in corners.withIndex()) bfsCorner(corner, cornerIndex, graph, distances)
		val center = distances.entries.find { (_, dist) -> dist.distinct().size <= 1 } ?: error("Center not found")
		return center.key
	}

	fun part2(input: List<String>, sc: List<String> = listOf("47,30", "29,59", "56,35"), targetId: Int = 2026): String {
		val specific = sc.map { it.split(',').let { (x, y) -> Point(x.toInt(), y.toInt()) } }
		val sMinX = specific.minOf { it.x }
		val sMinY = specific.minOf { it.y }
		val manual = parse(input)
		val graph = createGraph(manual)
		val corners = graph.filter { (_, v) -> v.size == 2 }.keys
		for (corner in corners) {
			for (cornerNeighborIndex in 0 .. 1) {
				val grid = fillGrid(graph, corner, cornerNeighborIndex)
				val p1 = findPoint(1, grid)
				val p2 = findPoint(2, grid)
				val p3 = findPoint(3, grid)
				val minX = listOf(p1.x, p2.x, p3.x).min()
				val minY = listOf(p1.y, p2.y, p3.y).min()
				val dx = sMinX - minX
				val dy = sMinY - minY
				val s1 = Point(p1.x + dx, p1.y + dy)
				val s2 = Point(p2.x + dx, p2.y + dy)
				val s3 = Point(p3.x + dx, p3.y + dy)
				if (s1 == specific[0] && s2 == specific[1] && s3 == specific[2]) {
					val targetPoint = findPoint(targetId, grid)
					return "${targetPoint.x + dx},${targetPoint.y + dy}"
				}
			}
		}
		error("Coordinates not found")
	}

	val testInput = readInput("Day06_test")
	check(part1(testInput) == 6)
	check(part2(testInput, listOf("11,20", "10,22", "12,20"), 7) == "12,22")

	val input = readInput("Day06")
	part1(input).println() // 246
	part2(input).println() // 46,38
}
