## Idempotency key
- **Written:** 2026-12-09 | **Last reviewed:** 
- **What it is, in my words:** 
  - Client: creates the key once, before the first attempt, and reuses it on every retry.
  - Server: Stores the key and the result, with **UNIQUE** on the key. The three states are not seen, in progress, completed.
  - Keys are kept for a retention window (longer than the longest client retry), then cleaned up. The ledger entry stays forever
- **Why it's needed (the problem it fixes):** To make retries safe: Avoiding duplication, when multiple requests are attempted, all of them receive the same response.
- **Example from OnceWallet:** Kumar taps Pay ₹700, the phone creates key K1, the network drops as it is raining, the phone retries with K1, and the server sees K1 and returns the stored result as it is same transaction, so ₹700 is deducted once.
- **What I'm not sure about:** How we are going to completely implement it?