package net.badgersmc.votes.application

import java.util.UUID

internal class NameMcGoldPayout(private val repository: VoteRepository) {
    sealed interface Result {
        data object None : Result
        data object Pending : Result
        data class Deposited(val amount: Int) : Result
    }

    fun deliver(player: UUID, credit: (Int) -> Boolean): Result {
        val amount = repository.takeNameMcGold(player)
        if (amount == 0) return Result.None
        if (credit(amount)) return Result.Deposited(amount)
        // Only a definite rejection can be retried. An exception may follow a completed deposit.
        repository.restoreNameMcGold(player, amount)
        return Result.Pending
    }
}
