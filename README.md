# demo-java-assert

Demonstrates how Java's `assert` keyword behaves differently across environments — assertions fire in `dev` and `staging` (JVM flag `-ea`), but are **silently skipped** in `prod`.

> See also: [demo-go-assert](../demo-go-assert) — the Go equivalent using build tags, where assertions are **compiled out entirely** in prod (stronger than Java).

---

## How Java Assert Works

Java has a built-in `assert` keyword:

```java
assert <condition> : "message if condition is false";
```

- If the condition is `true` → nothing happens
- If the condition is `false` → throws `AssertionError` with the message

**Critically:** assertions are **disabled by default** at runtime. You must explicitly enable them with the `-ea` JVM flag.

```bash
java -ea Main     # assertions ON  (dev/staging)
java Main         # assertions OFF (prod)
```

---

## The Catch

Unlike Go build tags, Java's assert bytecode is **always present** in the `.class` file regardless of environment. The `-ea` flag only controls whether the JVM *executes* the check — not whether it *exists* in the binary.

```
.class file (prod):  assert bytecode present → JVM skips it
.class file (dev):   assert bytecode present → JVM runs it
```

This means zero overhead in prod, but the assertion logic is still shipped.

---

## Project Structure

```
demo-java-assert/
├── Main.java    ← payment demo with assert statements
└── Makefile     ← dev / staging / prod targets
```

---

## The Demo

`Main.java` runs two payment scenarios — a valid one and an intentionally broken one:

```java
// Valid payment
processPayment("Alice", "bob", 100, "CARD");

// Invalid: same from/to, negative amount, unsupported method
processPayment("Charlie", "Charlie", -50, "CASH");
```

`processPayment` guards its invariants with assert:

```java
static void processPayment(String from, String to, double amount, String method) {
    assert from != null && !from.isEmpty() : "fromAccount must not be empty";
    assert to != null && !to.isEmpty()     : "toAccount must not be empty";
    assert !from.equals(to)                : "from and to accounts must be different";
    assert amount > 0                      : "amount must be positive";
    assert method != null                  : "payment method must not be null";
    assert method.equals("CARD") || method.equals("BANK") || method.equals("WALLET")
                                           : "unsupported payment method: " + method;
    // ...
}
```

---

## Running

```bash
make dev       # compile + run with -ea (assertions ON)
make staging   # compile + run with -ea (assertions ON)
make prod      # compile + run without -ea (assertions OFF)
make clean     # remove .class files
```

### Dev / Staging output

```
Running in DEV mode (-ea enabled)
Starting payment demo...
Transferring 100.00 from Alice to bob via CARD
Payment processed successfully.

Attempting second payment (invalid data)...
Exception in thread "main" java.lang.AssertionError: from and to accounts must be different
	at Main.processPayment(Main.java:32)
	at Main.main(Main.java:23)
```

The JVM throws `AssertionError` on the first violated invariant (`from == to`).

### Prod output

```
Running in PROD mode (assertions disabled)
Starting payment demo...
Transferring 100.00 from Alice to bob via CARD
Payment processed successfully.

Attempting second payment (invalid data)...
Transferring -50.00 from Charlie to Charlie via CASH
Second payment processed (assertions were off).
```

All assert checks are skipped — invalid data passes through silently.

---

## When to Use Assert

Assertions are for **internal developer invariants** — things that should *never* happen if your code is correct:

```java
// Good: programmer contract — caller must not pass null
assert user != null : "user must not be null";

// Bad: use proper validation/exception for external input
if (amount <= 0) {
    throw new IllegalArgumentException("Invalid amount: " + amount);
}
```

Rule of thumb:
- **User/external input** → validate and throw a proper exception
- **Programmer mistake / broken contract** → `assert`

---

## Comparison: Java vs Go

| | Java (`assert`) | Go (build tags) |
|---|---|---|
| Assert in prod binary | Yes — bytecode present, skipped | No — not compiled in at all |
| Runtime overhead in prod | Near-zero (check skipped) | Zero |
| Enable/disable | JVM `-ea` flag | `-tags dev` / `-tags staging` |
| Granularity | Per-class or JVM-wide | Per build tag |
| Triggered by | `AssertionError` | `panic` |
| Binary proof | Not possible | `strings binary \| grep "assertion failed"` |
