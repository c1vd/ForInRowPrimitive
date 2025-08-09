import org.openrndr.application
import org.openrndr.color.ColorRGBa
import org.openrndr.draw.loadFont
import org.openrndr.extra.color.presets.LIGHT_YELLOW

enum class Cell {
    EMPTY, RED, BLUE;
}

enum class Win {
    RED, BLUE, DROW, UNKNOWN;
}

fun cellToWin(cell: Cell): Win {
    return when (cell) {
        Cell.RED -> Win.RED
        Cell.BLUE -> Win.BLUE
        else -> Win.UNKNOWN

    }
}

fun checkWinLocal(gameFieldLocal: List<Cell>): Win {
    for (i in 0..3) {
        if (gameFieldLocal[i * 4] == gameFieldLocal[1 + i * 4] && gameFieldLocal[1 + i * 4] == gameFieldLocal[2 + i * 4] && gameFieldLocal[2 + i * 4] == gameFieldLocal[3 + i * 4] && gameFieldLocal[i * 4] != Cell.EMPTY) return cellToWin(
            gameFieldLocal[i * 4]
        )
    }
    for (i in 0..3) {
        if (gameFieldLocal[i] == gameFieldLocal[i + 4] && gameFieldLocal[i + 4] == gameFieldLocal[i + 8] && gameFieldLocal[i + 8] == gameFieldLocal[i + 12] && gameFieldLocal[i] != Cell.EMPTY) return cellToWin(
            gameFieldLocal[i]
        )
    }
    if (gameFieldLocal[0] == gameFieldLocal[5] && gameFieldLocal[5] == gameFieldLocal[10] && gameFieldLocal[10] == gameFieldLocal[15] && gameFieldLocal[0] != Cell.EMPTY) return cellToWin(
        gameFieldLocal[0]
    )
    if (gameFieldLocal[3] == gameFieldLocal[6] && gameFieldLocal[6] == gameFieldLocal[9] && gameFieldLocal[9] == gameFieldLocal[12] && gameFieldLocal[3] != Cell.EMPTY) return cellToWin(
        gameFieldLocal[3]
    )
    return Win.UNKNOWN
}

fun checkWin(gameField: List<Cell>): Win {
    for (xGlobal in 0..3) {
        for (yGlobal in 0..2) {
            val gameFieldLocal = mutableListOf<Cell>()
            for (ySquareAbs in yGlobal..yGlobal + 3) {
                for (xSquareAbs in xGlobal..xGlobal + 3) {
                    gameFieldLocal.add(gameField[xSquareAbs + ySquareAbs * 7])
                }
            }
            val isWin = checkWinLocal(gameFieldLocal)
            if (isWin != Win.UNKNOWN) {
                return isWin
            }
        }
    }
    if (Cell.EMPTY !in gameField) return Win.DROW
    return Win.UNKNOWN
}


fun main() {
    application {
        configure {
            width = 210
            height = 180
            title = "Четыре в Ряд"
        }
        program {
            val font = loadFont("data/fonts/default.otf", 20.0)
            var gameField = mutableListOf(
                Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY,
                Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY,
                Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY,
                Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY,
                Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY,
                Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY
            )
            val gameFieldDefault = listOf(
                Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY,
                Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY,
                Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY,
                Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY,
                Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY,
                Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY, Cell.EMPTY
            )
            var redStep = true

            mouse.buttonDown.listen {
                val xRel = (it.position.x / (width / 7.0)).toInt()
                var y = 0
                if (xRel in 0..6) {
                    while (gameField.getOrNull(xRel + 7 * y) == Cell.EMPTY) y += 1
                    if (y != 0) {
                        gameField[xRel + 7 * (y - 1)] = if (redStep) Cell.RED else Cell.BLUE
                        redStep = !redStep
                        application.windowTitle = if(redStep) "Ход красных" else "Ход синих"
                    }
                }

            }

            var winner = Win.UNKNOWN
            var timeOfEndOfGame = -5.0
            extend {
                drawer.clear(ColorRGBa.LIGHT_YELLOW)
                if (seconds - timeOfEndOfGame >= 1.0) {


                    // Рисование линий, разделяющих столбцы
                    for (i in 1..6) drawer.lineSegment(i * width / 7.0, 0.0, i * width / 7.0, height.toDouble())

                    // Рисование шаров
                    gameField.forEachIndexed { i, cell ->
                        if (cell != Cell.EMPTY) {
                            val xRel = i % 7
                            val yRel = i / 7

                            val xAbs = xRel * width / 7.0 + width / 14.0
                            val yAbs = yRel * height / 6.0 + height / 12.0
                            drawer.fill = if (cell == Cell.RED) ColorRGBa.RED else ColorRGBa.BLUE

                            drawer.circle(xAbs, yAbs, width / 14.0)
                        }
                    }
                    winner = checkWin(gameField)
                    if (winner != Win.UNKNOWN) {
                        gameField = gameFieldDefault.toMutableList()
                        timeOfEndOfGame = seconds
                        application.windowTitle = if(winner == Win.RED) "Красные победили" else if(winner == Win.BLUE) "Синие победили" else "Ничья"
                    }
                } else {
                    drawer.fontMap = font
                    drawer.fill = ColorRGBa.BLACK
                    drawer.text(if (winner == Win.RED) "Красные победили" else if (winner == Win.BLUE) "Синие победили" else if (winner == Win.DROW) "Ничья" else "Баг в игре", 10.0, 20.0)
                }
            }
        }
    }
}