package org.neteinstein.wifidoctor.core.domain.usecase

import org.neteinstein.wifidoctor.core.domain.repository.InternetCheckRepository

/** Checks that the network the phone is on has working internet access. */
class ValidateInternetUseCase(private val repository: InternetCheckRepository) {
    suspend operator fun invoke(): Boolean = repository.hasInternetAccess()
}
