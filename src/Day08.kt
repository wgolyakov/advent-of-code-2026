import kotlin.math.ceil
import kotlin.math.sqrt

fun main() {
	fun evalLetterIndexInSeed(letterIndex: Long, seed: String): Int {
		var t = letterIndex
		while (t > seed.length) {
			val n = ceil((-1 + sqrt(1.0 - 8 * (seed.length - t))) / 2).toLong()
			val len = seed.length + (n * (n + 1)) / 2
			val d = len - t
			t = n + d
		}
		return t.toInt()
	}

	fun part1(input: List<String>): String {
		val seed = input[0].substringAfter("Seed: ")
		val passwordStart = input[1].substringAfter("Password start: ").toInt()
		val passwordLength = input[2].substringAfter("Password length: ").toInt()
		val passwordEnd = passwordStart + passwordLength - 1
		val s = StringBuilder(seed)
		var n = 1
		while (s.length < passwordEnd) {
			s.append(s.substring(n - 1, n - 1 + n).reversed())
			n++
		}
		return s.substring(passwordStart - 1, passwordEnd)
	}

	fun part2(input: List<String>): String {
		val seed = input[0].substringAfter("Seed: ")
		val passwordStart = input[1].substringAfter("Password start: ").toLong() + 100000000000000
		val passwordLength = input[2].substringAfter("Password length: ").toInt()
		val passwordEnd = passwordStart + passwordLength - 1
		val result = StringBuilder()
		for (letterIndex in passwordStart .. passwordEnd) {
			val seedIndex = evalLetterIndexInSeed(letterIndex, seed)
			result.append(seed[seedIndex - 1])
		}
		return result.toString()
	}

	val testInput = readInput("Day08_test")
	check(part1(testInput) == "dceacbed")
	check(part2(testInput) == "edebcaac")

	val input = readInput("Day08")
	part1(input).println() // krbknbpwkngqpwkr
	part2(input).println() // bgqkwkrbgqpwnkrb
}
