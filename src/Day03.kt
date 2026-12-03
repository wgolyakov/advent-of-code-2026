import kotlin.math.min

fun main() {
	fun part1(input: List<String>): Int {
		var squareCount = 0
		for (y in input.indices) {
			for (x in input[y].indices) {
				if (input[y][x] != '#') continue
				val maxSquareSize = min(input.size - y - 1, input[y].length - x - 1)
				for (a in 1 .. maxSquareSize) {
					if (input[y + a][x] == '#' &&
						input[y][x + a] == '#' &&
						input[y + a][x + a] == '#') squareCount++
				}
			}
		}
		return squareCount
	}

	fun part2(input: List<String>): Int {
		var squareCount = 0
		for (y in input.indices) {
			for (x in input[y].indices) {
				if (input[y][x] != '#') continue
				val aMax = min(x, input.size - y - 1)
				val bMax = min(input[y].length - x - 1, input.size - y - 1)
				for (a in 0 .. aMax) {
					for (b in 1 .. bMax) {
						if (input[y + b][x - a] == '#' &&
							y + b + a < input.size &&
							input[y + b + a][x - a + b] == '#' &&
							input[y + a][x + b] == '#') squareCount++
					}
				}
			}
		}
		return squareCount
	}

	val testInput = readInput("Day03_test")
	check(part1(testInput) == 5)
	check(part2(testInput) == 6)

	val input = readInput("Day03")
	part1(input).println() // 411
	part2(input).println() // 2730
}
