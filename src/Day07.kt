class Day07Part1 {
	private data class Point(val x: Int, val y: Int) {
		override fun toString() = "$x,$y"
		fun plus(p: Point) = Point(x + p.x, y + p.y)
	}

	private class Location(val name: String) {
		var coordinates: Point? = null
		var from: String? = null
		var fromPont: Point? = null
		var between: Pair<String, String>? = null

		constructor(name: String, x: Int, y: Int) : this(name) {
			this.coordinates = Point(x, y)
		}

		constructor(name: String, between: Pair<String, String>) : this(name) {
			this.between = between
		}

		constructor(name: String, from: String, fromX: Int, fromY: Int) : this(name) {
			this.from = from
			this.fromPont = Point(fromX, fromY)
		}

		override fun toString() = name

		fun coordinates(locations: Map<String, Location>): Point {
			if (coordinates != null) return coordinates!!
			if (from != null) {
				val f = locations[from] ?: error("Location not found: $from")
				coordinates = f.coordinates(locations).plus(fromPont!!)
			} else {
				val (aName, bName) = between!!
				val a = locations[aName] ?: error("Location not found: $aName")
				val b = locations[bName] ?: error("Location not found: $bName")
				val ac = a.coordinates(locations)
				val bc = b.coordinates(locations)
				coordinates = Point((ac.x + bc.x) / 2, (ac.y + bc.y) / 2)
			}
			return coordinates!!
		}
	}

	private fun parse(input: List<String>): MutableMap<String, Location> {
		val locations = mutableMapOf<String, Location>()
		for (line in input) {
			val (name, s) = line.split(" is ")
			locations[name] = if (s.startsWith("at ")) {
				val (x, y) = s.drop("at ".length).split(',').map { it.toInt() }
				Location(name, x, y)
			} else if (s.startsWith("between ")) {
				val (a, b) = s.drop("between ".length).split(" and ")
				val between = a to b
				Location(name, between)
			} else {
				val (fromCoordinates, from) = s.split(" from ")
				val (fromX, fromY) = fromCoordinates.split(',').map { it.toInt() }
				Location(name, from, fromX, fromY)
			}
		}
		return locations
	}

	fun run(input: List<String>): String {
		val locations = parse(input)
		val shovel = locations["SHOVEL"] ?: error("Shovel not found")
		return shovel.coordinates(locations).toString()
	}
}

class Day07Part2 {
	private data class Point(val x: Int, val y: Int) {
		override fun toString() = "$x,$y"
	}

	private abstract class Connection {
		abstract fun locations(): List<Location>
	}

	private class From(val location: Location, val delta: Point) : Connection() {
		override fun locations() = listOf(location)
	}

	private class Between(val end1: Location, val end2: Location) : Connection() {
		override fun locations() = listOf(end1, end2)
	}

	private class BetweenEnd(val center: Location, val end: Location) : Connection() {
		override fun locations() = listOf(center, end)
	}

	private class Location(val name: String) {
		var coordinates: Point? = null
		val connections = mutableListOf<Connection>()
		var id: Int = -1
		override fun toString() = name
	}

	private fun parse(input: List<String>): MutableMap<String, Location> {
		val locations = mutableMapOf<String, Location>()
		for (line in input) {
			val (name, s) = line.split(" is ")
			val location = locations.getOrPut(name) { Location(name) }
			if (s.startsWith("at ")) {
				val (x, y) = s.drop("at ".length).split(',').map { it.toInt() }
				location.coordinates = Point(x, y)
			} else if (s.startsWith("between ")) {
				val (a, b) = s.drop("between ".length).split(" and ")
				val end1 = locations.getOrPut(a) { Location(a) }
				val end2 = locations.getOrPut(b) { Location(b) }
				location.connections.add(Between(end1, end2))
				end1.connections.add(BetweenEnd(location, end2))
				end2.connections.add(BetweenEnd(location, end1))
			} else {
				val (fromCoordinates, from) = s.split(" from ")
				val (fromX, fromY) = fromCoordinates.split(',').map { it.toInt() }
				val fromLocation = locations.getOrPut(from) { Location(from) }
				location.connections.add(From(fromLocation, Point(fromX, fromY)))
				fromLocation.connections.add(From(location, Point(-fromX, -fromY)))
			}
		}
		return locations
	}

	private fun solve(list: List<Location>, dim: (Point) -> Int): Int {
		// Create matrix for system of linear equations
		val matrix = mutableListOf<DoubleArray>()
		for (loc in list) {
			if (loc.coordinates != null) {
				val row = DoubleArray(list.size + 1)
				row[loc.id] = 1.0
				row[list.size] = dim(loc.coordinates!!).toDouble()
				matrix.add(row)
			}
			for (con in loc.connections) {
				val row = DoubleArray(list.size + 1)
				when (con) {
					is From -> {
						// a - b = d
						row[loc.id] = 1.0
						row[con.location.id] = -1.0
						row[list.size] = dim(con.delta).toDouble()
					}
					is Between -> {
						// 2a - e1 - e2 = 0
						row[loc.id] = 2.0
						row[con.end1.id] = -1.0
						row[con.end2.id] = -1.0
						row[list.size] = 0.0
					}
					is BetweenEnd -> {
						// 2c - a - e = 0
						row[con.center.id] = 2.0
						row[loc.id] = -1.0
						row[con.end.id] = -1.0
						row[list.size] = 0.0
					}
					else -> error("Wrong connection: $con")
				}
				matrix.add(row)
			}
		}

		// Simplify matrix
		for ((i, row) in matrix.withIndex()) {
			val j = row.indexOfFirst { it != 0.0 }
			if (j == -1) continue
			val a = row[j]
			if (a != 1.0) for (t in row.indices) row[t] /= a
			for ((i2, row2) in matrix.withIndex()) {
				if (i2 == i) continue
				val b = row2[j]
				if (b != 0.0) for (t in row.indices) row2[t] = row2[t] / b - row[t]
			}
		}

		// Check result
		val xRow = matrix[0]
		for (j in 1 .. xRow.size - 2) if (xRow[j] != 0.0) error("Result not found")
		return (xRow.last() / xRow.first()).toInt()
	}

	fun run(input: List<String>): String {
		val locations = parse(input)
		val list = locations.values.toMutableList()
		val xLocation = locations["X"]!!
		// Move X to first row
		list.remove(xLocation)
		list.add(0, xLocation)
		// Fill ids
		for ((i, loc) in list.withIndex()) loc.id = i
		// Find X coordinates
		val x = solve(list, Point::x)
		val y = solve(list, Point::y)
		return Point(x, y).toString()
	}
}

fun main() {
	val testInput = readInput("Day07_test")
	check(Day07Part1().run(testInput) == "10185,13797")

	val input = readInput("Day07")
	Day07Part1().run(input).println() // 13456,19556
	Day07Part2().run(input).println() // 19067,13181
}
