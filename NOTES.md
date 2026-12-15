## Idempotency key
- **Written:** 2026-12-09 | **Last reviewed:** 
- **What it is, in my words:** 
  - Client: creates the key once, before the first attempt, and reuses it on every retry.
  - Server: Stores the key and the result, with **UNIQUE** on the key. The three states are not seen, in progress, completed.
  - Keys are kept for a retention window (longer than the longest client retry), then cleaned up. The ledger entry stays forever
- **Why it's needed (the problem it fixes):** To make retries safe: Avoiding duplication, when multiple requests are attempted, all of them receive the same response.
- **Example from OnceWallet:** Kumar taps Pay ₹700, the phone creates key K1, the network drops as it is raining, the phone retries with K1, and the server sees K1 and returns the stored result as it is same transaction, so ₹700 is deducted once.
- **What I'm not sure about:** How we are going to completely implement it?

## Race condition / check-then-act
- **Written:** 2026-12-15 | **Last reviewed:** 
- **What it is, in my words:** Two requests read the same data at the same moment, both decide "OK", and both act. The check and the act are separate steps, so the second request acts on a stale value.
- **Why it's needed (the problem it fixes):** The check-then-act gap lets two requests overdraw a wallet. The fix is to make check and act one protected step, using a row lock inside a transaction.
- **Example from OnceWallet:** We are using pessimistic lock to prevent while updating the DB, ex: Wallet has ₹500, two ₹300 payments arrive together, both read 500, and the balance ends at -100
- **What I'm not sure about:** How to apply in the API-Service Layer?

## Row lock (FOR UPDATE) versus UNIQUE on the key: what each one protects against
- **Written:** 2026-12-15 | **Last reviewed:**
- **What it is, in my words:** Row lock does the hold of table's row till a transaction gets completed. UNIQUE is field setter to define there is no duplication
- **Why it's needed (the problem it fixes):** A row lock stops two different payments from overdrawing the same balance (it can cause deadlocks if misused). UNIQUE on the idempotency key stops the same payment being recorded twice.
- **Example from OnceWallet:** Here we use Wallet ID and Transaction ID as UNIQUE. Row lock will be used during transaction (both credit and debit).
- **What I'm not sure about:** Need to find places where UNIQUE field required in DB and Row lock necessity in which functions.

## Transaction and atomicity
- **Written:** 2026-12-15 | **Last reviewed:** 
- **What it is, in my words:** A database transaction is a group of steps run between BEGIN and COMMIT. A payment is only the business action inside it. Atomicity means all or nothing.
- **Why it's needed (the problem it fixes):** Transaction is the action which our wallet does. Atomicity means a crash in the middle never leaves a debit without its credit. Everything is saved together or rolled back.
- **Example from OnceWallet:** The debit succeeds, the server crashes before the ledger entry is written, and the whole thing is rolled back, so no money is lost.
- **What I'm not sure about:** 

## Ledger: append-only, balance derived
- **Written:** 2026-12-15 | **Last reviewed:**
- **What it is, in my words:** A record of every money movement. Rows are only added, never edited or deleted, and a mistake is fixed by adding a correcting row. The balance isn't stored, it's the sum of the entries.
- **Why it's needed (the problem it fixes):** A single balance column can be overwritten with no trace. A ledger keeps the full history, so a mismatch can be found.
- **Example from OnceWallet:** Add ₹500 gives an entry of +500. Pay ₹300 gives an entry of -300. The balance is 200, worked out from the entries.
- **What I'm not sure about:** Implementation part 

## Top-up states (PENDING, SUCCESS, FAILED) and why we don't credit without confirmation
- **Written:** 2026-12-15 | **Last reviewed:**
- **What it is, in my words:** A top-up is PENDING while we wait for the bank, SUCCESS once the bank confirms, and FAILED if the bank denies or retries run out. The wallet balance changes only on SUCCESS.
- **Why it's needed (the problem it fixes):** The bank's reply can be lost. Crediting early would let the user spend money we never received, while waiting only costs a delay. If there's no reply, we ask the bank using our own ID and retry a limited number of times with the same ID.
- **Example from OnceWallet:** A ₹500 top-up gets no reply. The status check says the bank never saw it. Retries run out, the top-up becomes FAILED, and the balance stays the same.
- **What I'm not sure about:** Implementation part

## Host port versus container port
- **Written:** 2026-12-15 | **Last reviewed:**
- **What it is, in my words:** In "3307:3306", the left number is the port on my laptop and the right is the port MySQL listens on inside the container (fixed by the software).
- **Why it's needed (the problem it fixes):** Only one program can use a port on my laptop, so I pick a free one on the left, and the container keeps its own.
- **Example from OnceWallet:** Spring connects to 127.0.0.1:3307 and Docker forwards it to 3306 in the container. When I wrote 3308 on the right earlier, nothing was listening there.
- **What I'm not sure about:** How does Docker forward a port?

## Controller → service layering: why the controller stays thin
- **Written:** 2026-12-15 | **Last reviewed:**
- **What it is, in my words:** The controller receives the request and returns the response. The service holds the business logic.
- **Why it's needed (the problem it fixes):** It keeps web handling apart from the money rules, so the rules can be tested and reused without an HTTP request.
- **Example from OnceWallet:** `WalletController.viewBalance` passes the wallet ID to `WalletService.viewBalance` and wraps the result in `WalletBalanceResponse`.
- **What I'm not sure about:** If there is any user specific response, we need to change the way the controller works