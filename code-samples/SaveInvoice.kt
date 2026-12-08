// Production excerpt from InvoiceRepository.kt. Class wrapper and imports omitted.

    suspend fun save(
        invoice: Invoice, issue: Boolean, recovery: RecoveryRef? = null,
    ): Invoice {
        val validated = invoice.copy(
            customer = invoice.customer.trim(),
            contact = invoice.contact.trim(),
            date = parseInvoiceDate(invoice.date)?.toString() ?: invoice.date.trim(),
            issued = invoice.issued || issue,
            revision = invoice.revision + 1,
        )
        require(!validated.issued || validated.issueProblem == null) { "Invalid issued invoice" }
        val candidate = if (validated.issued) validated.copy(lines = validated.lines.map { line ->
            line.copy(quantity = checkNotNull(parseAmount(line.quantity)).toPlainString(),
                price = checkNotNull(parseAmount(line.price)).toPlainString())
        }) else validated
        val deposit = parseAmount(candidate.draftDeposit)?.takeIf { it.signum() > 0 && !invoice.issued && issue }

        return database.withTransaction {
            val existing = dao.find(invoice.id)
            if (existing?.deleted == true || existing?.cancelledOn != null ||
                invoice.deleted || invoice.cancelledOn != null || SyncLocal(database).authoritativelyCancelled(invoice.id)) {
                throw StaleInvoiceException()
            }
            if (existing?.issued == true && !invoice.issued && issue) {
                val alreadyIssued = readInvoice(invoice.id)
                val recorded = database.payments().find(initialDepositId(invoice.id))
                val sameDeposit = if (deposit == null) recorded == null else
                    recorded?.let { it.invoiceId == invoice.id && it.advance && it.reversalOf == null &&
                        it.amount.compareTo(deposit) == 0 } == true
                if (sameDeposit && alreadyIssued == candidate.copy(number = existing.number, draftDeposit = "")) {
                    return@withTransaction checkNotNull(alreadyIssued)
                }
            }
            if ((existing?.revision ?: 0L) != invoice.revision) throw StaleInvoiceException()
            if (candidate.issued) {
                val ledger = database.payments().payments(candidate.id)
                validateInvoiceTransport(candidate, ledger)
            }
            val number = if (candidate.issued && existing?.issued != true) {
                require(issue && isInvoiceUuid(invoice.id))
                val registration = database.numbering().registration() ?: throw NumberingUnavailable()
                val prefix = registration.prefix ?: throw NumberingUnavailable()
                if (registration.lastIssued == Long.MAX_VALUE) throw NumberingExhausted()
                val next = registration.lastIssued + 1
                database.numbering().save(registration.copy(lastIssued = next))
                invoiceNumber(prefix, next)
            } else existing?.number
            val saved = candidate.copy(number = number, draftDeposit = if (candidate.issued) "" else candidate.draftDeposit)
            val now = System.currentTimeMillis()
            if (invoice.revision == 0L) {
                dao.insert(InvoiceRecord(saved.id, saved.customer, saved.contact, saved.date, saved.issued, 1, now, number, saved.draftDeposit))
            } else {
                val updated = dao.update(
                    saved.id, invoice.revision, saved.customer, saved.contact, saved.date, saved.issued, now, number, saved.draftDeposit,
                )
                if (updated != 1) throw StaleInvoiceException()
                if (saved.issued && checkNotNull(saved.total) < database.payments().payments(saved.id).netPaid()) {
                    throw PaymentProblem(R.string.total_below_paid)
                }
                dao.clearLines(saved.id)
            }
            dao.insertLines(saved.lines.mapIndexed { position, line ->
                LineRecord(saved.id, position, line.id, line.description, line.quantity, line.price)
            })
            terms.learn(saved, now)
            if (deposit == null) SyncLocal(database).enqueueInvoice(saved.id)
            else PaymentRepository(database).add(PaymentInput(
                initialDepositId(saved.id), saved.id, deposit.toPlainString(), LocalDate.now().toString(), advance = true,
            ))
            if (recovery != null && recovery.version > 0) {
                if (database.recoveries().deleteCommitted(
                        recovery.id, recovery.version, invoice.id, invoice.revision,
                    ) != 1) throw StaleRecoveryException()
            }
            saved
        }
    }
