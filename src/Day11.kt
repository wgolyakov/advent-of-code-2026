fun main() {
	class Register(var value: Long) {
		override fun toString() = "$value"
	}

	data class Range(val a: Long, val b: Long) {
		constructor(a: Long) : this(a, a)
		override fun toString() = "[$a,$b]"
		fun size() = b - a + 1
	}

	abstract class Condition(val y: Long) {
		abstract fun check(acc: Long): Boolean
		abstract fun meet(r: Range): Range?
		abstract fun notMeet(r: Range): Range?
	}

	// acc < y
	class CondLess(y: Long) : Condition(y) {
		override fun check(acc: Long) = acc < y
		override fun meet(r: Range): Range? {
			if (r.b < y) return r
			if (r.a >= y) return null
			return Range(r.a, y - 1)
		}
		override fun notMeet(r: Range): Range? {
			if (r.b < y) return null
			if (r.a >= y) return r
			return Range(y, r.b)
		}
	}

	// acc > y
	class CondGreater(y: Long) : Condition(y) {
		override fun check(acc: Long) = acc > y
		override fun meet(r: Range): Range? {
			if (r.b <= y) return null
			if (r.a > y) return r
			return Range(y + 1, r.b)
		}
		override fun notMeet(r: Range): Range? {
			if (r.b <= y) return r
			if (r.a > y) return null
			return Range(r.a, y)
		}
	}

	abstract class Instruction(val condition: Condition?) {
		abstract fun exec(acc: Register)
		abstract fun execBack(acc: Register)
		fun check(acc: Register) = condition == null || condition.check(acc.value)
		fun hasCondition() = condition != null
	}

	// acc = acc + x
	class InstPlus(val x: Long, condition: Condition?) : Instruction(condition) {
		override fun exec(acc: Register) {
			if (check(acc)) acc.value += x
		}
		override fun execBack(acc: Register) {
			acc.value -= x
		}
	}

	// acc = x - acc
	class InstMinus(val x: Long, condition: Condition?) : Instruction(condition) {
		override fun exec(acc: Register) {
			if (check(acc)) acc.value = x - acc.value
		}
		override fun execBack(acc: Register) {
			acc.value = x - acc.value
		}
	}

	fun parse(input: List<String>): List<Instruction> {
		return input.map { line ->
			var s = line.substringAfter("acc = ")
			val cond = if ("if" in s) {
				val sCond = s.substringAfter("if acc ")
				s = s.substringBefore(" if")
				if (sCond[0] == '<') {
					val y = sCond.substringAfter("< ").toLong()
					CondLess(y)
				} else {
					val y = sCond.substringAfter("> ").toLong()
					CondGreater(y)
				}
			} else null
			if (s.startsWith("acc + ")) {
				val x = s.substringAfter("acc + ").toLong()
				InstPlus(x, cond)
			} else {
				val x = s.substringBefore(" - acc").toLong()
				InstMinus(x, cond)
			}
		}
	}

	fun run(program: List<Instruction>, arg: Long): Long {
		val acc = Register(arg)
		for (instr in program) instr.exec(acc)
		return acc.value
	}

	fun range(a: Long, b: Long) = if (a <= b) Range(a, b) else Range(b, a)

	// Ranges not intersecting
	fun unionRanges(ranges: MutableList<Range>): MutableList<Range> {
		if (ranges.isEmpty()) return ranges
		val result = mutableListOf<Range>()
		val sorted = ranges.sortedBy { it.a }
		var a = sorted.first().a
		var b = sorted.first().b
		for (i in 1 .. sorted.lastIndex) {
			val r = sorted[i]
			if (b + 1 == r.a) {
				b = r.b
			} else {
				result.add(Range(a, b))
				a = r.a
				b = r.b
			}
		}
		result.add(Range(a, b))
		return result
	}

	@Suppress("unused")
	fun runBackSlow(program: List<Instruction>, arg: Long): List<Long> {
		var results = mutableListOf(arg)
		var i = program.lastIndex
		while (i >= 0) {
			val nextResults = mutableListOf<Long>()
			val instr = program[i]
			for (r in results) {
				val acc = Register(r)
				if (instr.hasCondition()) {
					if (!instr.check(acc)) nextResults.add(acc.value)
					instr.execBack(acc)
					if (instr.check(acc)) nextResults.add(acc.value)
				} else {
					instr.execBack(acc)
					nextResults.add(acc.value)
				}
			}
			results = nextResults
			i--
		}
		return results
	}

	fun runBack(program: List<Instruction>, arg: Long): List<Range> {
		var results = mutableListOf(Range(arg))
		var i = program.lastIndex
		while (i >= 0) {
			val nextResults = mutableListOf<Range>()
			val instr = program[i]
			for (r in results) {
				val acc1 = Register(r.a)
				val acc2 = Register(r.b)
				instr.execBack(acc1)
				instr.execBack(acc2)
				val rNext = range(acc1.value, acc2.value)
				val cond = instr.condition
				if (cond != null) {
					val r1 = cond.notMeet(r)
					if (r1 != null) nextResults.add(r1)
					val r2 = cond.meet(rNext)
					if (r2 != null) nextResults.add(r2)
				} else {
					nextResults.add(rNext)
				}
			}
			results = unionRanges(nextResults)
			i--
		}
		return results
	}

	fun part1(input: List<String>): Long {
		val program = parse(input)
		return run(program, 2026)
	}

	fun part2(input: List<String>): Long {
		val program = parse(input)
		val locationIdRanges = runBack(program, 2026)
		return locationIdRanges.sumOf { it.size() }
	}

	val testInput = readInput("Day11_test")
	check(part1(testInput) == 3545L)
	check(part2(testInput) == 40L)

	val input = readInput("Day11")
	part1(input).println() // 3475220307
	part2(input).println() // 144448761156520
}
