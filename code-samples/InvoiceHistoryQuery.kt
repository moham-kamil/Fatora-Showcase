// Production excerpt from InvoiceRepository.kt. Class wrapper and imports omitted.

@OptIn(ExperimentalCoroutinesApi::class)
    fun historyEntries(query: String) = history(query).mapLatest { ledgers ->
        val coroutine = currentCoroutineContext()
        ledgers.map { ledger ->
            coroutine.ensureActive()
            val total = ledger.lines.map { it.toInvoiceLine(ledger.invoice.issued) }.invoiceTotal()
            val balance = total?.takeIf { ledger.invoice.issued }?.let { PaymentBalance(it, ledger.payments.netPaid()) }
            HistoryEntry(ledger.invoice, total, balance)
        }
    }.flowOn(Dispatchers.Default)
