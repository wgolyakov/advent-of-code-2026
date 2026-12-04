fun main() {
	val colors = "roygbv"

	fun match1(instructions: IntArray, barcodeArr: IntArray): Boolean {
		for (i in barcodeArr.indices) {
			val j = i % instructions.size
			if (barcodeArr[i] != -1 && barcodeArr[i] != instructions[j]) return false
		}
		return true
	}

	fun findInstrRecurs(instructions: IntArray, i: Int, barcodeArr: IntArray): Boolean {
		if (i >= instructions.size) return match1(instructions, barcodeArr)
		if (barcodeArr[i] == -1) {
			for (n in colors.indices) {
				instructions[i] = n
				val res = findInstrRecurs(instructions, i + 1, barcodeArr)
				if (res) return true
			}
			return false
		} else {
			instructions[i] = barcodeArr[i]
			return findInstrRecurs(instructions, i + 1, barcodeArr)
		}
	}

	fun minInstructions1(barcode: String): Int {
		val barcodeArr = barcode.map { colors.indexOf(it) }.toIntArray()
		for (len in 1 until barcodeArr.size) {
			val instructions = IntArray(len) { -1 }
			if (findInstrRecurs(instructions, 0, barcodeArr)) return len
		}
		return barcode.length
	}

	fun match2(barcode: String, len: Int): Boolean {
		for (i in 0 until len) {
			var c = barcode[i]
			var j = i + len
			while (j < barcode.length) {
				val d = barcode[j]
				if (c == '?') {
					if (d != '?') c = d
				} else {
					if (d != '?' && c != d) return false
				}
				j += len
			}
		}
		return true
	}

	fun minInstructions2(barcode: String): Int {
		for (len in 1 until barcode.length) if (match2(barcode, len)) return len
		return barcode.length
	}

	fun part1(input: List<String>): Int {
		return input.sumOf { minInstructions1(it) }
	}

	fun part2(input: List<String>): Int {
		val barcode = input.joinToString("")
		return minInstructions2(barcode)
	}

	val testInput = readInput("Day04_test")
	check(part1(testInput) == 16)

	val testInput2 = readInput("Day04_test2")
	check(part2(testInput2) == 16)

	val input = readInput("Day04")
	part1(input).println() // 7971
	part2(input).println() // 1655
}
