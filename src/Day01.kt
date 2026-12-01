fun main() {
	fun part1(input: List<String>): Int {
		val ids = input.map { it.toInt() }
		val counts = ids.groupBy { it }.entries.map { it.key to it.value.count() }.sortedByDescending { it.second }
		return counts.take(3).fold(1) { acc, pair -> acc * pair.first }
	}

	fun part2(input: List<String>): Int {
		val ids = input.map { it.toInt() }
		val counts = ids.groupBy { it }.entries.map { it.key to it.value.count() }.sortedBy { it.second }
		return counts.take(3).fold(1) { acc, pair -> acc * pair.first }
	}

	val testInput = readInput("Day01_test")
	check(part1(testInput) == 186276)
	check(part2(testInput) == 193050)

	val input = readInput("Day01")
	part1(input).println() // 71020800
	part2(input).println() // 31507434
}
