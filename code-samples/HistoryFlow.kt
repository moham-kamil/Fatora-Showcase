// Production excerpt from InvoiceViewModel.kt. Class wrapper and imports omitted.

@OptIn(ExperimentalCoroutinesApi::class)
    val history = search.flatMapLatest { (term, _) ->
        kotlinx.coroutines.flow.flow {
            if (term.isNotBlank()) delay(240)
            emitAll(repository.historyEntries(term))
        }
            .map { InvoiceHistory(records = it) }
            .onStart {
                emit(InvoiceHistory())
                if (!draftsReconciled && invoice == null) {
                    if (repository.reconcileDrafts()) FirebaseSync.enqueueCommittedChanges(getApplication())
                    draftsReconciled = true
                }
            }
            .catch { emit(InvoiceHistory(failed = true)) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), InvoiceHistory())

    fun searchFor(term: String) {
        query = term
        search.update { term to it.second }
    }

    fun retryHistory() = search.update { it.first to it.second + 1 }
