fun main() {
	abstract class Button {
		abstract fun press(number: Int): Int
	}

	class ButtonNumber(val x: Int) : Button() {
		override fun press(number: Int) = "$number$x".toInt()
	}

	class ButtonMul(val x: Int) : Button() {
		override fun press(number: Int) = number * x
	}

	class ButtonDiv(val x: Int) : Button() {
		override fun press(number: Int) = number / x
	}

	class ButtonReplace(val x: Int, val y: Int) : Button() {
		override fun press(number: Int) = number.toString().replace(x.toString(), y.toString()).toInt()
	}

	class ButtonOct : Button() {
		override fun press(number: Int) = number.toString(8).toInt()
	}

	class ButtonRemove : Button() {
		override fun press(number: Int) = number / 10
	}

	fun parse(input: List<String>): List<Button> {
		return input.first().drop(1).dropLast(1).split("] [").map { b ->
			if (b[0] == '*') ButtonMul(b.drop(1).toInt())
			else if (b[0] == '/') ButtonDiv(b.drop(1).toInt())
			else if (b == "oct") ButtonOct()
			else if (b == "bksp") ButtonRemove()
			else if ("->" in b) ButtonReplace(b.substringBefore("->").toInt(), b.substringAfter("->").toInt())
			else ButtonNumber(b.toInt())
		}
	}

	fun findNumbersRecurs1(number: Int, buttons: List<Button>, level: Int, numbers: MutableSet<Int>) {
		numbers.add(number)
		if (level > 3) return
		for (button in buttons) findNumbersRecurs1(button.press(number), buttons, level + 1, numbers)
	}

	fun findNumbersRecurs2(number: Int, buttons: List<Button>, level: Int, numbers: MutableSet<Int>) {
		if (number in numbers) return
		numbers.add(number)
		for (button in buttons) {
			val candidate = button.press(number)
			val nextNumber = if (candidate > 9999) number else candidate
			findNumbersRecurs2(nextNumber, buttons, level + 1, numbers)
		}
	}

	fun part1(input: List<String>): Int {
		val buttons = parse(input)
		val numbers = mutableSetOf<Int>()
		findNumbersRecurs1(0, buttons, 1, numbers)
		return numbers.sum()
	}

	fun part2(input: List<String>): Int {
		val buttons = parse(input)
		val numbers = mutableSetOf<Int>()
		findNumbersRecurs2(0, buttons, 1, numbers)
		return numbers.sum()
	}

	val testInput = readInput("Day05_test")
	check(part1(testInput) == 4268)
	check(part2(testInput) == 35332647)

	val input = readInput("Day05")
	part1(input).println() // 19953
	part2(input).println() // 39567867
}
