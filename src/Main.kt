import kotlin.random.Random
import kotlin.time.TimeSource

private var minValue: Int = Int.MAX_VALUE
private var minIndex: Int = -1

class MyThread(
    val list: IntArray,
    val startPoint: Int,
    val endPoint: Int
) : Thread() {

    override fun run() {
        var localMin = Int.MAX_VALUE
        var localIndex = -1

        for (i in startPoint until endPoint) {
            if (list[i] < localMin) {
                localMin = list[i]
                localIndex = i
            }
        }

        updateGlobalMin(localMin, localIndex)
    }
}

@Synchronized
fun updateGlobalMin(value: Int, index: Int) {
    if (value < minValue) {
        minValue = value
        minIndex = index
    }
}

fun generateArray(): IntArray {
    val array = IntArray(100_000_000) { Random.nextInt(1_000_000, 2_000_000) }
    val randomIndex = Random.nextInt(array.size)
    array[randomIndex] = -Random.nextInt(1, 1_000_001)
    return array
}

fun main() {
    print("Введіть кількість потоків: ")
    val parts = readln().toInt()

    require(parts > 0) { "Кількість потоків має бути більше 0" }

    val array = generateArray()
    val markTime = TimeSource.Monotonic.markNow()

    val threads = List(parts) { i ->
        val start = (i * array.size) / parts
        val end = ((i + 1) * array.size) / parts
        MyThread(array, start, end).also { it.start() }
    }

    threads.forEach { it.join() }

    val elapsed = markTime.elapsedNow()
    println("Потоків: $parts, час виконання: $elapsed")
    println("Мінімальне значення: $minValue, Індекс: $minIndex")
}