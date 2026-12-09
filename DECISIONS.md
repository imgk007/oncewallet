# Decision Log

## D-001: Project name is OnceWallet
- **Date:** 2026-11-28
- **Decision:** Name the project OnceWallet.
- **Why:** The name states the promise the system makes: a payment is charged once, no matter how many times it is retried.
- **Cost / trade-off:** Slightly gimmicky for a professional product name.
- **Revisit when:** The project is turned into a real product or gateway.

## D-002: Closed-loop wallet, money goes in but never out in v1
- **Date:** 2026-11-28
- **Decision:** Users can add money from their bank, and can spend it only inside OnceWallet. There is no withdrawal back to the bank. There is also no automatic top-up: like a prepaid card, if the balance is too low, the payment is declined and the bank is not called.
- **Why:** A withdrawal sends an instruction to the bank, and if the bank's reply is lost, we can't know whether the money was sent. Refunding the wallet could pay the user twice, and not refunding could lose their money, so both choices can be wrong. Keeping money inside our own database means our transactions can guarantee it is correct.
- **Cost / trade-off:** Users can't get unused money back out. Top-ups still involve the bank, so some uncertainty remains, though it is the safer direction.
- **Revisit when:** The ledger and idempotency handling are tested and I want to add cash-out, which would also need reconciliation and identity checks.

## D-003: Wallet is credited only after bank confirmation
- **Date:** 2026-11-28
- **Decision:** A top-up moves through three states: PENDING (request sent, no answer yet), SUCCESS (bank confirmed) and FAILED (bank denied, or retries ran out). The wallet balance changes only when the top-up reaches SUCCESS.
- **Why:** If we credited the wallet before the bank confirmed, the user could spend money that never arrived, and the loss would be ours. When the bank's reply is lost, the safe move is to wait and ask the bank about that top-up's ID, because the worst case of waiting is a delay, while the worst case of crediting early is real money lost. Retries reuse the same ID, so the bank can recognize a repeat and not apply it twice.
- **Cost / trade-off:** The user may wait for a confirmation they paid for, and we need status checks and a retry limit.
- **Revisit when:** The bank offers instant, guaranteed confirmations, or users complain about delays.

## D-004: MySQL for the ledger, running locally; Docker deferred
- **Date:** 2026-12-09
- **Decision:** For ledger and transaction, opted MySQL DB. During initial development it will be installed on my laptop. Later, Docker will be considered.
- **Why:** The concurrency guarantee in OnceWallet depends on row locks (`FOR UPDATE`) and transactions. So it only proves something on the engine used in production, and unlike an in-memory database, MySQL keeps its data after a restart, which a ledger requires
- **Cost / trade-off:** DB is installed in One Machine. If they need to test, they might require to install the whole setup. The app also needs the DB password in its config, so that password must never be committed to Git.
- **Revisit when:** If testing is performed in different machine. Docker must be placed before going live.