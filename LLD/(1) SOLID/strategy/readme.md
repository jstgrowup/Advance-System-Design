# Strategy Pattern: Notes

## The Problem: Code Duplication

The issue is code duplication. Let's say we have the same refund logic for two cards. Then what?

- MasterCard and, let's say, Rupay have the same refund logic.
- The Strategy pattern is the answer.

## Problem Walkthrough

### Adding a UPI method

- If we want to add the UPI method in the `CreditCard` class, but not all the credit cards support UPI:
  - The rest of the methods will be overridden.
  - If tomorrow, just like Rupay, we want the `upiMethod()` in the MasterCard, we will be duplicating the functions.
  - This is wrong.
  - This is a common copy-paste logic.

### Refund

- Similarly, we have refund. Let's say Visa supports refund, and all the cards support refund, only Diners doesn't.
- We can't put the method in the base abstract class either. In that case we need to override it in all the places, and Diners will throw an exception.

### Solution so far

- We will have an interface (class) for `UPICompatible` and another for `RefundCompatible`.
- Now Rupay will implement the `UPICompatible` interface, and similarly Visa will implement the `RefundCompatible` interface.

### Problem again

- `doRefund()` can't be very, very different, and there will be abstraction in the refund as well.
- The refund logic in a credit card can be custom and can have different possible implementations.
- Things become more interesting if we consider that there is a group of CCs which support one type of refund algorithm, and then there is another group of CCs which support a different algorithm.
- Let's say Visa and MasterCard support the same-instrument refund, and Amex and Rupay support the wallet refund.
- The `doRefund()` method in the Visa and MasterCard classes will be end to end the same, and the `doRefund()` method in the Rupay and Amex classes will be end to end the same.
- Why? Because Visa and MasterCard support the exact same algorithm, and Rupay as well as Amex support the exact same algorithm.
- This is a classic case of code duplication.

### Resolving the duplication

- The most fundamental way to resolve it is by writing functions.
- Because functions help us to implement the DRY principle.
- Now, where should that common function reside?
- The issue is that in Java we have to write it in some class.
- We can't write it in a Visa or MasterCard or any card class.
- So the ideal way is that we put these functions into the ...
- Classes can represent behaviours.
- There will be two separate classes, one for the ...

> 💡 **Added explanation:** The notes stop mid-sentence here. In this repo the common functions go into one small class per way of refunding (`strategies/refund/`), all behind a `RefundStrategy` interface. See `../interface_segregation/example1/best/`.

## Examples
Interview-style problem + better (Strategy) versions, each with its own readme:
- `example1/` Payment methods: checkout with if/else on payment type becomes a `PaymentStrategy`.
- `example2/` Pricing / discount rules: discount by customer type, runtime swap and a lambda strategy.
- `example3/` Ride fare: switch on vehicle type becomes a `FareStrategy` per vehicle (plus shipping cost note).
- `example4/` Parking lot pricing: hourly / flat / weekend, picked by vehicle or time and swapped at runtime.
