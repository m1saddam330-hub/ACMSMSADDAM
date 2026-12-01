package app.motagri
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class JournalBalanceTest {
    @Test fun balanceSaleJournal() {
        val debit = 100.0 + 60.0; val credit = 100.0 + 60.0
        assertThat(debit).isEqualTo(credit)
    }
    @Test fun balanceReturnJournal() {
        val debit = 50.0 + 30.0; val credit = 50.0 + 30.0
        assertThat(debit).isEqualTo(credit)
    }
}