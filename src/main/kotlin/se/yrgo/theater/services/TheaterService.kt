package se.yrgo.theater.services

import java.math.BigDecimal
import org.springframework.stereotype.Service
import se.yrgo.theater.domain.Seat

@Service
class TheaterService {

    private val hiddenSeats = mutableListOf<Seat>()
    val seats
        get() = hiddenSeats.toList()

    constructor() {
        for (seatRow in 'A'..'O') {
            for (num in 1..36) {
                hiddenSeats.add(Seat(
                    seatRow,
                    num,
                    getPrice(seatRow,num),
                    getDescription(seatRow,num) ))
            }
        }
    }

    fun find(seatRow: Char, num: Int): Seat? {
        for(seat in hiddenSeats) {
            if (seat.seatRow == seatRow && seat.num == num) {
                return seat
            }
        }
        return null
    }

    fun getPrice(seatRow: Char, num: Int) : BigDecimal {
        return when {
            seatRow >='N' -> BigDecimal(14.50)
            num !in 4..<34 -> BigDecimal(16.50)
            seatRow == 'A' -> BigDecimal(21)
            else -> BigDecimal(18)
        }

    }

    fun getDescription(seatRow: Char, num: Int) : String {
        return when {
            seatRow == 'O' -> "Back Row"
            seatRow == 'N' -> "Cheaper Seat"
            num !in 4..<34 -> "Restricted View"
            seatRow <= 'B' -> "Best View"
            else -> "Standard Seat"
        }
    }
}