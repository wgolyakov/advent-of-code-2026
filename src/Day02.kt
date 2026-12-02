fun main() {
	val colors = "roygbv"

	fun dist(from: Int, to: Int): Int {
		var d = to - from
		if (d <= 0) d += colors.length
		return d
	}

	fun part1(input: List<String>): Int {
		val program = input.first().map { colors.indexOf(it) }
		var p = 0
		var distance = 0
		for (c in program) {
			distance += dist(p, c)
			p = c
		}
		return distance
	}

	fun part2(input: List<String>): Int {
		val program = input.first().map { colors.indexOf(it) }
		val counts = IntArray(colors.length)
		for (c in program) counts[c]++
		var p = 0
		var distance = 0
		var steps = program.size
		while (steps > 0) {
			if (counts[p] > 0) {
				distance += colors.length * counts[p]
				steps -= counts[p]
				counts[p] = 0
			} else {
				val distances = colors.indices.map { dist(p, it) }
				val maxDistance = distances.withIndex().filter { counts[it.index] > 0 }.maxBy { it.value }
				distance += maxDistance.value
				steps--
				counts[maxDistance.index]--
				p = maxDistance.index
			}
		}
		return distance
	}

	check(part1(listOf("obbvb")) == 16)
	check(part1(listOf("roygbv")) == 11)
	check(part1(listOf("vbgyor")) == 30)
	check(part1(listOf("vvvvvv")) == 35)

	check(part2(listOf("rybryb")) == 32)
	check(part2(listOf("vrvbvg")) == 33)
	check(part2(listOf("groovyyoyo")) == 55)
	check(part2(listOf("roygbvroygbvroygbv")) == 103)

	val input = readInput("Day02")
	part1(input).println() // 3692
	part2(input).println() // 6079
}
