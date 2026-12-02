# LLD Revision Guide

A single place to revise everything in the `LLD` folder: SOLID principles, Dependency Inversion, design patterns (Prototype, Builder), interview questions, and the Java notes and labs.

**How to read this guide**

- Every point from your notes is here, regrouped under clear headings and written in simpler words.
- Each section starts with a **Quick recap**. Read only the recaps for a fast revision, or read the full section for the details.
- > 💡 **Added explanation:** blocks are short extras that are _not_ in your notes. They are only there to help understanding.
- > 💡 **Added explanation (diagram):** blocks hold flow, class and sequence diagrams (Mermaid). They show as pictures on GitHub and in VS Code's markdown preview.
- > ⚠️ **Check this:** blocks mark places where the notes are unfinished, unclear, or look wrong. The original wording is kept, so nothing is lost.
- All of these are also listed at the end in [Notes to Double Check](#notes-to-double-check).

---

## Table of Contents

1. [SOLID Principles](#1-solid-principles)
   - [1.1 Overview and Java Cheat Sheet](#11-overview-and-java-cheat-sheet)
   - [1.2 Single Responsibility Principle (SRP)](#12-single-responsibility-principle-srp)
   - [1.3 Open/Closed Principle (OCP)](#13-openclosed-principle-ocp)
   - [1.4 Liskov Substitution Principle (LSP)](#14-liskov-substitution-principle-lsp)
   - [1.5 Interface Segregation Principle (ISP)](#15-interface-segregation-principle-isp)
   - [1.6 LSP and ISP Together](#16-lsp-and-isp-together)
   - [1.7 Strategy Pattern](#17-strategy-pattern)
   - [1.8 Quick Checklist and Where the Examples Live](#18-quick-checklist-and-where-the-examples-live)
2. [Dependency Inversion](#2-dependency-inversion)
   - [2.1 The Principle](#21-the-principle)
   - [2.2 Example 1: Order Service and Database](#22-example-1-order-service-and-database)
   - [2.3 Example 2: Expensive Object Creation (Prototype Pattern)](#23-example-2-expensive-object-creation-prototype-pattern)
   - [2.4 Example 3: Expense Policy Rules Engine](#24-example-3-expense-policy-rules-engine)
   - [2.5 Example 4: Notification Service (Interview Style)](#25-example-4-notification-service-interview-style)
   - [2.6 Example 5: Light Switch (Interview Style)](#26-example-5-light-switch-interview-style)
3. [Prototype Pattern](#3-prototype-pattern)
   - [3.1 The Problem](#31-the-problem)
   - [3.2 Solutions](#32-solutions)
4. [Builder Pattern](#4-builder-pattern)
   - [4.1 The Problem](#41-the-problem)
   - [4.2 Solution 2: Validate in the Constructor](#42-solution-2-validate-in-the-constructor)
   - [4.3 Solution 3: Multiple Constructors](#43-solution-3-multiple-constructors)
   - [4.4 Solution 4: Group the Params and Introduce a Builder](#44-solution-4-group-the-params-and-introduce-a-builder)
   - [4.5 Solution 5: Add a `build()` Method (Slightly Fancy)](#45-solution-5-add-a-build-method-slightly-fancy)
   - [4.6 Solution 6: Return the Builder from the Setters (Slightly Better)](#46-solution-6-return-the-builder-from-the-setters-slightly-better)
   - [4.7 Solution 7: Protect the `User` Constructor (Unfinished)](#47-solution-7-protect-the-user-constructor-unfinished)
5. [Interview Questions](#5-interview-questions)
   - [5.1 What the Interview Looks Like](#51-what-the-interview-looks-like)
   - [5.2 Types of Problems](#52-types-of-problems)
   - [5.3 What the Code Should Look Like and Interview Tips](#53-what-the-code-should-look-like-and-interview-tips)
   - [5.4 Requirement Analysis](#54-requirement-analysis)
   - [5.5 Design Approach and the Repository Layer](#55-design-approach-and-the-repository-layer)
   - [5.6 Layers and Other Points](#56-layers-and-other-points)
   - [5.7 Q. Design Splitwise](#57-q-design-splitwise)
6. [Java](#6-java)
   - [6.1 Java Foundation Notes](#61-java-foundation-notes)
   - [6.2 Java Labs: Java](#62-java-labs-java)
   - [6.3 Java Labs: OOPS](#63-java-labs-oops)
7. [Notes to Double Check](#notes-to-double-check)
8. [Glossary](#glossary)

---

## The Big Picture

```text
LLD
├── 1. SOLID Principles      -> five rules for clean classes (SRP, OCP, LSP, ISP) plus the Strategy pattern
├── 2. Dependency Inversion  -> depend on abstractions, not on concrete classes
├── 3. Prototype Pattern     -> create objects by copying an existing one
├── 4. Builder Pattern       -> build complex objects step by step
├── 5. Interview Questions   -> what an LLD interview looks like, how to analyse requirements, layers, and a Splitwise example
└── 6. Java                  -> Java foundation notes and the Java and OOPS practice labs
```

---

# 1. SOLID Principles

> **Quick recap**
>
> - **SRP:** a class has one, and only one, reason to change. The smell is a "monster class" that does many unrelated jobs.
> - **OCP:** add new behaviour by adding code, not by editing working code. The smell is an `if/else` or `switch` on a type that grows with every new type.
> - **LSP:** a child must work anywhere its parent is used. The smell is a child that throws, or breaks a rule the parent promised.
> - **ISP:** don't force a class to have methods it doesn't need. The smell is a method that only throws `"not supported"`, or an empty method.
> - **Strategy:** put each way of doing a job in its own class and swap them. The smell is the same logic copy-pasted in many classes.
> - **DIP** (the D in SOLID) is only started here and lives in `(2) Dependency Inversion`. Strategy is the first design pattern in the course.
> - The course connects them: SRP is not always enough, so OCP. Inheritance must be safe, so LSP. Don't over-promise, so ISP. The duplication problem that is left leads to Strategy.
> - Every topic has `problem/` (the bad design) and `better/` (the fix) example folders, plus interview-style readmes with follow-up questions.

## 1.1 Overview and Java Cheat Sheet

### What is covered

| Topic | Type | Status |
|---|---|---|
| **S** - Single Responsibility Principle (SRP) | SOLID principle | Covered |
| **O** - Open/Closed Principle (OCP) | SOLID principle | Covered |
| **L** - Liskov Substitution Principle (LSP) | SOLID principle | Covered |
| **I** - Interface Segregation Principle (ISP) | SOLID principle | Covered |
| **D** - Dependency Inversion Principle (DIP) | SOLID principle | Started, see `(2) Dependency Inversion` |
| **Strategy** | Design pattern | Covered (the first design pattern in the course) |

- Strategy is the only design pattern covered in this part.
- Later patterns: `(3) Prototype-pattern` and `(4) Builder-pattern` (folders `builder_v1` to `builder_v6`).
- All examples are in Java.

### The big picture

| | One-line meaning | The smell that tells you it's broken |
|---|---|---|
| **SRP** | A class has one, and only one, reason to change. | A "monster class" that does many unrelated jobs. |
| **OCP** | Add new behaviour by adding code, not by editing working code. | An `if/else` or `switch` on a type that grows with every new type. |
| **LSP** | A child must work anywhere its parent is used. | A child that throws, or breaks a rule the parent promised. |
| **ISP** | Don't force a class to have methods it doesn't need. | A method that just throws `"not supported"`, or an empty method. |
| **Strategy** | Put each way of doing a job in its own class and swap them. | The same logic copy-pasted in many classes. |

How the course connects them:

```text
SRP  ->  "SRP is not always enough"  ->  OCP  ->  LSP (inheritance must be safe)
                                                    ->  ISP (don't over-promise)
                                                         ->  duplication problem  ->  Strategy
```

> 💡 **Added explanation (diagram):** the order of the topics.
>
> ```mermaid
> flowchart LR
>   A["SRP"] -->|"SRP is not always enough"| B["OCP"]
>   B --> C["LSP: inheritance must be safe"]
>   C --> D["ISP: don't over-promise"]
>   D --> E["Duplication problem"]
>   E --> F["Strategy"]
> ```

### Java quick cheat sheet

You don't need to know Java to follow the examples. The few Java features used here:

| Java feature | What it is |
|---|---|
| `interface X { void run(); }` / `class A implements X` | A contract the compiler enforces. A class can implement many interfaces. |
| `abstract class` with `abstract void run();` | A parent that can't be created directly. Children must implement the abstract methods. |
| `@Override` | Compiler checks that the parent really has that method. |
| `System.out.println(x)` | Print a line. |
| `throw new IllegalArgumentException("x")` / `UnsupportedOperationException("x")` | Throw an error. |
| `int x = 5;` `final String name = "a";` | Types are written out. `final` = can't be reassigned. |
| `List<Integer> list = List.of(1, 2, 3);` | An immutable list. Use `new ArrayList<>(...)` for a mutable one. |
| `for (int x : xs)` | For-each loop. |
| `(a, b) -> a - b` | Lambda. |
| `private` | Hides a field or method from other classes. |
| `package` at the top, `import` for other packages | How files find each other. |
| `public static void main(String[] args)` | The entry point of a program. |

Three rules worth knowing:

1. **One public class per file, and the file name must match it** (`Main.java` holds `public class Main`). That is why the Java files in this repo are named like the class, for example `AmexCreditCard.java`.
2. **Everything is typed.** A method that takes a `double` can't be given a `String`. Mistakes show up when compiling, not when the program runs.
3. **Every class that is not `public` can sit in the same file.** The Java blocks in the notes put several small classes in one file so each example is self-contained.

**Running the Java blocks:** save a block as `Main.java` and run `java Main.java` (Java 11 or newer, no separate compile step).

- The first class in the file must be the one with `main`, which is why `Main` comes first in every block.
- Java 17+ is needed for the `record` in the sorting example.

**Running the repo examples:** each interview readme gives a run command, shown here for `strategy/example1`. Run it from the `(1) SOLID` folder. The other examples follow the same pattern.

```bash
javac -d out strategy/example1/problem/*.java strategy/example1/better/*.java
java -cp out strategy.example1.problem.Main
java -cp out strategy.example1.better.Main
```

## 1.2 Single Responsibility Principle (SRP)

### Definition

**Robert C. Martin:** *A class should have one, and only one, reason to change.*

- In plain words: each class does one job.
- If two different people or concerns could ask you to change the same class (pricing rules *and* print layout *and* the database), the class has too many responsibilities.
- The course calls a class like that a **monster class** (often also called a "god class").

### Example: an invoice that does everything

Three reasons to change in one class: pricing, print format and storage.

```java
import java.util.List;

public class Main {
    public static void main(String[] args) {
        new Invoice(List.of(10.0, 20.0)).print();
    }
}

class Invoice {
    private final List<Double> prices;

    Invoice(List<Double> prices) {
        this.prices = prices;
    }

    double total() { // pricing rules change
        double sum = 0;
        for (double price : prices) {
            sum += price;
        }
        return sum;
    }

    void print() { // print format changes
        System.out.println("Invoice total: " + total());
    }

    void save() { // storage changes
        System.out.println("saved to database");
    }
}
```

Split it so each class has one reason to change:

```java
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Invoice invoice = new Invoice(List.of(10.0, 20.0));
        new InvoicePrinter().print(invoice);
        new InvoiceRepository().save(invoice);
    }
}

class Invoice {
    private final List<Double> prices;

    Invoice(List<Double> prices) {
        this.prices = prices;
    }

    double total() {
        double sum = 0;
        for (double price : prices) {
            sum += price;
        }
        return sum;
    }
}

class InvoicePrinter {
    void print(Invoice invoice) {
        System.out.println("Invoice total: " + invoice.total());
    }
}

class InvoiceRepository {
    void save(Invoice invoice) {
        System.out.println("saved to database");
    }
}
```

> 💡 **Added explanation (diagram):** one class split into one class per reason to change.
>
> ```mermaid
> flowchart LR
>   subgraph Before
>     B["Invoice: total, print, save"]
>   end
>   subgraph After
>     I["Invoice: total"]
>     P["InvoicePrinter: print"]
>     R["InvoiceRepository: save"]
>   end
>   Before --> After
> ```

### How to spot it

- Ask "what would make me open this class?" and get more than one answer.
- A class name with "Manager", "Handler" or "Util" that keeps growing.
- Methods that use completely different sets of fields or dependencies.

### Good to know

- SRP is not only for classes. A function that validates, computes *and* saves has the same problem. Split it into smaller functions.
- It applies on the frontend too. A component that fetches data, formats it and renders it can be split into a hook (fetching), a helper (formatting) and a plain component (rendering).
- "One responsibility" is about one *reason to change*, not "one method". An `Employee` class with getters and setters is still a single responsibility: holding employee data.

### Examples in the repo

- **Employee** (`single_responsibility/example1`)
  - The problem is one class that holds data, computes salary, prints reports and saves (`problem/Employee.java`).
  - `better/` splits it into `Employee` (data), `EmployeeSalary`, `EmployeePerformance` and `EmployeeRepository`.
- **UserManager** (`single_responsibility/example2`)
  - The problem mixes validation, CRUD and activity logging (`problem/UserManager.java`).
  - In `better/` the logging moves into `ActivityLogger.java`.
  - Each folder has a `Main.java` you can run.
- **Interview examples:** `example5` (an `Invoice` that calculates, prints and saves) and `example6` (a library service that mixes borrowing rules, fines and email). Each has `problem/`, `better/` and a readme with the interview question and follow-ups.

#### Interview example 5: Invoice

- **Question:** "Design an `Invoice` class that holds line items, calculates the total with tax, prints itself and saves itself to the database. Now tell me what is wrong with your design."
- **What is wrong:** a class should have only one reason to change, and `Invoice` has three: calculation (tax/discount rules), presentation (`print`) and persistence (`saveToDatabase`).
  - A tax change, a new print format and a DB migration all edit the same file.
  - You cannot unit test the maths without printing/DB code attached.
- **Fix:** split by responsibility (see `better/`).
  - `Invoice` + `LineItem`: data only.
  - `InvoiceCalculator`: tax and total.
  - `InvoicePrinter`: output format.
  - `InvoiceRepository`: storage.
- **Follow-up questions:**
  - *Does SRP mean one method per class?* No, one reason to change (one actor/stakeholder), not one method.
  - *Where would a PDF printer go?* A new class (e.g. `PdfInvoicePrinter`). Extract an `InvoicePrinter` interface if there are several.
  - *Is it OK to keep `calculateTotal()` inside Invoice?* Only if the rule is a stable part of the invoice data. Tax rules change for business reasons, so keep them separate.

#### Interview example 6: Library lending

- **Question:** "Design a library system. `LibraryService` lets members borrow books, calculates late fines on return and emails the member. Review this design."
- **What is wrong:** `LibraryService` changes for three different reasons.
  - Borrowing rules (max books), fine calculation (price per day) and e-mail sending are all inside one class.
  - Business rules are coupled to an infrastructure detail (SMTP), so testing fines triggers e-mails.
  - Many people edit the same file for unrelated tickets.
- **Fix:**
  - `BorrowingPolicy`: who can borrow.
  - `FineCalculator`: fine maths (pure, easy to test).
  - `EmailNotifier`: sending messages.
  - `LibraryService`: only orchestrates the workflow and receives the others via its constructor.
- **Follow-up questions:**
  - *Isn't `LibraryService` still doing a lot?* It has one job, coordination. The decisions live in the collaborators.
  - *How would you add SMS?* Extract a `Notifier` interface and add `SmsNotifier` (also touches Open/Closed and Dependency Inversion).
  - *How do you test fines?* Call `FineCalculator.fineFor(5)` directly. No mail, no member needed.

> 💡 **Added explanation (diagram):** `LibraryService` only coordinates the other classes.
>
> ```mermaid
> flowchart LR
>   L["LibraryService: orchestrates"] --> B["BorrowingPolicy: who can borrow"]
>   L --> F["FineCalculator: fine maths"]
>   L --> E["EmailNotifier: sends messages"]
> ```

## 1.3 Open/Closed Principle (OCP)

### Definition

**Bertrand Meyer, popularised by Robert C. Martin:** *Software entities should be open for extension but closed for modification.*

- In plain words: when a new requirement arrives, you should be able to add new code instead of editing code that already works and is already tested.
- This is the course's "SRP is not always enough" moment: a class can have a single responsibility and still need editing every time a new variant shows up.
- A general tip from the notes: it is a good idea to depend on abstractions rather than concrete classes.

### Example: discounts

Every new customer type means editing this function:

```java
public class Main {
    public static void main(String[] args) {
        System.out.println(applyDiscount("vip", 100)); // 80.0
    }

    static double applyDiscount(String customerType, double amount) {
        switch (customerType) {
            case "regular":
                return amount * 0.95;
            case "vip":
                return amount * 0.8;
            default:
                throw new IllegalArgumentException("unknown customer type");
        }
    }
}
```

Make each discount its own class behind the same method. The checkout never changes:

```java
public class Main {
    public static void main(String[] args) {
        System.out.println(checkout(100, new VipDiscount()));     // 80.0
        System.out.println(checkout(100, new StudentDiscount())); // 90.0
    }

    // depends on the Discount interface, not on a concrete type
    static double checkout(double amount, Discount discount) {
        return discount.apply(amount);
    }
}

interface Discount {
    double apply(double amount);
}

class RegularDiscount implements Discount {
    public double apply(double amount) {
        return amount * 0.95;
    }
}

class VipDiscount implements Discount {
    public double apply(double amount) {
        return amount * 0.8;
    }
}

// New requirement: student discount. Add a class, edit nothing that exists.
class StudentDiscount implements Discount {
    public double apply(double amount) {
        return amount * 0.9;
    }
}
```

> 💡 **Added explanation (diagram):** the checkout depends only on the `Discount` interface.
>
> ```mermaid
> classDiagram
>   Discount <|.. RegularDiscount
>   Discount <|.. VipDiscount
>   Discount <|.. StudentDiscount
>   Main --> Discount : uses
> ```

### How to check if your code follows OCP

Ask: *"If a new type or option arrives tomorrow, which existing files do I have to open?"*

- If the answer is "the same class or function again", it's closed for extension.
- Smells: an `if/else` or `switch` on a type string or enum, `instanceof` chains, a method that has to list every variant.

### Good to know

- Depend on an abstraction (a shared method or interface), not on concrete types. The sender in the repo's notification example takes a list of `Notification` objects and doesn't care which kinds.
- You can't be closed against everything. Pick the changes that are *likely* (new notification channels, new customer types) and design for those.
- The Strategy pattern, later in these notes, is one of the main tools for getting OCP.

### Examples in the repo

- **Notifications**
  - The problem has a `switch` on the type, so every new channel edits `NotificationSender` (`single_responsibility/example4/problem/NotificationSender.java`).
  - The `open_close/example4/better/` version has a `Notification` interface and one class per channel, so `NotificationSender` never changes.
- **Chess** (`open_close/example1`)
  - It starts from one `ChessPiece` class meant to handle every piece with an `if (name == 'R') ... else if (name == 'B') ...` chain, which is the same OCP smell (see the comments in `problem/ChessPieceDraft.java`).
  - Making each piece its own subclass fixes it.
- **Interview examples:** `example5` (shape area calculator) and `example6` (report exporter with a `switch` on format). Adding Triangle or XML means editing the old code in `problem/` and only adding a class in `better/`.

> ⚠️ **Check this:** the notification *problem* lives in `single_responsibility/example4/problem`, while its fix lives in `open_close/example4/better`, so the two halves sit in different principle folders (the notes mention this in "Where the examples live").

#### Interview example 5: Shape area calculator

- **Question:** "Write an `AreaCalculator` that returns the area of a Circle or a Rectangle. Now the product team wants Triangle, then Hexagon. What happens to your code?"
- **What is wrong:** software should be open for extension, closed for modification.
  - `AreaCalculator` has an `if / else if` chain on the shape type. Each new shape means editing it.
  - Shapes share no common type, so the calculator must check `instanceof` for each.
  - A forgotten branch fails at runtime ("Unknown shape"), not at compile time.
  - Every edit risks breaking shapes that already worked.
- **Fix:** introduce `Shape { double area(); }`.
  - Each shape implements its own area. `AreaCalculator` just calls `shape.area()` (polymorphism).
  - Adding `Triangle` is one new file in `better/`, with zero edits to existing classes.
- **Follow-up questions:**
  - *Where did the if/else go?* Into the type system. The JVM picks the right `area()` at runtime (dynamic dispatch).
  - *Is the OCP ever acceptable to break?* For a tiny, stable set of cases a `switch` is fine. Abstract when you see the second or third variant.
  - *Could a sealed interface do this?* Yes, and an exhaustive `switch` gives compile-time safety when the set is closed. The interface fits better when others must add shapes.

#### Interview example 6: Report exporter

- **Question:** "Build a `ReportExporter` that can export a report as PDF, CSV or JSON. Next sprint the client wants XML. How easily can your design handle that?"
- **What is wrong:** adding behaviour should not require modifying working code.
  - `export(report, format)` is a `switch` on a format string. XML means editing that method.
  - One class knows every format, so any change risks breaking the others.
  - A typo in the format string is only caught at runtime.
- **Fix:** define `Exporter { String export(Report report); }` and give each format its own class (`PdfExporter`, `CsvExporter`, `JsonExporter`).
  - `XmlExporter` is added as a new file in `better/`.
  - The existing exporters are untouched and only the wiring in `Main` gains one line.
- **Follow-up questions:**
  - *Where does the choice of format happen now?* At the composition root (here a `Map` in `Main`). The exporters hold no switch.
  - *Which patterns is this?* Strategy (interchangeable algorithms), often paired with a factory/registry.
  - *Doesn't the registry still change?* Yes, but it is one wiring line, not logic inside tested classes. With DI or `ServiceLoader` even that is automatic.

> 💡 **Added explanation (diagram):** adding a new shape or format is a new class only.
>
> ```mermaid
> flowchart TD
>   A["Shape / Exporter interface"] --> B["Existing classes: untouched"]
>   A --> C["New class: Triangle or XmlExporter"]
> ```

## 1.4 Liskov Substitution Principle (LSP)

### Definition

**Barbara Liskov:** *Objects of a subclass should be replaceable for objects of the parent class without breaking the program.*

- In plain words: if code works with a `Parent`, it must keep working when you hand it any `Child`, **as-is**, with no special cases.
- A child may add behaviour, but it must keep every promise the parent made.

### The rules of thumb

- **Don't make the input stricter.** If the parent accepts any number, the child can't start rejecting some.
- **Don't make the result weaker.** If the parent guarantees something afterwards, the child must too.
- **Don't throw where the parent doesn't.** "Not supported" in an override is the classic violation.
- **Keep the parent's invariants.** The parent's rules about its own state must still hold.

### Example 1: Rectangle and Square (the classic)

A square *is a* rectangle in maths, but not in code:

```java
public class Main {
    public static void main(String[] args) {
        System.out.println(stretch(new Rectangle(1, 1))); // 10
        System.out.println(stretch(new Square(1)));       // 4  <- surprise, LSP broken
    }

    // Written against Rectangle: "set width 5, height 2 -> area 10"
    static int stretch(Rectangle rect) {
        rect.setWidth(5);
        rect.setHeight(2);
        return rect.area();
    }
}

class Rectangle {
    protected int w;
    protected int h;

    Rectangle(int w, int h) {
        this.w = w;
        this.h = h;
    }

    void setWidth(int w) { this.w = w; }

    void setHeight(int h) { this.h = h; }

    int area() { return w * h; }
}

class Square extends Rectangle {
    Square(int side) {
        super(side, side);
    }

    @Override
    void setWidth(int w) { // keeps itself square...
        this.w = w;
        this.h = w;
    }

    @Override
    void setHeight(int h) { // ...but changes the other side too
        this.w = h;
        this.h = h;
    }
}
```

`Square` can't stand in for `Rectangle`. The fix is to stop saying "a square is a rectangle" and share only what's true for both:

```java
import java.util.List;

public class Main {
    public static void main(String[] args) {
        List<Shape> shapes = List.of(new Rectangle(5, 2), new Square(3));
        for (Shape shape : shapes) {
            System.out.println(shape.area()); // 10, 9: any Shape works the same way
        }
    }
}

abstract class Shape {
    abstract int area();
}

class Rectangle extends Shape {
    private final int w;
    private final int h;

    Rectangle(int w, int h) {
        this.w = w;
        this.h = h;
    }

    @Override
    int area() { return w * h; }
}

class Square extends Shape {
    private final int side;

    Square(int side) {
        this.side = side;
    }

    @Override
    int area() { return side * side; }
}
```

> 💡 **Added explanation (diagram):** the broken hierarchy and the fix.
>
> ```mermaid
> classDiagram
>   Rectangle <|-- SquareBad
>   Shape <|-- RectangleGood
>   Shape <|-- SquareGood
> ```

### Example 2: the bird that can't fly

```java
import java.util.List;

public class Main {
    public static void main(String[] args) {
        List<Bird> birds = List.of(new Bird(), new Penguin());
        for (Bird bird : birds) {
            try {
                bird.fly();
            } catch (UnsupportedOperationException e) {
                System.out.println("LSP smell -> " + e.getMessage());
            }
        }
    }
}

class Bird {
    void fly() {
        System.out.println("flying");
    }
}

class Penguin extends Bird {
    @Override
    void fly() { // breaks the parent's promise
        throw new UnsupportedOperationException("penguins can't fly");
    }
}
```

Fix: don't promise flying to birds that can't. Put `fly()` only where it's true:

```java
public class Main {
    public static void main(String[] args) {
        new Sparrow().fly();
        new Penguin().eat();
    }
}

class Bird {
    void eat() {
        System.out.println("eating");
    }
}

class FlyingBird extends Bird {
    void fly() {
        System.out.println("flying");
    }
}

class Sparrow extends FlyingBird {
}

class Penguin extends Bird { // no fly() at all
}
```

> 💡 **Added explanation (diagram):** `fly()` moves down to `FlyingBird`.
>
> ```mermaid
> classDiagram
>   Bird <|-- FlyingBird
>   Bird <|-- Penguin
>   FlyingBird <|-- Sparrow
> ```

### How to spot it

- An override that throws, or silently does nothing.
- `if (x instanceof Penguin)` checks sprinkled in code that is supposed to handle any `Bird`.
- A child that tightens what it accepts (a Pawn that rejects a backwards move while the parent `move()` accepts anything).

### Examples in the repo

- **Chess**
  - In the `open_close/example1/problem/ChessPiece.java` version, `Pawn.move()` throws on a backward move, so code holding a `ChessPiece` can crash.
  - The `better/ChessPiece.java` version returns `true` or `false` instead of throwing.
  - Run each folder's `Main.java` to see it.
- **Credit cards:** in `interface_segregation/example1/problem/`, `Rupay.intlPayment()` and `Diners.doRefund()` throw, so they can't replace the parent.
- **Interview examples:** `liskov_substitution/example1` (a bird that can't fly) and `liskov_substitution/example2` (Rectangle and Square). Each readme covers the "is-a vs behaves-as" follow-up.

#### Interview example 1: Bird that can't fly

- **Question:** "You model `Bird` with a `fly()` method. Now add `Ostrich` and `Penguin`. What goes wrong, and how would you design it?"
- **What is wrong:** anywhere a `Bird` is expected, any subclass must work without surprises.
  - `Bird` promises `fly()`. `Ostrich` throws and `Penguin` silently does nothing, so code written against `Bird` crashes or misbehaves.
  - The subclass weakens the postcondition ("the bird is flying afterwards").
  - The hierarchy modelled "is-a" in the real world but not "behaves-as".
- **Fix:** keep only what every bird can do in `Bird` (`eat()`).
  - Put `fly()` in a separate `Flyable` interface that only `Sparrow` implements.
  - Code that needs flying asks for `Flyable`, so an `Ostrich` cannot even be passed (caught at compile time).
- **Follow-up questions:**
  - **Is-a vs behaves-as?** Inheritance must follow behavior the caller relies on, not real-world taxonomy.
  - **Which design-by-contract rules does a subclass obey?** Preconditions cannot be strengthened, postconditions cannot be weakened, invariants must be kept, and no new checked exceptions.
  - **Is throwing `UnsupportedOperationException` an acceptable fix?** No, it only moves the failure to runtime and forces callers to use `instanceof`/try-catch.
  - **Which other principle is nearby?** ISP: a fat `Bird` with `fly()` is also an interface that is too wide.

> ⚠️ **Check this:** in the main notes the bad `Penguin` throws, but in this example `Ostrich` throws and `Penguin` does nothing. Both are real LSP breaks. The example folder shows the "silent" kind on purpose.

#### Interview example 2: Rectangle / Square

- **Question:** "A square is a rectangle, so `Square extends Rectangle`. Is that a good design? What can go wrong?"
- **What is wrong:** `Rectangle` has an implicit contract: after `setWidth(w)` the width is `w` and the height is unchanged.
  - `Square` overrides the setters to change both sides.
  - A method taking a `Rectangle` that sets width 5 and height 4 expects area 20 but gets 16 for a `Square`.
  - The subclass breaks the parent's postcondition.
- **Fix:** do not inherit.
  - Make `Shape` (with `area()`) the common type and let `Rectangle` and `Square` be immutable siblings.
  - With no setters there is no mutation contract to violate.
- **Follow-up questions:**
  - **Is-a vs behaves-as?** A square is-a rectangle in maths, but a mutable `Square` does not behave like a mutable `Rectangle`. Inheritance must follow behavior.
  - **Which contract rule is broken?** The postcondition of `setWidth` ("height unchanged") is weakened, and the invariant "width and height are independent" is not kept.
  - **Could we keep inheritance?** Only if the type is immutable and no caller relies on independent sides. A shared `Shape` interface is simpler and safer.

## 1.5 Interface Segregation Principle (ISP)

### Definition

**Robert C. Martin:** *No client should be forced to depend on methods it does not use.*

- In plain words: many small, specific contracts are better than one big, general one.
- A class should only have to deal with the behaviour that makes sense for it.

### Example: a printer and a scanner

One fat contract for every machine:

```java
public class Main {
    public static void main(String[] args) {
        try {
            new OldPrinter().scan();
        } catch (UnsupportedOperationException e) {
            System.out.println("ISP smell -> " + e.getMessage());
        }
    }
}

abstract class Machine {
    abstract void print();

    abstract void scan();

    abstract void fax();
}

class OldPrinter extends Machine {
    @Override
    void print() {
        System.out.println("printing");
    }

    @Override
    void scan() { // forced to have this
        throw new UnsupportedOperationException("OldPrinter can't scan");
    }

    @Override
    void fax() { // and this
        throw new UnsupportedOperationException("OldPrinter can't fax");
    }
}
```

`OldPrinter` is *forced* to carry `scan()` and `fax()`, so the only thing it can do is throw.

Split the contract and let each class pick what it supports. In Java this is exactly what `interface` and `implements` are for, because a class can implement as many interfaces as it wants.

```java
public class Main {
    public static void main(String[] args) {
        new BasicPrinter().print(); // no scan() exists, nothing to fake
        new OfficeMachine().scan();
    }
}

interface Printable {
    void print();
}

interface Scannable {
    void scan();
}

class BasicPrinter implements Printable {
    public void print() {
        System.out.println("BasicPrinter printing");
    }
}

class OfficeMachine implements Printable, Scannable { // opts in to both
    public void print() {
        System.out.println("OfficeMachine printing");
    }

    public void scan() {
        System.out.println("OfficeMachine scanning");
    }
}
```

> 💡 **Added explanation (diagram):** small interfaces, and each class opts in.
>
> ```mermaid
> classDiagram
>   Printable <|.. BasicPrinter
>   Printable <|.. OfficeMachine
>   Scannable <|.. OfficeMachine
> ```

### How to spot it

- A method that only throws `"not supported"`.
- Empty overrides that exist just to satisfy the parent.
- Adding one feature forces edits to classes that don't care about it.

### Examples in the repo: credit cards

The credit cards in `interface_segregation/example1` are the real-world version of this.

- **`problem/`**
  - `CreditCard` forces `doRefund`, `intlPayment` and `intlPinPayment` on every card.
  - Diners can't refund and Rupay can't pay internationally, so they throw.
  - Start with `problem/CreditCard.java`.
- **`better/`**
  - The parent keeps only swipe, online and tap.
  - Refund, UPI and intl PIN are separate interfaces (`RefundCompatibleCreditCard.java` and friends), and a card opts in with `implements`.
- **Interview examples:** `example2` (multifunction machine) and `example3` (Human and Robot workers).

> 💡 **Added explanation (diagram):** credit cards before and after the split.
>
> ```mermaid
> flowchart LR
>   subgraph Problem
>     P1["CreditCard: swipe, online, tap, refund, intl, intl PIN"]
>   end
>   subgraph Better
>     B1["CreditCard: swipe, online, tap"]
>     B2["RefundCompatibleCreditCard"]
>     B3["UpiCompatibleCreditCard"]
>     B4["IntlPinCompatibleCreditCard"]
>   end
>   Problem --> Better
> ```

#### Interview example 2: Multifunction machine

- **Question:** "You have a `Machine` interface with `print`, `scan`, `fax` and `staple`. A `BasicPrinter` only prints. What is wrong, and how do you redesign it?"
- **What is wrong:** no class should be forced to depend on methods it doesn't use.
  - `BasicPrinter` has to implement `scan`, `fax` and `staple`, so it throws or does nothing.
  - Callers holding a `Machine` can't trust it, which also breaks LSP.
  - Any new method on `Machine` forces a change in every implementer.
- **Fix:** split into small role interfaces: `Printer`, `Scanner`, `Fax`, `Stapler`.
  - `BasicPrinter` implements `Printer` only. `OfficeMachine` implements all four.
  - Methods ask for the smallest interface they need, e.g. `scanContract(Scanner)`.
- **Follow-up questions:**
  - **Can't we just throw `UnsupportedOperationException`?** It hides the problem until runtime. With small interfaces the compiler stops the mistake.
  - **Is one-method-per-interface always right?** No, group methods that always change and are used together (e.g. `Printer` with `print` and `cancel`).
  - **How do you add a new capability?** Add a new interface (e.g. `Emailer`). Existing classes stay untouched (also OCP).

#### Interview example 3: Worker

- **Question:** "A `Worker` interface has `work`, `eat` and `sleep`. Now you need a `Robot` worker. What is the problem and how do you fix it?"
- **What is wrong:** `Robot` is forced to implement `eat()` and `sleep()`, which it doesn't need, so it throws or does nothing.
  - A method like `lunchBreak(List<Worker>)` compiles fine and then crashes at runtime on the robot (an LSP break too).
- **Fix:** split into `Workable`, `Eatable`, `Sleepable`.
  - `HumanWorker` implements all three. `Robot` only `Workable`.
  - Methods take the small interface they need: `lunchBreak(List<? extends Eatable>)` simply cannot receive a robot.
- **Follow-up questions:**
  - **How does ISP relate to LSP?** Fat interfaces push classes to fake or throw methods, which breaks substitutability. Small interfaces avoid that.
  - **Can a class implement many interfaces?** Yes, in Java a class can implement any number of interfaces, so composing small ones is cheap.
  - **How small is small enough?** Split by the clients' needs: if different clients use different subsets of methods, split them.

## 1.6 LSP and ISP Together

They usually show up together and have the same fix.

- A child that has to throw "not supported" is an **LSP** violation (it can't replace the parent).
- The reason it was forced to have that method is an **ISP** violation (the parent promised too much).
- **Fix:** shrink the parent so it promises only what every child can do, and move the extras into optional capabilities.
- That is exactly what `problem/` to `better/` does in `interface_segregation/example1`.

> 💡 **Added explanation (diagram):** one root cause, two symptoms, one fix.
>
> ```mermaid
> flowchart LR
>   A["Parent promises too much: ISP violation"] --> B["Child throws not supported: LSP violation"]
>   B --> C["Fix: shrink the parent, move extras to optional interfaces"]
> ```

## 1.7 Strategy Pattern

### Definition

**Gang of Four:** *Define a family of algorithms, put each in its own class, and make them interchangeable.* The object using them doesn't care which one it has.

- In plain words: when the *same job* can be done in *several ways*, don't hard-code the ways with `if/else` or copy them into each class.
- Make each way a small object with the same method, and give the user of it whichever one it needs.

```text
        uses                 interface
  Context ------------>  Strategy.doJob()
 (Order, Card ...)        /      |       \
                    StrategyA  StrategyB  StrategyC
```

> 💡 **Added explanation (diagram):** the pieces of the pattern.
>
> ```mermaid
> classDiagram
>   Context --> Strategy : uses
>   Strategy <|.. StrategyA
>   Strategy <|.. StrategyB
>   Strategy <|.. StrategyC
> ```

### Example: shipping cost

Before, with a type check that has to be edited for every new option:

```java
public class Main {
    public static void main(String[] args) {
        System.out.println(shippingCost("weight", 3)); // 30.0
    }

    static double shippingCost(String type, double weight) {
        switch (type) {
            case "flat":
                return 50;
            case "weight":
                return weight * 10;
            case "free":
                return 0;
            default:
                throw new IllegalArgumentException("unknown shipping type");
        }
    }
}
```

After, with one class per way of doing it:

```java
public class Main {
    public static void main(String[] args) {
        Order order = new Order(3, new FlatShipping());
        System.out.println(order.shippingCost()); // 50.0

        order.setShipping(new WeightShipping()); // swap at runtime
        System.out.println(order.shippingCost()); // 30.0
    }
}

// The strategy contract
interface ShippingStrategy {
    double cost(Order order);
}

class FlatShipping implements ShippingStrategy {
    public double cost(Order order) {
        return 50;
    }
}

class WeightShipping implements ShippingStrategy {
    public double cost(Order order) {
        return order.getWeight() * 10;
    }
}

class FreeShipping implements ShippingStrategy {
    public double cost(Order order) {
        return 0;
    }
}

class Order {
    private final double weight;
    private ShippingStrategy shipping; // the strategy

    Order(double weight, ShippingStrategy shipping) {
        this.weight = weight;
        this.shipping = shipping;
    }

    double getWeight() {
        return weight;
    }

    void setShipping(ShippingStrategy shipping) {
        this.shipping = shipping;
    }

    double shippingCost() {
        return shipping.cost(this); // delegate, don't decide
    }
}
```

Adding "express shipping" is a new class. `Order` isn't edited.

> 💡 **Added explanation (diagram):** `Order` delegates to whichever strategy it holds.
>
> ```mermaid
> sequenceDiagram
>   participant M as Main
>   participant O as Order
>   participant S as ShippingStrategy
>   M->>O: new Order with FlatShipping
>   M->>O: shippingCost
>   O->>S: cost of this order
>   S-->>O: 50.0
>   M->>O: setShipping with WeightShipping
>   M->>O: shippingCost
>   O->>S: cost of this order
>   S-->>O: 30.0
> ```

### Strategies you already use

`List.sort` takes a *comparison strategy* (a `Comparator`, usually written as a lambda), so you have already used the pattern.

```java
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Main {
    record Item(int price) {}

    public static void main(String[] args) {
        List<Item> items = new ArrayList<>(List.of(new Item(30), new Item(10), new Item(20)));

        Comparator<Item> byPriceAsc = (a, b) -> a.price() - b.price();
        Comparator<Item> byPriceDesc = (a, b) -> b.price() - a.price();

        items.sort(byPriceAsc);
        System.out.println(items); // prices 10, 20, 30
        items.sort(byPriceDesc);
        System.out.println(items); // prices 30, 20, 10
    }
}
```

Use a class when the strategy has state or several methods, and a lambda when it's one action.

### When to use it

- The same logic is copy-pasted across classes (for example two cards that refund the same way).
- You have `if/else` or `switch` on a "type" to choose behaviour.
- You want to change behaviour at runtime.

### Watch out for

- **Hard-wiring the strategy in the constructor** (`this.strategy = new X()`).
  - It works, but the user of the strategy still picks the concrete class, so you can't swap or test it easily.
  - Passing it in (`new Order(3, new FlatShipping())`) is more flexible.
  - This is the Dependency Inversion idea, see `(2) Dependency Inversion`.
- **Too many tiny classes for something that never changes.** If there's only ever one way, you don't need a strategy.

### The course notes: why Strategy (the credit card walkthrough)

**The issue is code duplication.** Say two cards have the same refund logic. What then?

- Master card and, let's say, Rupay have the same refund logic.
- The Strategy pattern is the answer.

#### Problem walkthrough

- Adding a UPI method to the `CreditCard` class when not all the credit cards support UPI:
  - The rest of the methods will be overridden.
  - If tomorrow, just like Rupay, we want the `upiMethod()` in the MasterCard, we will be duplicating the functions.
  - This is wrong, and it is common copy-paste logic.
- Similarly with refund: say Visa supports refund, and all the cards support refund, only Diners doesn't.
  - We can't put the method in the base abstract class either.
  - In that case we need to override it in all the places, and Diners will throw an exception.
- **Solution so far:** an interface (class) for `UPICompatible` and another one for `RefundCompatible`.
  - Rupay implements the `UPICompatible` interface.
  - Visa implements the `RefundCompatible` interface.

> ⚠️ **Check this:** the notes say "an interface (class)", which is unclear. In the code these are interfaces (`UpiCompatibleCreditCard`, `RefundCompatibleCreditCard`).

#### The problem again: shared refund algorithms

- `doRefund()` can't be very, very different, and there will be abstraction in the refund as well.
- The refund logic in a credit card can be custom and can have different possible implementations.
- Things become more interesting when one group of CCs supports one refund algorithm and another group supports a different one.
- Example: Visa and MasterCard support the same-instrument refund, and Amex and Rupay support the wallet refund.
- So the `doRefund()` in Visa and MasterCard is end to end the same, and the `doRefund()` in Rupay and Amex is end to end the same. Why? Because the cards in each group support the exact same algorithm.
- This is a classic case of code duplication.

#### Resolving the duplication

- The most fundamental way is to write functions, because functions help us implement the DRY principle.
- Where should the common function live? In Java it has to be written in some class, and we can't write it in a Visa, MasterCard or any other card class.
- So the ideal way is to put these functions into the ... (unfinished in the notes).
- Classes can represent behaviours.
- There will be two separate classes, one for the ... (unfinished in the notes).

> ⚠️ **Check this:** the notes stop mid-sentence twice ("we put these functions into the" and "two seperate classes one for the").

> 💡 **Added explanation:** the missing part is that each way of refunding becomes its own small class behind a common `RefundStrategy` interface, which is what the `best/` folder does (next section).

### Examples in the repo: refund strategies on the credit cards

The `interface_segregation/example1/best/` folder pulls the refund logic out of the cards.

- The common contract is `doRefund()` in `strategies/refund/RefundStrategy.java` (an `interface`).
- `BankAccountRefundStrategy`, `SameInstrumentRefundStrategy` and `WalletRefundStrategy`: one class per way to refund, in the same folder.
- Each card holds a `refundStrategy` and its `doRefund()` just calls it.
- Master, Visa and Amex share the same bank-account strategy instead of copy-pasting it.

The `best/` readme in short:

- **Problem:** if two cards (say Master and Rupay) share the same refund logic, each card ends up with its own copy of it.
- **Fix:** use the Strategy pattern. Whenever there are multiple ways to do something, put each way in its own class (`strategies/refund/`) behind a common interface (`RefundStrategy`). A card holds a strategy and its `doRefund()` just delegates to it.

```java
public class MasterCreditCard extends CreditCard implements RefundCompatibleCreditCard {
    private final RefundStrategy refundStrategy = new BankAccountRefundStrategy();

    @Override
    public void doRefund() {
        refundStrategy.doRefund();
    }
}
```

> ⚠️ **Check this:** this card creates its strategy itself (`new BankAccountRefundStrategy()`), which is the "hard-wiring in the constructor" caveat listed above under "Watch out for".

> 💡 **Added explanation (diagram):** the cards share strategies instead of copying code.
>
> ```mermaid
> flowchart LR
>   M["MasterCreditCard"] --> BA["BankAccountRefundStrategy"]
>   V["VisaCreditCard"] --> BA
>   A["AmexCreditCard"] --> BA
>   BA --> RS["RefundStrategy interface"]
>   SI["SameInstrumentRefundStrategy"] --> RS
>   W["WalletRefundStrategy"] --> RS
> ```

### Interview examples (`strategy/`)

Each has `problem/` (an `if/else` on the type) and `better/` (a strategy per case), plus its own readme. In all four, the problem breaks **OCP** (a new case edits the same code) and **SRP** (one class owns every rule).

#### Example 1: Payment methods

- **Question:** "Design a checkout that supports card, UPI, wallet and net banking. Tomorrow product wants Pay Later. How do you add it without touching existing code?"
- **What is wrong:** `problem/Checkout.java` has one if/else on `PaymentType`.
  - **OCP:** every new method means editing `pay()`, risking the others.
  - **SRP:** one class knows card fees, UPI flow, wallet balance and bank redirects.
- **Fix (Strategy):**
  - **Context:** `Checkout` holds a `PaymentStrategy` and just calls `pay(amount)`.
  - **Strategy interface:** `PaymentStrategy` with one method, `pay`.
  - **Concrete strategies:** `CardPayment`, `UpiPayment`, `WalletPayment`, `NetBankingPayment`.
  - **Client picks:** `Main` chooses a strategy and passes it in. Pay Later is added as a lambda with no edits elsewhere.
- **Strategy vs other patterns:**
  - vs **State:** same shape, but the client chooses a strategy once. In State the object moves between states itself.
  - vs plain polymorphism: Strategy is polymorphism applied to a behaviour you inject, not to the main class hierarchy.
- **Follow-up questions:**
  - *How does the client pick the strategy without if/else?* A `Map<PaymentType, PaymentStrategy>` or a factory.
  - *Where do per-method validations go?* Inside each strategy.
  - *Can one order use two methods (split payment)?* Yes: a composite strategy holding a list of strategies.

#### Example 2: Pricing / discount rules

- **Question:** "An e-commerce cart gives different discounts to festival shoppers, members and bulk buyers. Design it so marketing can add new rules, and change a customer's rule at runtime."
- **What is wrong:** `problem/PriceCalculator.java` picks the discount with if/else on `CustomerType`.
  - **OCP:** a new rule (student, coupon) edits the same method.
  - **SRP:** one method owns every rule, so each is hard to test alone, and a rule can't be swapped at runtime.
- **Fix (Strategy):**
  - **Context:** `Cart` holds the current `DiscountStrategy` and computes `total()`.
  - **Strategy interface:** `DiscountStrategy.apply(total, quantity)`, marked `@FunctionalInterface`.
  - **Concrete strategies:** `NoDiscount`, `FestivalDiscount`, `MemberDiscount`, `BulkDiscount`.
  - **Client picks:** `Main.pick(...)` chooses one, `setDiscount` swaps it later, and a lambda defines a one-off coupon.
- **Strategy vs other patterns:**
  - vs **State:** a discount does not change because of what the cart did. The client decides it.
  - vs **Decorator:** Strategy replaces one rule. Decorator stacks several (e.g. member + festival).
- **Follow-up questions:**
  - *Can discounts stack?* Yes: a composite strategy or Decorator chaining strategies.
  - *How to avoid the switch in `pick`?* A `Map<String, DiscountStrategy>` or Spring-style registration.
  - *Why a lambda?* The interface has one method, so small rules need no class.

#### Example 3: Ride fare (Uber-like)

- **Question:** "Design fare calculation for a ride-hailing app with bike, auto and cab. We plan to add Luxury and EV cabs soon."
- **What is wrong:** `problem/FareCalculator.java` uses a `switch` on `VehicleType`.
  - **OCP:** every new vehicle edits the switch.
  - **SRP:** one class owns all pricing formulas, so changing the auto formula risks the cab one.
- **Fix (Strategy):**
  - **Context:** `Ride` is built with a `FareStrategy` and returns `fare()`.
  - **Strategy interface:** `FareStrategy.fare(km, waitMinutes)`.
  - **Concrete strategies:** `BikeFare`, `AutoFare`, `CabFare`, and later `LuxuryFare`.
  - **Client picks:** `Main` looks the strategy up in a `Map` by vehicle name. Luxury is only a new map entry.
- **Same idea for shipping cost:** a `ShippingCostStrategy.cost(weight, distance)` with `StandardShipping`, `ExpressShipping`, `InternationalShipping`. The `Order` (context) gets one, so adding "same-day delivery" is one new class.
- **Strategy vs other patterns:**
  - vs **Factory:** Factory decides which object to create. Strategy is the behaviour inside it. They are often paired (Map or factory picks the strategy).
  - vs plain polymorphism: you could subclass `Ride` per vehicle, but then surge or night pricing would multiply the subclasses. Strategy keeps ride and pricing separate.
- **Follow-up questions:**
  - *How do you add surge pricing?* A `SurgeFare` wrapping any other `FareStrategy` (Decorator on a strategy).
  - *Is a switch inside the factory still a violation?* It is a smaller, single place. A Map or registration removes it.
  - *Can fare depend on time of day?* Pass a context object (time, city) into `fare(...)`.

#### Example 4: Parking lot pricing

- **Question:** "Design a parking lot. Fees can be hourly, flat per day or weekend pricing, and differ for bikes and cars. How do you add a monthly pass later?"
- **What is wrong:** `problem/ParkingLot.java` calculates the fee itself with nested if/else on `PricingType` and `VehicleType`.
  - **OCP:** a new scheme (monthly pass) edits the fee method.
  - **SRP:** the lot handles tickets and money rules together.
- **Fix (Strategy):**
  - **Context:** `Ticket` is given a `PricingStrategy` and computes the fee on `close(hours)`.
  - **Strategy interface:** `PricingStrategy.fee(vehicle, hours)`.
  - **Concrete strategies:** `HourlyPricing`, `FlatPricing`, `WeekendPricing`, and later `MonthlyPassPricing`.
  - **Client picks:** `ParkingLot` picks by date or vehicle when issuing a ticket. `ticket.setPricing(...)` swaps it at runtime.
- **Strategy vs other patterns:**
  - vs **State:** the pricing does not change by itself as the ticket moves on. Someone outside chooses it. A ticket going ISSUED -> PAID -> CLOSED is State.
  - vs plain polymorphism: subclassing `Ticket` per pricing would blow up with vehicle x pricing combinations.
- **Follow-up questions:**
  - *Where does the choice logic live?* In the lot (or a small factory), so tickets and strategies stay clean.
  - *How to combine weekend and vehicle rules?* Compose strategies (see `WeekendPricing` reusing `HourlyPricing`).
  - *What if the price must be fixed at entry?* Pass the strategy in at issue time and keep it final.

> 💡 **Added explanation (diagram):** the shape shared by all four strategy examples.
>
> ```mermaid
> flowchart LR
>   C["Context: Checkout, Cart, Ride, Ticket"] --> S["Strategy interface"]
>   S --> A["Concrete strategy A"]
>   S --> B["Concrete strategy B"]
>   CL["Client picks one and passes it in"] --> C
> ```

## 1.8 Quick Checklist and Where the Examples Live

### Quick checklist

Ask yourself:

1. Does this class have more than one reason to change? That's **SRP**, so split it.
2. When a new type arrives, do I edit an existing `if/else` or `switch`? That's **OCP**, so move each case into its own class.
3. Can I pass any child where the parent is expected without an `instanceof` check? If not, that's **LSP**.
4. Does any class have a method that only throws `"not supported"` or is empty? That's **ISP**, so split the parent.
5. Is the same logic copied in several classes, or chosen by an `if/else` on a type? That's a job for the **Strategy**.

### Where the examples live

Every example folder has a `problem` and a `better` version, and the OCP/SRP ones have a runnable `Main.java`.

| Topic | Folder |
|---|---|
| SRP | `single_responsibility` (example5 invoice, example6 library) |
| OCP | `open_close` (the notification *problem* is in `single_responsibility/example4`) |
| LSP | `liskov_substitution` (bird, rectangle/square), plus `open_close/example1` (chess) and `interface_segregation/example1/problem` |
| ISP | `interface_segregation` (example1 cards, example2 machine, example3 worker) |
| Strategy | `strategy` (4 interview examples), plus `interface_segregation/example1/best` |
| DIP | `(2) Dependency Inversion` (example4 notification, example5 light switch) |

> ⚠️ **Check this:** the notes say the OCP/SRP examples have a runnable `Main.java`, but `single_responsibility/example4/problem` and `open_close/example4/better` have no `Main.java`.

---

# 2. Dependency Inversion

> **Quick recap**
>
> - **Dependency Inversion Principle (DIP):** a higher-level class should not depend on the concrete class of a lower-level one. Depend on an abstraction instead.
> - **Service classes** hold the core business logic (the main algorithm-driven part).
> - **Example 1 (Order service and DB):** problem (`new MySqlRepository()` inside the service), better (one interface, many DBs, but the service still names a concrete class), best (the repository is injected, so switching DB is one line).
> - **Example 2 (expensive object creation):** the Prototype pattern, fixed with a private copy constructor and `clone()`. Detail is in the Prototype section.
> - **Example 3 (expense rules engine):** no big if / else-if. Use the Strategy pattern (one small class per rule behind the `ExpenseRule` interface) plus a `RuleRegistry`.
> - **Example 4 (notification service):** add a `MessageSender` interface and inject it. DIP is the principle, DI is one technique, IoC is the wider idea.
> - **Example 5 (light switch):** add a `Switchable` interface. `Switch` is then closed for modification and open for new devices (also OCP).

## 2.1 The Principle

### What it says

- Higher-level objects should never depend on concrete implementations of a lower-level object.
- In simple words, one class should avoid, as much as possible, any dependency on other concrete classes.

### Service classes

- Service classes are the ones that contain the core business logic.
- They are the main algorithm-driven classes.

> 💡 **Added explanation:** high-level (policy) and low-level (detail) classes should both depend on an abstraction such as an interface. The "inversion" is that the low-level class now follows the contract the high-level class needs, instead of the high-level class following the low-level class.

> 💡 **Added explanation (diagram):** the idea before and after.
>
> ```mermaid
> flowchart LR
>   subgraph Before
>     H1["High-level class"] --> L1["Concrete low-level class"]
>   end
>   subgraph After
>     H2["High-level class"] --> A["Abstraction (interface)"]
>     L2["Concrete low-level class"] --> A
>   end
> ```

## 2.2 Example 1: Order Service and Database

An `OrderService` creates orders and saves them through a repository. The same code is shown in three steps: problem, better, best.

| Folder  | Service picks the DB itself?      | Adding a new DB                 | Switching DB                          |
| ------- | --------------------------------- | ------------------------------- | ------------------------------------- |
| problem | Yes, `new MySqlRepository()`      | Edit the service                | Edit the service                      |
| better  | Yes, still names a concrete class | New class, no repository edited | Edit the service                      |
| best    | No, it is handed in               | New class                       | One line where the service is created |

Each folder has a `Main` class: `java -cp <out> example1.<step>.Main`.

### Step 1: Problem, the service creates its own database class

- `OrderService` does `new MySqlRepository()` in its constructor.
- The high-level class (business rules) depends on a low-level, concrete one (MySQL). That breaks the Dependency Inversion Principle.
- Switching to Mongo means editing `OrderService`, even though no business rule changed.
- `createOrder` cannot be tested without MySQL, because the service builds the real repository itself.

What the code does:

- `MySqlRepository`: the repository layer, which only runs the DB query (`save`).
- `OrderService`: `createOrder` checks there is at least one item, computes the total, then calls the repository.
- `Main`: creates an order and shows the empty-order rejection.

Not solved here. See Step 2.

### Step 2: Better, one contract, many databases

- **Fix:** `OrderDBRepository` is a common contract with `createOrder`. `MySqlRepository` and `MongoRepository` both implement it.
- Adding a database (Postgres, an API...) is a new class implementing the contract. No existing repository is edited.
- **Still wrong:** `OrderService` still creates a concrete class (`new MySqlRepository()`). To switch to Mongo you must still edit the service, so Dependency Inversion is not solved yet.

What the code does:

- `OrderDBRepository`: the abstraction (an interface with `createOrder`).
- `MySqlRepository`, `MongoRepository`: each implements `createOrder` with its own DB query.
- `OrderService`: same business rules, now calling `repository.createOrder(order)`.
- `Main`: calls both repositories through the same contract, then runs the service, which is still stuck on MySQL.

Next: Step 3.

> 💡 **Added explanation (diagram):** the structure in Step 2. The service still points at a concrete class.
>
> ```mermaid
> classDiagram
>   class OrderDBRepository
>   class MySqlRepository
>   class MongoRepository
>   class OrderService
>   OrderDBRepository <|.. MySqlRepository
>   OrderDBRepository <|.. MongoRepository
>   OrderService --> MySqlRepository
> ```

### Step 3: Best, the repository is injected

- **Fix:** `OrderService` no longer creates or names a database. It receives an `OrderDBRepository` through its constructor:

```java
new OrderService(new MongoRepository()); // or new MySqlRepository()
```

- Both the service and the repositories now depend on the same abstraction, so the dependency is inverted.
- Switching databases is one line where the service is created, and `OrderService` is never edited.

What the code does:

- `OrderService`: its only dependency is the `OrderDBRepository` interface. It rejects a `null` repository.
- `OrderDBRepository`, `MySqlRepository`, `MongoRepository`: unchanged from `better`.
- `Main`: the one place that knows the concrete databases. It picks one at runtime (`java -cp <out> example1.best.Main mongo`), and also runs the service with an in-memory fake repository (a lambda) to show it can be tested without a database.

> 💡 **Added explanation (diagram):** the structure in Step 3. Both sides point at the interface.
>
> ```mermaid
> classDiagram
>   class OrderDBRepository
>   class MySqlRepository
>   class MongoRepository
>   class OrderService
>   OrderDBRepository <|.. MySqlRepository
>   OrderDBRepository <|.. MongoRepository
>   OrderService --> OrderDBRepository
> ```

> 💡 **Added explanation:** a "fake repository" is a tiny stand-in object that does not talk to a real database. It is what makes the service easy to test.

## 2.3 Example 2: Expensive Object Creation (Prototype Pattern)

Two problems with the same shape: building an object is expensive, and we repeat it for no reason.

### Problem 1: pawns

- A chess board needs 8 pawns per side, each with its own position.
- Building a `Pawn` is expensive (it loads its movement rules), and every `new Pawn(...)` repeats that work even though all pawns of a colour share the same rules.
- Only `x`, `y` and colour differ.
- We cannot just loop and stamp out copies either, because each pawn may need its own configuration.

### Problem 2: emails

- Creating an order sends an `Email`.
- The body is an HTML template (normally a file) filled with the customer's data.
- A new `Email` per order means reading the same unchanged template again and again.

### The idea

- Build one **base** object (do the expensive work once).
- Then create cheap in-memory **clones** of it and change only what differs (the position of a pawn, the data in an email).
- Copying data already in memory is far cheaper than redoing the file I/O or setup.

What the code does:

- `Pawn`, `Email`: the problem versions (8 setups, 4 template reads).
- `Main`: runs both and prints the counts.

Solved in `../better/pawn` and `../better/email`, using a private copy constructor and a `clone()` method.

> 💡 **Added explanation:** this example is about the Prototype pattern, not directly about DIP. The full story is in the next section of this guide (3. Prototype Pattern).

## 2.4 Example 3: Expense Policy Rules Engine

### The task

Design a system that checks business expenses submitted by employees, so managers can stop misuse of corporate cards. It should:

1. Evaluate individual expenses against a set of rules.
2. Evaluate aggregated trip-level expenses against a set of rules.
3. Flag violations clearly, and be easy to extend.

**Input:** a list of expenses (`expenseId`, `tripId`, `amountUsd`, `expenseType`: restaurant, airfare, entertainment).

**Basic rules**

1. No restaurant expense can exceed $75.
2. No airfare expenses are allowed.
3. No entertainment expenses are allowed.
4. No single expense can exceed $200.

**Extended (trip-level) rules:** a trip cannot exceed $2000 in total; total meal expenses per trip cannot exceed $1000.

**Output:** each expense is APPROVED or REJECTED with reasons; each trip is OK or has VIOLATIONS with reasons.

### Why not one big if / else-if?

- A loop with `if (rule 1) ... else if (rule 2) ...` breaks the Open/Closed Principle (every new rule means editing it).
- It also breaks Single Responsibility (one place holds all rule logic, and one rule can be complex).
- Having one class per expense type is no better. The same rule (for example a max amount) applies to many types, so logic gets duplicated.
- **A rule must not be tied to one expense type.**

### Design: Strategy pattern + registry

- Each rule is a small strategy class behind the `ExpenseRule` interface. The engine only knows the interface (Dependency Inversion).
- `RuleRegistry` says which rules apply to which `ExpenseType`, and which apply to every expense. A policy change is a registry change, the rule classes stay untouched.
- Rules are tested in isolation: one rule, one small test.

| Package                      | Class                                  | Role                                                    |
| ---------------------------- | -------------------------------------- | ------------------------------------------------------- |
| `...implementation.models`   | `Expense`, `ExpenseType`               | immutable data, no rules (ideally built with a builder) |
| `...implementation.rules`    | `ExpenseRule`, `TripRule`, `Violation` | the abstractions and the result of a failed check       |
| `...implementation.impl`     | `DisallowRule`, `MaxAmountRule`        | concrete rules                                          |
| `...implementation.registry` | `RuleRegistry`                         | which rules apply where                                 |
| `...implementation`          | `Main`                                 | runs the registry over sample expenses                  |

(`...` is `example3`.)

> 💡 **Added explanation (diagram):** how the engine, registry and rules fit together.
>
> ```mermaid
> classDiagram
>   class ExpenseRule
>   class TripRule
>   class MaxAmountRule
>   class DisallowRule
>   class RuleRegistry
>   class Main
>   ExpenseRule <|.. MaxAmountRule
>   ExpenseRule <|.. DisallowRule
>   RuleRegistry --> ExpenseRule
>   Main --> RuleRegistry
> ```

```java
public interface ExpenseRule {
    Optional<Violation> check(Expense e);       // empty = follows the rule
}

public interface TripRule {
    Optional<List<Violation>> check(List<Expense> expenses);
}

public class MaxAmountRule implements ExpenseRule {
    private final double maxAmount;
    public MaxAmountRule(double maxAmount) { this.maxAmount = maxAmount; }

    @Override
    public Optional<Violation> check(Expense e) {
        if (e.getAmountUsd() > maxAmount) {
            return Optional.of(Violation.of("Expense amount is greater than the max amount"));
        }
        return Optional.empty();
    }
}

// registry: rules per expense type, plus rules for every expense
registry.put(ExpenseType.RESTAURANT, List.of(new MaxAmountRule(75)));
registry.put(ExpenseType.AIRFARE, List.of(new DisallowRule()));
```

Run: `java -cp <out> example3.implementation.Main`.

> 💡 **Added explanation:** an `Optional<Violation>` is either empty (the expense follows the rule) or holds a `Violation`. The engine just collects the non-empty ones.

> ⚠️ **Check this:** the notes show `registry.put(ExpenseType.RESTAURANT, ...)` for per-type rules but only say "plus rules for every expense" in a comment. There is no code line for registering a rule that applies to every expense (such as the $200 single-expense cap), and no `TripRule` implementation is shown.

## 2.5 Example 4: Notification Service (Interview Style)

### Interview question

"Our `NotificationService` sends an email when an order ships. Tomorrow product wants SMS too, and QA wants to test the service without sending real emails. Look at this code and tell me what you would change and why."

### What is wrong

- `NotificationService` (high-level policy) does `new EmailSender()` (low-level detail).
- That breaks the Dependency Inversion Principle: high-level modules should not depend on low-level modules, both should depend on an abstraction.
- Result: adding SMS means editing the service, and a test cannot swap in a fake.
- Note: DIP is a design principle (depend on abstractions). It is not the same thing as dependency injection, which is just one technique to achieve it.

### Fix

- Add a `MessageSender` interface with `send(to, message)`.
- `EmailSender` and `SmsSender` implement it.
- `NotificationService` takes a `MessageSender` in its constructor (constructor injection) and never uses `new` on a concrete sender.
- In a test, pass a lambda that records the message.

> 💡 **Added explanation (diagram):** before and after for the notification service.
>
> ```mermaid
> flowchart LR
>   subgraph Before
>     N1["NotificationService"] --> E1["EmailSender"]
>   end
>   subgraph After
>     N2["NotificationService"] --> M["MessageSender interface"]
>     E2["EmailSender"] --> M
>     S2["SmsSender"] --> M
>   end
> ```

### Follow-up questions

- **DIP vs DI vs IoC?** DIP is the principle (depend on abstractions), DI is the technique (pass dependencies in), IoC is the wider idea that a framework or caller controls creation and flow.
- **Who creates the sender now?** The caller (`Main`, a factory, or a DI container like Spring), not the service.
- **How does it help testing?** You inject a fake or lambda, so tests are fast, offline and can assert on what was sent.
- **Why constructor injection?** The dependency is required, the field can be `final`, and the object is never half-built.

### Run

From `(2) Dependency Inversion`:

```bash
javac -d out $(find example4 -name '*.java')
java -cp out example4.problem.Main
java -cp out example4.better.Main
```

## 2.6 Example 5: Light Switch (Interview Style)

### Interview question

"Design a `Switch` that turns a light on and off. Now the client also wants it to control a fan and a heater. How does your design handle that?"

### What is wrong

- `Switch` (high-level) creates and controls a concrete `Bulb` (low-level) with `new Bulb()`.
- That breaks the Dependency Inversion Principle: the switching logic depends on a detail instead of an abstraction.
- A Fan or Heater means copying or editing `Switch`.
- Note: DIP is a design principle. It is not the same thing as dependency injection, which is just a way to hand the abstraction in.

### Fix

- Add a `Switchable` interface with `turnOn()` and `turnOff()`.
- `Bulb` and `Fan` implement it.
- `Switch` holds a `Switchable` received through its constructor.
- A new device (a `Heater` class or an anonymous class) works with no change to `Switch`.

> 💡 **Added explanation (diagram):** the fixed design.
>
> ```mermaid
> classDiagram
>   class Switchable
>   class Bulb
>   class Fan
>   class Switch
>   Switchable <|.. Bulb
>   Switchable <|.. Fan
>   Switch --> Switchable
> ```

### Follow-up questions

- **DIP vs DI vs IoC?** DIP is the principle, DI is passing dependencies in, IoC is giving up control of creation to a caller or framework.
- **Who creates the Bulb now?** The code that builds the `Switch` (here `Main`).
- **How does it help testing?** Pass a fake `Switchable` that records turnOn/turnOff calls and assert on them.
- **Is this also OCP?** Yes: `Switch` is closed for modification, open for new devices.

### Run

From `(2) Dependency Inversion`:

```bash
javac -d out $(find example5 -name '*.java')
java -cp out example5.problem.Main
java -cp out example5.better.Main
```

---

# 3. Prototype Pattern

> **Quick recap**
>
> - **Problem:** we have an object and want a copy of it. Creating a new object can be expensive (DB connection, file IO, an `Email` that loads a template file).
> - **Brute force:** copy the properties one by one into a new object. It breaks DRY, OCP and SRP and couples the function to the class.
> - **Improvement 1:** put the copy logic inside the class itself.
> - **Improvement 2:** a copy constructor. It breaks for child classes (class B extends class A) and is easy to forget.
> - **Final idea:** the object gives its own `clone()` method. A `Copiable` class like this is the **Prototype pattern**.

## 3.1 The Problem

- Let's say we have an object of a class, and we want to create a copy of this object.

### Where this problem can come up

- Let's say we have a chess board.
- We have a piece class, and we might need to create multiple copies of the same piece, for example pawns.
- Instead of creating new instances of a pawn, we can create copies of one pawn.
- Maybe the constructor call is expensive, and that is why.

### Examples of expensive constructor calls

- Examples: DB connection calls, file IO, and an email object (`Email` instance). These are constructor calls, and they are expensive constructor calls.
- Say we have an email class, and we create a new object every time we send an email.
  - The constructor does file IO to load the template file, and then does string manipulation to update the template for each user.
  - Here the file IO is expensive, because the body will be different and the recipients will be different.

> 💡 **Added explanation:** the template file is the same for every user, so reading it again and again is wasted work. Only the filled-in values (body text, recipients) change.

## 3.2 Solutions

- Let's say we only know the basics of programming and SOLID.

### Brute force (nice solution)

- Let's say we have an email class, and it has attributes like sender, subject, body, etc.
- So we will create a new email like this:

```java
Email e = new Email()
```

- To create a copy, let's put all the properties one by one into a new object.
- So we instead call a default constructor:

```java
Email copy = new Email()
copy.setSender(e.getSender())
copy.setSubject(e.getSubject())
copy.setBody(e.getBody.replace(---, "..."))
```

- The regex will be loaded by the base email object.
- Now the copy object does not have to load the body again. It only replaces the regex portion, using `replace`.
- The base class will be in the driver class.
- The question is: are there any problems or issues in this approach?

> ⚠️ **Check this:** the code shows `e.getBody.replace(---, "...")`. `getBody` is missing its `()` and `---` is a placeholder, so this is pseudo-code. The notes also say "regex" but the idea is a placeholder text in the template that gets replaced.

#### Problems with the brute force approach

1. This approach violates the DRY principle. (To resolve DRY we would create a function for it.) Still, it violates the OCP.
2. OCP, why? If the attributes change tomorrow, then the copies will also have to be changed. It violates the SRP as well.
3. There is also a tight coupling between the function and the class.

> 💡 **Added explanation (diagram):** the brute force flow. The copy logic lives outside the class, so it must know every field.
>
> ```mermaid
> flowchart LR
>   D["Driver class with the copy logic"] -- "reads each field" --> E["Base Email"]
>   D -- "sets each field" --> C["Copy Email"]
> ```

### Improvement 1: move the copy function into the class

Problems with the brute force approach:

1. We decided to put the function that creates the copies outside the class. But what if we put the new copy function inside the class itself? That can technically help us.
2. So the cloning of the object will be handled by the class only.

### Improvement 2: copy constructor

- Solution: a copy constructor, as in C++, such that we write a class like this:

```java
class Email {
    private String sender
    private String body
    private String subject
    Email(Email e){
        Email copy=new Email()
        copy.setSender(e.getSender)
        return copy
    }
}
```

> ⚠️ **Check this:** the constructor in the notes creates a new `Email` and returns it. A real constructor cannot return a value, and the `copy` object is thrown away. It should copy the fields of `e` into `this`. The code is kept as written in the notes.

#### Problem with the copy constructor

- Let's say we have a class A, and it has a copy constructor.
  - Class B extends class A.
  - The problem is: I want a copy of B.
  - I will do something like `B obj = new A(Sample)`.
- We cannot do this. B needs to have its own child constructor.
- If B has a copy constructor, then it will need an object of A.
- If we forget to add a copy constructor, that is also a problem.

> 💡 **Added explanation (diagram):** why the copy constructor breaks with a child class.
>
> ```mermaid
> flowchart TD
>   A["Class A with copy constructor"] --> B["Class B extends A"]
>   B -- "B needs its own copy constructor" --> X["Copy of B"]
>   B -- "new A(sample) gives only an A" --> Y["Child fields are lost"]
> ```

### Final improvement: the object copies itself

- How about the object whose copy has to be created gives its own cloning method?
- `sample.clone()`
- This method will be implemented in the corresponding class itself.
- The `Copiable` class is just the Prototype pattern.
- The driver class should not be the one

> 💡 **Added explanation:** Prototype pattern: new objects are made by copying an existing object (the prototype) through a method the object itself provides, instead of building them from scratch.

> ⚠️ **Check this:** the last bullet "The driver class should not be the one" is unfinished. It probably means the driver class should not be the one that creates the copies.

> 💡 **Added explanation:** the code folder `prototype_v2` shows this as a `Prototype<T>` interface with a `copy()` method. `Email` implements it with a copy constructor, and a child class (`PremiumEmail`) overrides `copy()` so its copy keeps the child type.

> 💡 **Added explanation (diagram):** the Prototype structure from the code folder.
>
> ```mermaid
> classDiagram
>   class Prototype
>   class Email
>   class PremiumEmail
>   Prototype <|.. Email
>   Email <|-- PremiumEmail
> ```

---

# 4. Builder Pattern

> **Quick recap**
>
> - **Problem:** create a `User` with many attributes (first name, last name, age, email, password...) and validations, some of which combine two or more attributes.
> - **Public fields** cannot be validated. **Private fields + setters** still allow an invalid object, because the object exists before the setters are called.
> - **Constructor validation** (Solution 2) blocks invalid objects, but the parameter order is hard to remember, optional params like `company` force `null`s, and the code gets unmanageable.
> - **Multiple constructors** (Solution 3) cause constructor bloating.
> - **Builder idea** (Solution 4): collect the values in a separate `Builder` class that validates in its setters, then pass the builder to the `User` constructor, which only copies the values.
> - **`build()`** (Solution 5) creates the `User`. **Chaining** (Solution 6) makes the setters return the builder, so calls read like a sentence.
> - **Still open** (Solution 7): the `User` constructor is public, so someone can call it with `null`. Making it private would also block the builder. The notes stop here.

## 4.1 The Problem

### The question

- We want to create a `User` class with multiple attributes like first name, last name, age, email, password, etc.
- We also need to add a bunch of validations. Some of them might combine two or more attributes.

```java
class User {
    String firstName;
    String lastName;
    String email;
    String password;
    int age;
}
```

### Attempt 1: public properties

- All the properties have public visibility.
- When a property is public, it can also be changed from outside the class.

```java
u = new User();
u.firstName = ...
```

- This is now possible, but maybe we don't want an empty `firstName`. That is our validation.
- If we keep things public, we can't enforce validations.

### Attempt 2: private properties with getters and setters

- Now let's assume all of these properties are private.
- No one will be able to modify the properties outside the class.
- People won't even be able to access the properties outside the class.
- So we can introduce getter and setter functions, with the validation inside the setter.

```java
void setFirstName(String x) {
    if (x = null or x.length() == 0) {
        throw
    }
    this.firstName = x
}
```

- The issue: the object is already created, because it was created using the default constructor.
- Until we manually call all the relevant setters, this object is invalid, because it does not go through any validations.

> ⚠️ **Check this:** the setter pseudo-code writes `x = null` (an assignment) where a comparison (`x == null`) is meant. Kept as written in the notes.

> 💡 **Added explanation (diagram):** why setters are not enough.
>
> ```mermaid
> sequenceDiagram
>   participant C as Client code
>   participant U as User object
>   C->>U: create with the default constructor
>   Note over U: Object exists but nothing is validated yet
>   C->>U: call setFirstName which has a check
>   Note over U: Other fields are still empty, so the object is invalid
>   C->>U: remaining setters must be called manually
> ```

## 4.2 Solution 2: Validate in the Constructor

- What if we put all the validation checks in the constructor call?
- That means we make a custom constructor where all the validations are in place, apart from the getters and setters.
- If any validation fails, we will not allow the object creation.

```java
class User {
    User(String firstName, String lastname, int age, String email) {
        if (firstName == null) {
            ...throw
        }
    }
}
```

### Problems with this solution

1. There are so many attributes passed to the constructor that we have to remember the order of the parameters.
   - Adding a new param is also a headache.
   - The client code will be less readable.
2. Let's say we add a parameter called `company`, and it is not a mandatory parameter.
   - Because of that, we have to add a validation.
   - Not every user is associated with a company. But if the user is associated with a company, then it should be a valid company only.
   - Now this `company` handling will create unmanageable code.
3. We have to manually pass `null` for the params which are not required, every time during object creation.

### Setters versus constructors

- Now I don't want to do the validations in the setters rather than in the constructors.
- But what if it is an immutable object? Setters won't help.

> ⚠️ **Check this:** "Now i dont want to do validations in the setters rather than constructors" is unclear in the notes (it may mean "validation in setters will not work either"). Kept as written. The original line "This solution brings more solutions" most likely meant "more problems".

> 💡 **Added explanation:** an immutable object cannot change after it is created, so there is no setter to put a validation in. The checks must run while the object is being created.

## 4.3 Solution 3: Multiple Constructors

- We can make multiple constructors.
- Not every language supports multiple constructors. This is called constructor overloading.
- If there are N versions of the constructor, with different orders of taking the params, we get a new problem.
- Now the problem is: we want a validation, but we don't want constructor bloating.

> 💡 **Added explanation:** with many optional attributes, the number of constructor versions grows very fast, and each one needs its own validation code.

## 4.4 Solution 4: Group the Params and Introduce a Builder

### Group the params in a data structure

- What if, rather than passing all the params in one go and getting confused about their order, we wrap the params inside a data structure?
- We club (group) the values together, so we don't have any constraint on order (hashmap, unordered_map, dict, object).
- What if the constructor takes a key-based (not order-based) data structure?

```java
User(mapper) {
    if (
        mapper.firstName == null or mapper.firstName.length() == 0
    ) {
        throw
    }
}
```

- If somehow someone creates this key-value-pair-based data structure object for us, we can leverage it and make a very clean class.
- Now, who can create this object? We need to define a class for it.

```java
User(builder) {

}
```

```java
class Builder {

}
```

### What the Builder does

- It will contain all the properties of our main `User` class.
- It will create a temporary object before we create our final `User`.
- This builder is not going to use a bloated constructor for object creation. Instead, we are going to use setter-based validation in the `Builder` class.
- Now, because our builder setters have the validations, the `User` constructor does not need to have any validation.

```java
User(builder) {
    this.firstName = builder.firstName
    this.age = builder.age
    // This is much cleaner
}
```

### The Builder class

```java
class Builder {
    private firstName;
    private age
    private email

    Builder() {

    }

    void setAge(x) {
        if (this.x < 0) return
        this.age = x;
    }
}
```

### Using it

```java
b = new Builder()
b.setFirstName("Sanket)
b.setLastName("Singh)
b.age(27)
u = new User(b)
```

> ⚠️ **Check this:** the example strings are missing their closing quote (`"Sanket)`, `"Singh)`). The example mixes `setFirstName(...)` with `b.age(27)` (no `set` prefix). The age check is `this.x < 0` and it silently `return`s without throwing. All kept as written in the notes.

> 💡 **Added explanation (diagram):** how the builder and the user relate in Solution 4.
>
> ```mermaid
> classDiagram
>   class Builder {
>     -firstName
>     -age
>     -email
>     +setAge(x)
>   }
>   class User {
>     +User(builder)
>   }
>   Builder ..> User : "values copied into"
> ```

> 💡 **Added explanation (diagram):** call flow in Solution 4.
>
> ```mermaid
> sequenceDiagram
>   participant C as Client code
>   participant B as Builder
>   participant U as User
>   C->>B: create the Builder
>   C->>B: setFirstName, setLastName, age and each one validates
>   C->>U: create the User with b
>   U->>B: read firstName and age
>   U-->>C: finished User, no validation needed in the constructor
> ```

## 4.5 Solution 5: Add a `build()` Method (Slightly Fancy)

- The `Builder` gets a `build()` method that returns the `User`.

```java
class Builder {
    Builder() {}

    User build() {
        return new User()
    }
}
```

- Now the object creation looks like this:

```java
b = new Builder()
b.setFirstName("Sanket)
u = b.build()
```

> ⚠️ **Check this:** `build()` calls `new User()` without passing the builder, so the `User` would not get the values. Kept as written in the notes.

> 💡 **Added explanation:** the client no longer calls the `User` constructor itself. It only talks to the builder and asks for the result with `build()`.

## 4.6 Solution 6: Return the Builder from the Setters (Slightly Better)

- Instead of having the setters return `void`, what if we set the return type to `Builder`?

```java
Builder age(x) {
    if (this.x < 0) return
    this.age = x
    return this
}

Builder lastname(y) {
    return this
}
```

- Now the object construction will look like this:

```java
b = new Builder()
b.age(10).firstName("Sanket).lastName("Singh).build()
```

> 💡 **Added explanation:** each method returns the same builder (`this`), so the next call can be made directly on the result. This is called method chaining. The methods are also named after the attribute (`age`, `firstName`) instead of `setAge`, `setFirstName`, so the line reads like a sentence.

> 💡 **Added explanation (diagram):** the chain in Solution 6.
>
> ```mermaid
> flowchart LR
>   A["new Builder()"] --> B["age(10)"]
>   B --> C["firstName(Sanket)"]
>   C --> D["lastName(Singh)"]
>   D --> E["build()"]
>   E --> F["User"]
> ```

## 4.7 Solution 7: Protect the `User` Constructor (Unfinished)

- The `User` constructor is public, so someone can call it with a `null`.
- If we want to technically ensure this, we can make it private.
- But the issue is that the builder will not be able to call it either.
- We can make

> ⚠️ **Check this:** the notes end mid-sentence ("We can make"). Nothing is added to the original wording.

> 💡 **Added explanation:** the usual fix is to make the `User` constructor private and put `Builder` inside `User` as a static nested class, because a nested class can call the private constructor.

> 💡 **Added explanation (diagram):** the open problem.
>
> ```mermaid
> flowchart TD
>   S["Public User constructor"] --> P["Anyone can call new User with null"]
>   P --> Q["Make it private"]
>   Q --> R["Builder cannot call it either"]
> ```

---

# 5. Interview Questions

> **Quick recap**
>
> - The problem statement is Algo Easy.
> - We must implement a working solution that handles the code base in a graceful and extendible way.
> - The interviewer checks whether you consider SOLID, OOPS and design pattern principles.
> - Problem types: management systems, game related problems, infra questions (cache, logger, distributed queue), products (Splitwise, BookMyShow) and e-commerce (Flipkart).
> - The code should be shippable as v0 of a product. Ask clarifying questions, and write unit tests for take-home assignments.
> - Start with **requirement analysis**: feature requirements (what the solution does) and non-feature requirements (running solution or just classes, in-memory or DB, CLI or REST API).
> - Design: figure out the DB schemas first, keep all DB access in a **repository layer**, and add controller, exception, DTO, model and (maybe) pub-sub layers.
> - **Splitwise** example: create expenses, split equally or unequally (strategy pattern), show who owes whom, groups.

## 5.1 What the Interview Looks Like

- Problem statement => Algo Easy.
- We have to implement a working solution that handles the code base in a graceful and extendible (way).
- Are you considering the SOLID, OOPS and design patterns principles or not?

> 💡 **Added explanation:** "Algo Easy" means the algorithm itself is simple. The marks come from clean structure (SOLID, OOP, patterns), not from a clever algorithm.

> ⚠️ **Check this:** the second point ends at "graceful and extendible" and looks unfinished (probably "way").

> 💡 **Added explanation (diagram):** what is being checked.
>
> ```mermaid
> flowchart LR
>   P["Problem statement (Algo Easy)"] --> S["Working solution"]
>   S --> Q["Is the code graceful and extendible?"]
>   Q --> R["SOLID, OOPS, design patterns"]
> ```

## 5.2 Types of Problems

1. Management system
2. Game related
3. Infra questions: designing a cache, designing a logger, designing a distributed queue, etc.
4. Product: Splitwise, BookMyShow (booking flow)
5. E-commerce like Flipkart

> 💡 **Added explanation:** typical examples are a library or parking-lot management system, and games like chess or tic-tac-toe.

## 5.3 What the Code Should Look Like and Interview Tips

- The code should be in a state where, as v0 of a product, it can be shipped.
- Always ask clarifying questions while reading the question.
- If there is a take-home assignment, there is a good chance you have to write unit tests, even if it is not mentioned. It is better to write the test cases.

> 💡 **Added explanation (remember it):** v0 = good enough to ship, so keep it clean, extendible and tested.

## 5.4 Requirement Analysis

### Feature requirements

- Sometimes they are already given, and sometimes you have to figure them out.
- They are not given when the problem is not well defined.
- They say what the solution should do.

![Uber feature requirements](<(5) Interview-Questions/uber.png>)

### Non-feature requirements

- These are the **solution requirements**.
- Are we expected to deliver a working, running solution, or just focus on the initial entities and other classes, because that is the passing criteria?
- How do you want the data to be handled? Should we set up an in-memory DB, or connect to a prod DB?
- What is the mode of running expected? Should we make a CLI application, or expose network APIs like a REST API?
- We are expected to produce running code + CLI/REST API + DB interaction (in-memory, SQL, anything).

> 💡 **Added explanation:** "feature" (functional) requirements say what the app does. "Non-feature" requirements here are about how the solution is delivered: how far to build it, where the data lives, and how it is run.

## 5.5 Design Approach and the Repository Layer

- First, start by figuring out the DB schemas.
- Any DB interaction should happen via the repository pattern (repository layer).

### Why a repository layer?

- Business logic lives in the **service layer**.
  - If anything changes in the DB, say from SQL to Mongo, we would have to change the service layer.
  - This goes against the SOLID principles. The only reason to change the service logic is the business logic, that's it.
- If you write the DB logic in the service layer, then changing the schema means touching the service layer, and the tests for the service will also change.
- So we make a new layer called the **repository layer**.
  - Its only responsibility is the DB queries, that's it.
  - Only the repository layer calls the DB, that's it.
- If it is in-memory storage, then we can call it the memory manager class inside the RAM.
  - It is a HashMap (a booking map), and it communicates with the repository layer, just like before.

> 💡 **Added explanation:** The SOLID principle here is the Single Responsibility Principle: a class should have only one reason to change.

> 💡 **Added explanation (diagram):** only the repository layer touches the storage.
>
> ```mermaid
> flowchart LR
>   S["Service layer (business logic)"] --> R["Repository layer (DB queries only)"]
>   R --> D[("SQL / Mongo DB")]
>   R --> M["Memory manager (HashMap in RAM)"]
> ```

## 5.6 Layers and Other Points

- In the majority of cases, they go with SQL.
- **Controller layer:** it should be there. It accepts the request, calls the service, does the response modifications, and sends the response back to the top.
- **Exception handling:** it should also be handled, and there should be exception classes as well.
- **DTO layer:** any data that is transferred inside the system, whatever is coming in and whatever is going out of the system, is a DTO layer.
- **Schema / Models:** this layer is also important. This is where the DB connection will go.
- **Separate layer of Pub-Sub.**

> 💡 **Added explanation:** DTO stands for Data Transfer Object: a simple object used to carry data between layers, separate from the DB models.

> ⚠️ **Check this:** the Pub-Sub point is unfinished. Pub-Sub (publish-subscribe) is a messaging layer where publishers send events and subscribers receive them without knowing each other.

> 💡 **Added explanation (diagram):** the layers in one request.
>
> ```mermaid
> flowchart LR
>   C["Controller"] --> S["Service"]
>   S --> R["Repository"]
>   R --> D[("DB")]
>   C -. uses .-> T["DTOs in and out"]
> ```

## 5.7 Q. Design Splitwise

### Requirement analysis

- The user should be able to create an expense and add the people who are part of that expense.
- The app should be able to support different splitting logic, like whether the split should be done equally or unequally.
- There should be a way that tells the user how much they owe to someone and how much money they are owed.
- The user can create a group to share expenses.
- Different split methods should be available individually or in groups (strategy pattern).

> 💡 **Added explanation:** The strategy pattern lets us define each split method (equal, unequal, etc.) as its own class behind a common interface, so a new split method can be added without changing the existing code. See [1.7 Strategy Pattern](#17-strategy-pattern).

### Non-feature requirement analysis

- Do I need to produce a workable solution, or should it be just a class?
- Which format does the data need to be stored in, like in memory or in a database?
- Do I expose APIs for all the functionalities?

---

# 6. Java

> **Quick recap**
>
> - **Java foundation notes:** what Java is (WORA, platform independence), from source code to a running program, JDK vs JRE vs JVM, Java editions, the first program, variables and datatypes, keywords and operators.
> - **Java Labs (Java):** a practice project with 47 story-based challenges and 279 JUnit tests across 10 topics. You edit files under `src/main/java/` and run the tests with Maven.
> - **Java Labs (OOPS):** a practice project with 28 story-based challenges that teach OOP in four phases. Same workflow: edit the source files, run the tests, never change the tests.

## 6.1 Java Foundation Notes

### What is Java and why Java

- Java is a high-level, object-oriented, platform-independent programming language developed by James.
- Java -> **WORA** (Write Once, Run Anywhere) -> platform => OS and proc.
- Why Java? C and C++ were not platform independent, that is why Java.
- Java provides portability.
- Java also brings simplicity and security.

> 💡 **Added explanation:** "James" is James Gosling. "Platform" here means the operating system and the processor.

> ⚠️ **Check this:** the notes write "developed by James" only (probably James Gosling), and "platform => OS and proc." is shorthand for operating system and processor.

### From source code to running program

- Normal languages: Source --> Compiler --> Machine Code.
- Java: Source --> Compiler --> Bytecode (platform independent) --> Machine Code. That machine should have a JVM.

#### Bytecode

- When Java code is compiled, it is not converted directly into machine code.
- `source.java` --> `javac` (Java compiler) --> `bytecode.class` (the extension is `.class`)

> 💡 **Added explanation (diagram):** the Java compile and run flow.
>
> ```mermaid
> flowchart LR
>   A["source.java"] --> B["javac compiler"]
>   B --> C["bytecode.class"]
>   C --> D["JVM on any machine"]
>   D --> E["Machine code"]
> ```

#### JVM architecture

- `source.java` --> `javac` (Java compiler) --> `bytecode.class` (the extension is `.class`) --> Java Virtual Machine.
- The JVM has:
  - **Class loader:** it loads the `.class` into memory.
  - **Memory areas**
  - **Execution engine:** the JIT compiler and the interpreter.
  - **Garbage collector**
- These will convert the bytecode to machine code.

> 💡 **Added explanation (diagram):** the parts inside the JVM.
>
> ```mermaid
> flowchart TD
>   CL["Class loader"] --> MA["Memory areas"]
>   MA --> EE["Execution engine (JIT compiler and interpreter)"]
>   GC["Garbage collector"] --> MA
>   EE --> MC["Machine code"]
> ```

> 💡 **Added explanation:** JIT (Just-In-Time) compiles hot bytecode to machine code while the program runs. The garbage collector frees memory of objects that are no longer used.

### JDK, JRE, JVM relationship

#### JDK

- Java Development Kit.
- It provides the JRE, the compiler, the debugger, Java docs and development tools.

#### JRE

- Java Runtime Environment.
- Class libraries, like print or something like `console.log`.

`JDK` --> `JRE` --> `JVM`

> 💡 **Added explanation (diagram):** the JDK contains the JRE, which contains the JVM.
>
> ```mermaid
> flowchart LR
>   JDK["JDK (tools, compiler, debugger)"] --> JRE["JRE (class libraries)"]
>   JRE --> JVM["JVM"]
> ```

### Java editions

- **JSE:** Java Standard Edition
- **JEE:** Java Enterprise Edition
- **JME:** Java Micro Environment

> ⚠️ **Check this:** JME is normally called Java Micro Edition. The notes say "Micro Environment".

### First program

```java
public class HelloWorld {
    public static void main(String[] args) {
        // public means
        System.out.println("Hello world");
    }
}
```

- `public` means accessible by the JVM.
- `main` is a special method name recognized by the JVM, which tries to execute it.

> ⚠️ **Check this:** the comment `// public means` in the code is unfinished. The bullet below it ("accessible by the JVM") gives the meaning.

### Variables and datatypes

- A variable is a named memory location used to store data.

```java
int age = 22;
```

#### What is an identifier?

- It is a name given to a variable, class, method, package or interface.
- `class Student` ==> here `Student` is the identifier.

#### Naming conventions

- Use camelCase.

#### What is a datatype?

- It tells Java what type of data we will store there.

```java
datatype variableName = value;

int age = 21;
String name = "Suraj";
double price = 99.99;
```

#### What is a statically typed language?

- The datatype of a variable must be declared before compilation.

#### Types of datatypes

**Primitive**

1. **Integer:** `byte`, `short`, `int`, `long`
2. **Real number:** `float`, `double`
3. **Char**
4. **Boolean**

**Non-primitive**

- `String`
- Array
- Classes, interfaces
- Enums

> 💡 **Added explanation (diagram):** the two groups of datatypes.
>
> ```mermaid
> flowchart TD
>   D["Datatypes"] --> P["Primitive"]
>   D --> N["Non-primitive"]
>   P --> P1["byte, short, int, long"]
>   P --> P2["float, double"]
>   P --> P3["char"]
>   P --> P4["boolean"]
>   N --> N1["String"]
>   N --> N2["Array"]
>   N --> N3["Classes, interfaces"]
>   N --> N4["Enums"]
> ```

### Keywords

The notes only have the title "Keywords", followed by this example program.

```java
public class HelloWorld {
    public static void main(String[] args) {
        // public means
        int age =21;
        // Its a variable
        double marks =99.9;
        char grade='A';
        boolean isPlaced=true;
        System.out.println(age);
        System.out.println("Hello world");
        System.out.println("Hello world");
        System.out.println("Hello world");

    }
}
```

> ⚠️ **Check this:** the Keywords heading has no explanation of what a keyword is, only a code example. Also `// public means` is unfinished again.

> 💡 **Added explanation:** a keyword is a word reserved by Java with a fixed meaning (for example `public`, `class`, `int`, `boolean`). It cannot be used as an identifier.

### Operators

1. Arithmetic
2. Relational
3. Logical
4. Assignment

> ⚠️ **Check this:** the Operators list has only the names, with no explanation or examples yet.

> 💡 **Added explanation:** operators are symbols that act on values: arithmetic (`+`), relational (`>`), logical (`&&`), assignment (`=`).

## 6.2 Java Labs: Java

Folder: `LLD/JAVA/labs/java`. This is the "ChaiCode Java Labs" practice project: **47 real-world, story-based challenges** with **279 JUnit tests across 10 topics**. Each exercise puts you in a practical scenario, such as cinema ticketing, ATM withdrawals or email validation.

- You edit the Java files on your machine and run the tests with Maven.
- Only edit files under `src/main/java/`. Never change the test files.

> 💡 **Added explanation (diagram):** the working loop for every challenge.
>
> ```mermaid
> flowchart TD
>   A["Open a challenge file in src/main/java"] --> B["Read the Javadoc story and rules"]
>   B --> C["Replace Your code here with your code"]
>   C --> D["Run that challenge test class"]
>   D --> E{"All tests pass"}
>   E -- "No" --> F["Run one test method to debug"]
>   F --> C
>   E -- "Yes" --> G["Move to the next challenge"]
> ```

### 6.2.1 Prerequisites

#### Required

| Requirement | Minimum version | Why you need it |
|-------------|-----------------|-----------------|
| **Java JDK** | 17 or higher | Compiles and runs the lab code |
| **Internet connection** | - | First Maven run downloads JUnit and dependencies |
| **Terminal** | - | PowerShell, Command Prompt, or Mac/Linux terminal |

#### Optional (recommended)

| Tool | Why it helps |
|------|--------------|
| **VS Code** or **IntelliJ IDEA** | Edit Java with syntax highlighting and one-click test runs |
| **Extension Pack for Java** (VS Code) | Run individual tests from the editor |
| **Git** | Version control for your solutions |

#### You do NOT need

| Tool | Reason |
|------|--------|
| **Maven installed globally** | This project includes `mvnw` / `mvnw.cmd` (Maven Wrapper) |
| **Paid IDE license** | IntelliJ Community Edition is free and works fine |

#### System requirements

- Windows 10/11, macOS, or Linux.
- About 200 MB of disk space (more after the first Maven build in `target/`).
- JDK 17+ from Adoptium or Oracle.

### 6.2.2 Setup Guide

Follow these steps once, before you start solving challenges.

#### Step 1: Install Java JDK 17+

- **Windows:**
  1. Download JDK 17+ from Adoptium.
  2. Run the installer (keep the default options).
  3. Restart your terminal and IDE after the install.
- **macOS:**

  ```bash
  brew install openjdk@17
  ```

  Or download from Adoptium and install the `.pkg`.
- **Linux (Ubuntu/Debian):**

  ```bash
  sudo apt update
  sudo apt install openjdk-17-jdk
  ```

#### Step 2: Verify Java is installed

Open a terminal and run:

```bash
java -version
```

You should see output like:

```text
openjdk version "17.0.x" ...
```

Also check the compiler:

```bash
javac -version
```

- If either command is not found, Java is not on your PATH.
- Reinstall the JDK or add `JAVA_HOME` to your environment variables.

**Windows: set `JAVA_HOME` (if the IDE cannot find Java)**

1. Search **Environment Variables** in Windows.
2. Add a new system/user variable:
   - Name: `JAVA_HOME`
   - Value: `C:\Program Files\Eclipse Adoptium\jdk-17.x.x-hotspot` (your actual JDK path)
3. Add `%JAVA_HOME%\bin` to your `Path` variable.
4. Restart the terminal and IDE.

#### Step 3: Get the project on your machine

If you already have the folder, skip to Step 4.

```bash
# Example — clone or copy the project folder
cd C:\coding-room
# Your project should be at:
# C:\coding-room\chaicode-java-labs
```

#### Step 4: Open the project

- **VS Code:**
  1. **File → Open Folder**.
  2. Select `chaicode-java-labs` (the folder that contains `pom.xml`).
  3. Install **Extension Pack for Java** when prompted.
  4. Wait for the Java language server to finish loading (status bar, bottom-right).
- **IntelliJ IDEA:**
  1. **File → Open**.
  2. Select the `chaicode-java-labs` folder.
  3. IntelliJ detects Maven automatically. Click **Load Maven Project** if asked.

#### Step 5: First build (download dependencies)

Open a terminal **in the project root** (where `pom.xml` lives).

Windows (PowerShell or Command Prompt):

```powershell
cd C:\coding-room\chaicode-java-labs
.\mvnw.cmd test
```

macOS / Linux:

```bash
cd /path/to/chaicode-java-labs
chmod +x mvnw
./mvnw test
```

What to expect on the first run:

- Maven downloads JUnit and plugins (1 to 3 minutes depending on the network).
- You will see **many failing tests**. This is normal.
- Your job is to implement the methods and make the tests pass.

A successful first run looks like this:

```text
Tests run: 279, Failures: ..., Errors: ...
BUILD SUCCESS   ← build succeeded (tests may still fail until you write code)
```

If the build itself fails (compile errors, Maven not found), see 6.2.7 Troubleshooting.

#### Step 6: Fix the PowerShell execution policy (Windows only, if needed)

If you see:

```text
.\mvnw.cmd cannot be loaded because running scripts is disabled
```

Run once:

```powershell
Set-ExecutionPolicy -Scope CurrentUser RemoteSigned
```

Or use **Command Prompt** instead:

```cmd
cd C:\coding-room\chaicode-java-labs
mvnw.cmd test
```

#### Step 7: Confirm you are in the right folder

Your terminal should list these files:

```text
pom.xml
mvnw.cmd        (Windows) or mvnw (Mac/Linux)
README.md
src/
```

Always run Maven commands from this folder, not from `src/`.

> ⚠️ **Check this:** the notes use the project folder name `chaicode-java-labs` and a Windows path (`C:\coding-room`), but this folder in the repo is called `java`. Kept as written.

### 6.2.3 How to Run Tests

All commands assume you are in the project root. On Windows use `.\mvnw.cmd`, on macOS / Linux use `./mvnw`.

#### Run all tests (the entire lab)

Runs every test class in the project (279 tests).

```powershell
.\mvnw.cmd test
```

```bash
./mvnw test
```

Use this to check overall progress after completing several challenges.

Example output when done:

```text
Tests run: 279, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

#### Run one challenge (an entire test class)

Each challenge has one test class, for example `EmployeeBadgeTest` for `EmployeeBadge.java`.

```powershell
.\mvnw.cmd test -Dtest=EmployeeBadgeTest
```

```bash
./mvnw test -Dtest=EmployeeBadgeTest
```

More examples:

```powershell
.\mvnw.cmd test -Dtest=TicketPricingTest
.\mvnw.cmd test -Dtest=ShoppingCartTotalTest
.\mvnw.cmd test -Dtest=PalindromeCheckerTest
.\mvnw.cmd test -Dtest=LoanEMITest
```

This is the recommended way to work: solve one challenge, run its test class, then move on.

#### Run a single test case (one test method)

Use `ClassName#methodName` to run exactly one test.

```powershell
.\mvnw.cmd test -Dtest=EmployeeBadgeTest#managerBadge
```

```bash
./mvnw test -Dtest=EmployeeBadgeTest#managerBadge
```

More examples:

```powershell
.\mvnw.cmd test -Dtest=TicketPricingTest#childAge5Weekday
.\mvnw.cmd test -Dtest=PrimeCheckerTest#seventeenIsPrime
.\mvnw.cmd test -Dtest=RestaurantBillTest#standardBill
```

Use this when debugging one failing case without running the whole class.

#### Run multiple challenges (several test classes)

Separate the class names with commas (no spaces).

```powershell
.\mvnw.cmd test -Dtest=EmployeeBadgeTest,ProductListingTest,FitnessProfileTest
```

```bash
./mvnw test -Dtest=EmployeeBadgeTest,ProductListingTest,FitnessProfileTest
```

Run all tests in one topic (wildcard):

```powershell
# All variables challenges
.\mvnw.cmd test -Dtest=com.chaicode.variables.*Test

# All conditionals challenges
.\mvnw.cmd test -Dtest=com.chaicode.conditionals.*Test

# All for-loop challenges
.\mvnw.cmd test -Dtest=com.chaicode.forloop.*Test
```

Run multiple specific methods from the same class:

```powershell
.\mvnw.cmd test -Dtest=EmployeeBadgeTest#managerBadge+staffBadge
```

#### Quick reference: testing commands

| Goal | Command (Windows) |
|------|---------------------|
| Run **all** tests | `.\mvnw.cmd test` |
| Run **one challenge** | `.\mvnw.cmd test -Dtest=EmployeeBadgeTest` |
| Run **one test case** | `.\mvnw.cmd test -Dtest=EmployeeBadgeTest#managerBadge` |
| Run **multiple challenges** | `.\mvnw.cmd test -Dtest=TestA,TestB,TestC` |
| Run **whole topic** | `.\mvnw.cmd test -Dtest=com.chaicode.variables.*Test` |
| Compile only (no tests) | `.\mvnw.cmd compile` |
| Clean + full test run | `.\mvnw.cmd clean test` |

On Mac/Linux, replace `.\mvnw.cmd` with `./mvnw`.

#### Run tests from your IDE

- **VS Code:**
  1. Open a test file, for example `src/test/java/com/chaicode/variables/EmployeeBadgeTest.java`.
  2. Click **Run Test** above a `@Test` method (single case).
  3. Click **Run Tests** above the class name (whole challenge).
  4. Or open the **Testing** sidebar (flask icon) and run from there.
- **IntelliJ IDEA:**
  1. Open a test file.
  2. Green ▶ next to a method runs one test case.
  3. Green ▶ next to the class name runs all tests in that class.
  4. Right-click `src/test/java` → **Run 'All Tests'** for the full lab.

> 💡 **Added explanation:** `-Dtest=` is a Maven Surefire option that picks which test classes or methods to run.

### 6.2.4 Topics and Learning Order

#### Topics covered

| Topic | Package | Challenges | Concepts |
|-------|---------|------------|----------|
| Variables & Data Types | `variables` | 3 | `int`, `double`, `boolean`, `String`, records |
| Operators | `operators` | 4 | Arithmetic, comparison, logical, compound |
| Conditionals | `conditionals` | 12 | `if/else`, `switch`, ternary, validation |
| For Loop | `forloop` | 4 | Summation, factorial, primes, FizzBuzz |
| While Loop | `whileloop` | 4 | Digit manipulation, savings planner, ATM |
| Do-While Loop | `dowhileloop` | 3 | Survey input, PIN retry, order counting |
| Scanner | `scanner` | 3 | `java.util.Scanner`, parsing input |
| Methods | `methods` | 4 | Parameters, return types, overloading patterns |
| Arrays (1D & 2D) | `arrays` | 5 | Search, stats, matrices, gradebook |
| Strings & StringBuilder | `strings` | 5 | `String` methods, `StringBuilder`, validation |

#### Suggested learning order

1. **Variables** → `EmployeeBadge.java`, `ProductListing.java`, `FitnessProfile.java`
2. **Operators** → `RestaurantBill.java`, `SaleDiscount.java`, `TimeBreakdown.java`, `GameScoreComparer.java`
3. **Conditionals** → `TicketPricing.java` through `SeasonActivity.java` (12 challenges)
4. **For Loop** → `ShoppingCartTotal.java`, `FactorialCalculator.java`, `PrimeChecker.java`, `FizzBuzzCounter.java`
5. **While Loop** → `ATMWithdrawal.java`, `DigitSum.java`, `ReverseDigits.java`, `SavingsPlanner.java`
6. **Do-While Loop** → `SurveyAverage.java`, `PinValidator.java`, `PizzaOrders.java`
7. **Scanner** → `CafeOrder.java`, `StudentRegistration.java`, `SimpleCalculator.java`
8. **Methods** → `GeometryAreas.java`, `TemperatureConverter.java`, `LoanEMI.java`, `GreetingGenerator.java`
9. **Arrays** → `ClassroomStats.java`, `InventorySearch.java`, `CinemaSeats.java`, `MatrixAddition.java`, `GradebookAverage.java`
10. **Strings** → `PalindromeChecker.java`, `EmailValidator.java`, `SlugBuilder.java`, `TitleCase.java`, `CreditCardMask.java`

### 6.2.5 Project Structure

```text
chaicode-java-labs/
├── pom.xml
├── mvnw / mvnw.cmd
├── README.md
│
├── src/main/java/com/chaicode/
│   ├── variables/          ← YOU EDIT THESE
│   ├── operators/
│   ├── conditionals/       (12 real-world stories from ChaiCode)
│   ├── forloop/
│   ├── whileloop/
│   ├── dowhileloop/
│   ├── scanner/
│   ├── methods/
│   ├── arrays/
│   └── strings/
│
└── src/test/java/com/chaicode/
    └── ...                 ← DO NOT EDIT (JUnit tests)
```

### 6.2.6 How to Solve a Challenge

1. Open a challenge file (for example `src/main/java/com/chaicode/variables/EmployeeBadge.java`).
2. Read the Javadoc at the top. It explains the story, the rules, and the return values.
3. Replace `// Your code here` with your implementation.
4. Run that challenge's tests:

   ```powershell
   .\mvnw.cmd test -Dtest=EmployeeBadgeTest
   ```

5. If one test fails, run just that case to debug:

   ```powershell
   .\mvnw.cmd test -Dtest=EmployeeBadgeTest#managerBadge
   ```

6. When all tests in the class pass, move to the next challenge.

#### Conditionals challenges (from ChaiCode)

| # | Class | Test class | Story |
|---|-------|------------|-------|
| 01 | `TicketPricing` | `TicketPricingTest` | Starlight Cinema ticket pricing |
| 02 | `TrafficLight` | `TrafficLightTest` | SafeDrive traffic light simulator |
| 03 | `GradeCalculator` | `GradeCalculatorTest` | Ms. Parker's report cards |
| 04 | `WeatherAdvice` | `WeatherAdviceTest` | TrailBuddy hiking app |
| 05 | `LibraryCard` | `LibraryCardTest` | Maple Town Library |
| 06 | `ShippingCalculator` | `ShippingCalculatorTest` | ShopSwift store shipping |
| 07 | `CoffeeShop` | `CoffeeShopTest` | Bean & Brew Cafe |
| 08 | `TaxCalculator` | `TaxCalculatorTest` | Sam's freelance taxes |
| 09 | `PasswordStrength` | `PasswordStrengthTest` | SecureApp signup |
| 10 | `TipCalculator` | `TipCalculatorTest` | TipEasy restaurant |
| 11 | `ParkingFee` | `ParkingFeeTest` | City Central Parking |
| 12 | `SeasonActivity` | `SeasonActivityTest` | WanderLust Travel |

### 6.2.7 Troubleshooting

| Problem | What to do |
|---------|------------|
| `'java' is not recognized` | Install JDK 17+ from Adoptium. Set `JAVA_HOME` and add `%JAVA_HOME%\bin` to `Path`. Restart the terminal and IDE. |
| `'mvn' is not recognized` | You do **not** need global Maven. Always use `.\mvnw.cmd test`, not `mvn test`. |
| PowerShell blocks `mvnw.cmd` | Run `Set-ExecutionPolicy -Scope CurrentUser RemoteSigned`, or use Command Prompt: `mvnw.cmd test`. |
| First run is slow or fails on network | Check the internet connection. Retry `.\mvnw.cmd test`. A corporate proxy may require Maven proxy settings. |
| All tests fail with `expected X but was 0` or `was ""` | Normal before you write solutions. Implement the method in the challenge file. |
| `NullPointerException` in tests | Some challenges return objects (`BorrowResult`, `StudentInfo`, etc.). Your method is still returning `null`, so finish the implementation. |
| VS Code does not show Run Test buttons | Install **Extension Pack for Java**. Reload with `Ctrl+Shift+P` → **Developer: Reload Window**. Open the folder that contains `pom.xml`. |
| IntelliJ shows red errors but `mvnw test` works | **File → Invalidate Caches → Invalidate and Restart**, or right-click `pom.xml` → **Maven → Reload project**. |

#### Test reports on disk

After a test run, detailed reports are in:

```text
target\surefire-reports\
```

### 6.2.8 Progress Checklist

#### Variables & Data Types

- [ ] EmployeeBadge
- [ ] ProductListing
- [ ] FitnessProfile

#### Operators

- [ ] RestaurantBill
- [ ] SaleDiscount
- [ ] TimeBreakdown
- [ ] GameScoreComparer

#### Conditionals

- [ ] TicketPricing … SeasonActivity (12 total)

#### Loops

- [ ] ShoppingCartTotal, FactorialCalculator, PrimeChecker, FizzBuzzCounter
- [ ] ATMWithdrawal, DigitSum, ReverseDigits, SavingsPlanner
- [ ] SurveyAverage, PinValidator, PizzaOrders

#### Scanner

- [ ] CafeOrder, StudentRegistration, SimpleCalculator

#### Methods

- [ ] GeometryAreas, TemperatureConverter, LoanEMI, GreetingGenerator

#### Arrays

- [ ] ClassroomStats, InventorySearch, CinemaSeats, MatrixAddition, GradebookAverage

#### Strings

- [ ] PalindromeChecker, EmailValidator, SlugBuilder, TitleCase, CreditCardMask

Good luck. Start with `EmployeeBadge.java` and run `.\mvnw.cmd test -Dtest=EmployeeBadgeTest`.

## 6.3 Java Labs: OOPS

The folder `LLD/JAVA/labs/oops/` is a hands-on lab called **ChaiCode Java OOPS Labs**. It teaches Object-Oriented Programming in Java through **28 real-world, story-based challenges** (car rentals, UPI checkout, smart-home automation, sealed payment results, and more). There are **232 JUnit tests across 14 topics**.

You edit the Java files on your machine and run the tests with Maven. Only edit files under `src/main/java/`. Never change the test files.

The curriculum follows the [OOPS in Java Complete Notes](https://app.notion.com/p/OOPS-in-Java-Complete-Notes-3b7c3158e38d801b9551f209048fb582) in four phases: Foundations, Core Pillars, Intermediate OOP, Modern OOP.

> ⚠️ **Check this:** The notes say "14 topics", but the topics table lists only 12 (28 challenges in total). The intro also mentions "sealed payment results", which is not in the topics table or challenge index.

> 💡 **Added explanation:** The source folder also has an `abstraction` package (`DeliveryOrder`, `FoodDelivery`, `GroceryDelivery`) with no test class and no entry in the notes' tables. Its Javadoc is a Zippy delivery story: an abstract parent defines what every order must provide, and the two children decide how.

> 💡 **Added explanation (diagram):** The lab workflow from setup to done.
>
> ```mermaid
> flowchart LR
>     A["Install JDK 17+"] --> B["Open project folder with pom.xml"]
>     B --> C["First build: mvnw test"]
>     C --> D["Pick a challenge file"]
>     D --> E["Read Javadoc and write code"]
>     E --> F["Run that test class"]
>     F -->|"tests fail"| E
>     F -->|"all pass"| G["Next challenge"]
>     G --> D
> ```

### 6.3.1 Prerequisites

Everything you need before opening the project.

#### Required

| Requirement | Minimum version | Why you need it |
|-------------|-----------------|-----------------|
| **Java JDK** | 17 or higher | Compiles and runs the lab code |
| **Internet connection** | none | First Maven run downloads JUnit and dependencies |
| **Terminal** | none | PowerShell, Command Prompt, or Mac/Linux terminal |

#### Optional (recommended)

| Tool | Why it helps |
|------|--------------|
| **VS Code** or **IntelliJ IDEA** | Edit Java with syntax highlighting and one-click test runs |
| **Extension Pack for Java** (VS Code) | Run individual tests from the editor |
| **Git** | Version control for your solutions |

#### You do NOT need

| Tool | Reason |
|------|--------|
| **Maven installed globally** | The project includes `mvnw` / `mvnw.cmd` (Maven Wrapper) |
| **Paid IDE license** | IntelliJ Community Edition is free and works fine |

#### System requirements

- **Windows 10/11**, **macOS**, or **Linux**.
- About 200 MB disk space (more after the first Maven build in `target/`).
- JDK 17+ from [Adoptium](https://adoptium.net/) or [Oracle](https://www.oracle.com/java/technologies/downloads/).

### 6.3.2 Setup Guide

Follow these steps once before you start solving challenges.

#### Step 1: Install Java JDK 17+

- **Windows:**
  1. Download JDK 17+ from Adoptium.
  2. Run the installer (keep the default options).
  3. Restart your terminal and IDE after the install.
- **macOS:**

  ```bash
  brew install openjdk@17
  ```

  Or download from Adoptium and install the `.pkg`.
- **Linux (Ubuntu/Debian):**

  ```bash
  sudo apt update
  sudo apt install openjdk-17-jdk
  ```

#### Step 2: Verify Java is installed

Open a terminal and run:

```bash
java -version
```

You should see output like:

```text
openjdk version "17.0.x" ...
```

Also check the compiler:

```bash
javac -version
```

If either command is not found, Java is not on your PATH. Reinstall the JDK or add `JAVA_HOME` to your environment variables.

**Windows: set `JAVA_HOME` (if the IDE cannot find Java)**

1. Search **Environment Variables** in Windows.
2. Add a new system or user variable:
   - Name: `JAVA_HOME`
   - Value: `C:\Program Files\Eclipse Adoptium\jdk-17.x.x-hotspot` (your actual JDK path)
3. Add `%JAVA_HOME%\bin` to your `Path` variable.
4. Restart the terminal and IDE.

#### Step 3: Get the project on your machine

If you already have the folder, skip to Step 4.

```bash
# Example — clone or copy the project folder
cd ~/coding-playground
# Your project should be at:
# ~/coding-playground/chaicode-java-oops-labs
```

#### Step 4: Open the project

- **VS Code:**
  1. **File → Open Folder**.
  2. Select `chaicode-java-oops-labs` (the folder that contains `pom.xml`).
  3. Install **Extension Pack for Java** when prompted.
  4. Wait for the Java language server to finish loading (status bar, bottom-right).
- **IntelliJ IDEA:**
  1. **File → Open**.
  2. Select the `chaicode-java-oops-labs` folder.
  3. IntelliJ detects Maven automatically. Click **Load Maven Project** if asked.

#### Step 5: First build (download dependencies)

Open a terminal **in the project root** (where `pom.xml` lives).

Windows (PowerShell or Command Prompt):

```powershell
cd C:\coding-playground\chaicode-java-oops-labs
.\mvnw.cmd test
```

macOS / Linux:

```bash
cd /path/to/chaicode-java-oops-labs
chmod +x mvnw
./mvnw test
```

What to expect on the first run:

- Maven downloads JUnit and plugins (1-3 minutes depending on the network).
- You will see **many failing tests**. This is normal.
- Your job is to implement the classes and make the tests pass.

A successful first run looks like this:

```text
Tests run: 232, Failures: ..., Errors: ...
BUILD SUCCESS   ← build succeeded (tests may still fail until you write code)
```

If the build itself fails (compile errors, Maven not found), see [6.3.9 Troubleshooting](#639-troubleshooting).

#### Step 6: Fix PowerShell execution policy (Windows only, if needed)

If you see:

```text
.\mvnw.cmd cannot be loaded because running scripts is disabled
```

Run once:

```powershell
Set-ExecutionPolicy -Scope CurrentUser RemoteSigned
```

Or use **Command Prompt** instead:

```cmd
cd C:\coding-playground\chaicode-java-oops-labs
mvnw.cmd test
```

#### Step 7: Confirm you are in the right folder

Your terminal should list these files:

```text
pom.xml
mvnw.cmd        (Windows) or mvnw (Mac/Linux)
README.md
src/
```

Always run Maven commands from this folder, not from `src/`.

### 6.3.3 How to Run Tests

All commands assume you are in the project root.

- **Windows:** use `.\mvnw.cmd`
- **macOS / Linux:** use `./mvnw`

#### Run ALL tests (entire lab)

Runs every test class in the project (232 tests).

```powershell
.\mvnw.cmd test
```

```bash
./mvnw test
```

Use this to check overall progress after completing several challenges.

Example output when done:

```text
Tests run: 232, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

#### Run ONE challenge (entire test class)

Each challenge has one test class, e.g. `CarTest` for `Car.java`.

```powershell
.\mvnw.cmd test -Dtest=CarTest
```

```bash
./mvnw test -Dtest=CarTest
```

More examples:

```powershell
.\mvnw.cmd test -Dtest=LibraryBookTest
.\mvnw.cmd test -Dtest=PaymentTest
.\mvnw.cmd test -Dtest=SmartHomeTest
.\mvnw.cmd test -Dtest=MoneyTest
```

This is the recommended way to work: solve one challenge, run its test class, then move on.

#### Run a SINGLE test case (one test method)

Use `ClassName#methodName` to run exactly one test.

```powershell
.\mvnw.cmd test -Dtest=CarTest#describe
```

```bash
./mvnw test -Dtest=CarTest#describe
```

More examples:

```powershell
.\mvnw.cmd test -Dtest=StudentAdmissionTest#rejectsBlankName
.\mvnw.cmd test -Dtest=ReportCardTest#gradeFollowsMarks
.\mvnw.cmd test -Dtest=ShippingPartnerTest#cheapestPartnerWins
```

Use this when debugging one failing case without running the whole class.

#### Run MULTIPLE challenges (several test classes)

Separate class names with commas (no spaces).

```powershell
.\mvnw.cmd test -Dtest=CarTest,LibraryBookTest,MovieTicketTest
```

```bash
./mvnw test -Dtest=CarTest,LibraryBookTest,MovieTicketTest
```

Run all tests in one topic (wildcard):

```powershell
# All classes & objects challenges
.\mvnw.cmd test -Dtest=com.chaicode.classesobjects.*Test

# All encapsulation challenges
.\mvnw.cmd test -Dtest=com.chaicode.encapsulation.*Test

# All interface challenges
.\mvnw.cmd test -Dtest=com.chaicode.interfaces.*Test
```

Run multiple specific methods from the same class:

```powershell
.\mvnw.cmd test -Dtest=CarTest#refuel+describe
```

#### Quick reference: testing commands

| Goal | Command (Windows) |
|------|---------------------|
| Run **all** tests | `.\mvnw.cmd test` |
| Run **one challenge** | `.\mvnw.cmd test -Dtest=CarTest` |
| Run **one test case** | `.\mvnw.cmd test -Dtest=CarTest#describe` |
| Run **multiple challenges** | `.\mvnw.cmd test -Dtest=TestA,TestB,TestC` |
| Run **whole topic** | `.\mvnw.cmd test -Dtest=com.chaicode.classesobjects.*Test` |
| Compile only (no tests) | `.\mvnw.cmd compile` |
| Clean + full test run | `.\mvnw.cmd clean test` |

On Mac/Linux, replace `.\mvnw.cmd` with `./mvnw`.

#### Run tests from your IDE

- **VS Code:**
  1. Open a test file, e.g. `src/test/java/com/chaicode/classesobjects/CarTest.java`.
  2. Click **Run Test** above a `@Test` method (single case).
  3. Click **Run Tests** above the class name (whole challenge).
  4. Or open the **Testing** sidebar (flask icon) and run from there.
- **IntelliJ IDEA:**
  1. Open a test file.
  2. Green play button next to a method: run one test case.
  3. Green play button next to the class name: run all tests in that class.
  4. Right-click `src/test/java` and choose **Run 'All Tests'** for the full lab.

### 6.3.4 Topics Covered

The 12 topics are grouped into four phases. Each phase builds on the previous one.

| Phase | Topic | Package | Challenges | Concepts |
|-------|-------|---------|------------|----------|
| 1 | Classes & Objects | `classesobjects` | 3 | Blueprint vs instance, object state, independent objects |
| 1 | Constructors | `constructors` | 3 | Default/parameterized constructors, overloading, validation |
| 1 | `this` Keyword | `thiskeyword` | 3 | Field shadowing, fluent builders, constructor chaining |
| 1 | Access Modifiers | `accessmodifiers` | 1 | `private`, getters, no password getter, reflection checks |
| 2 | Encapsulation | `encapsulation` | 3 | Data hiding, validation in setters, write-only PIN |
| 2 | Inheritance | `inheritance` | 2 | `extends`, `super`, method overriding, `instanceof` |
| 2 | Polymorphism | `polymorphism` | 2 | Parent reference / child object, overloading + overriding |
| 3 | `static` Keyword | `statickeyword` | 3 | Static fields/methods, static blocks, static nested classes |
| 3 | `final` Keyword | `finalkeyword` | 2 | `final` fields, constants, immutable-style objects |
| 4 | Interfaces | `interfaces` | 2 | Multiple interfaces, default/static/private methods |
| 4 | Enums | `enums` | 2 | Enum fields, constant-specific behaviour, state machines |
| 4 | Records | `records` | 2 | Compact constructors, immutability, custom methods |

### 6.3.5 Suggested Learning Order

Work through the phases in order. Each phase builds on the previous one.

> 💡 **Added explanation (diagram):** The four phases in order.
>
> ```mermaid
> flowchart LR
>     P1["Phase 1: Foundations"] --> P2["Phase 2: Core Pillars"]
>     P2 --> P3["Phase 3: Intermediate OOP"]
>     P3 --> P4["Phase 4: Modern and Practical OOP"]
> ```

#### Phase 1: Foundations

1. **Classes & Objects** → `Car.java`, `LibraryBook.java`, `MovieTicket.java`
2. **Constructors** → `StudentAdmission.java`, `PizzaOrder.java`, `GymMembership.java`
3. **`this` Keyword** → `EmailBuilder.java`, `CricketTeam.java`, `RoomBooking.java`
4. **Access Modifiers** → `UserAccount.java`

#### Phase 2: Core Pillars

5. **Encapsulation** → `ReportCard.java`, `DigitalWallet.java`, `EmployeeSalary.java`
6. **Inheritance** → `Vehicle.java` (+ `Bike`, `Truck`), `Employee.java` (+ `Manager`, `Intern`)
7. **Polymorphism** → `Payment.java` (+ payment types, `PaymentProcessor`), `Notifier.java` (+ `SmsNotifier`, `EmailNotifier`)

#### Phase 3: Intermediate OOP

8. **`static` Keyword** → `TicketCounter.java`, `UnitConverter.java`, `AppConfig.java`
9. **`final` Keyword** → `TaxRules.java`, `GpsLocation.java`

#### Phase 4: Modern and Practical OOP

10. **Interfaces** → `SmartHome.java` (+ `Switchable`, `Dimmable`, devices), `ShippingPartner.java` (+ courier partners)
11. **Enums** → `CoffeeSize.java`, `OrderStatus.java`
12. **Records** → `Money.java`, `TemperatureReading.java`

### 6.3.6 Project Structure

```text
chaicode-java-oops-labs/
├── pom.xml
├── mvnw / mvnw.cmd
├── README.md
│
├── src/main/java/com/chaicode/
│   ├── classesobjects/     ← Phase 1: YOU EDIT THESE
│   ├── constructors/
│   ├── thiskeyword/
│   ├── accessmodifiers/
│   ├── encapsulation/      ← Phase 2
│   ├── inheritance/
│   ├── polymorphism/
│   ├── statickeyword/      ← Phase 3
│   ├── finalkeyword/
│   ├── interfaces/         ← Phase 4
│   ├── enums/
│   └── records/
│
└── src/test/java/com/chaicode/
    └── ...                 ← DO NOT EDIT (JUnit tests)
```

Some challenges include **supporting classes** in the same package (e.g. `Bike`, `Truck`, `UpiPayment`, `Switchable`). Read the Javadoc on the main challenge file. It tells you exactly which files to edit.

### 6.3.7 How to Solve a Challenge

1. Open a challenge file (e.g. `src/main/java/com/chaicode/classesobjects/Car.java`).
2. Read the Javadoc at the top. It explains the story, rules, and expected behaviour.
3. Replace `// Your code here` with your implementation.
4. Run that challenge's tests:

   ```powershell
   .\mvnw.cmd test -Dtest=CarTest
   ```

5. If one test fails, run just that case to debug:

   ```powershell
   .\mvnw.cmd test -Dtest=CarTest#describe
   ```

6. When all tests in the class pass, move to the next challenge.

#### Tips for OOP challenges

- Some tests use **reflection** to verify `private` fields, `static`/`final` modifiers, or that no getter exists. Follow the Javadoc exactly.
- When a challenge says "return a new object", mutating the original and returning `this` will fail.
- For inheritance/polymorphism challenges, implement **all** related classes listed in the Javadoc (subclasses, interfaces, etc.).
- Record and enum challenges may require a **compact constructor** or **constant-specific method body**. Check the rules in the Javadoc.

> 💡 **Added explanation:** Reflection means a test inspects a class at run time (for example, "is this field private?"). That is why a working method alone is not enough: the structure of the class must match the rules too.

### 6.3.8 Challenge Index

#### Phase 1: Foundations

| # | Class | Test class | Story |
|---|-------|------------|-------|
| 01 | `Car` | `CarTest` | ChaiRides fleet car rental |
| 02 | `LibraryBook` | `LibraryBookTest` | ChaiReads library borrowing |
| 03 | `MovieTicket` | `MovieTicketTest` | Starlight Cinema ticketing |
| 04 | `StudentAdmission` | `StudentAdmissionTest` | ChaiCode Academy admissions |
| 05 | `PizzaOrder` | `PizzaOrderTest` | Pizza Planet orders |
| 06 | `GymMembership` | `GymMembershipTest` | FitZone Gym memberships |
| 07 | `EmailBuilder` | `EmailBuilderTest` | ChaiMail fluent email builder |
| 08 | `CricketTeam` | `CricketTeamTest` | Gully Cricket League roster |
| 09 | `RoomBooking` | `RoomBookingTest` | StayEasy Hotels room booking |
| 10 | `UserAccount` | `UserAccountTest` | ChaiCode Login user account |

#### Phase 2: Core Pillars

| # | Class | Test class | Story |
|---|-------|------------|-------|
| 11 | `ReportCard` | `ReportCardTest` | St. Mary's report cards |
| 12 | `DigitalWallet` | `DigitalWalletTest` | ChaiPay digital wallet |
| 13 | `EmployeeSalary` | `EmployeeSalaryTest` | TechCorp payroll & PIN |
| 14 | `Vehicle` | `VehicleTest` | FleetGo delivery vehicles |
| 15 | `Employee` | `EmployeeTest` | TechCorp HR hierarchy |
| 16 | `Payment` | `PaymentTest` | ChaiKart checkout payments |
| 17 | `Notifier` | `NotifierTest` | PingMe notification service |

#### Phase 3: Intermediate OOP

| # | Class | Test class | Story |
|---|-------|------------|-------|
| 18 | `TicketCounter` | `TicketCounterTest` | Metro token machine |
| 19 | `UnitConverter` | `UnitConverterTest` | ChaiKitchen recipe converter |
| 20 | `AppConfig` | `AppConfigTest` | ChaiCode app settings |
| 21 | `TaxRules` | `TaxRulesTest` | KiranaKart GST calculator |
| 22 | `GpsLocation` | `GpsLocationTest` | ChaiRides GPS tracking |

#### Phase 4: Modern and Practical OOP

| # | Class | Test class | Story |
|---|-------|------------|-------|
| 23 | `SmartHome` | `SmartHomeTest` | ChaiHome smart automation |
| 24 | `ShippingPartner` | `ShippingPartnerTest` | ShopSwift courier partners |
| 25 | `CoffeeSize` | `CoffeeSizeTest` | Bean & Brew coffee sizes |
| 26 | `OrderStatus` | `OrderStatusTest` | Zippy order tracking |
| 27 | `Money` | `MoneyTest` | ChaiPay money record |
| 28 | `TemperatureReading` | `TemperatureReadingTest` | WeatherWise sensor readings |

### 6.3.9 Troubleshooting

#### `'java' is not recognized`

- Install JDK 17+ from Adoptium.
- Set `JAVA_HOME` and add `%JAVA_HOME%\bin` to `Path`.
- Restart the terminal and IDE.

#### `'mvn' is not recognized`

You do **not** need global Maven. Always use:

```powershell
.\mvnw.cmd test
```

Not `mvn test`.

#### PowerShell blocks `mvnw.cmd`

```powershell
Set-ExecutionPolicy -Scope CurrentUser RemoteSigned
```

Or use Command Prompt: `mvnw.cmd test`.

#### First run is slow or fails on network

- Check your internet connection.
- Retry: `.\mvnw.cmd test`.
- A corporate proxy may require Maven proxy settings.

#### All tests fail with `expected X but was 0`, `was ""`, or `was false`

Normal before you write solutions. Implement the methods in the challenge file.

#### `NullPointerException` in tests

Your method is still returning `null` (or a constructor body is empty). Finish the implementation. Read which method the stack trace points to.

#### `Expected IllegalArgumentException to be thrown, but nothing was thrown`

Your validation logic is missing. The Javadoc specifies exactly when to throw. Add the check before updating state.

#### Reflection test fails (`field is not private`, `method should be static`, etc.)

Some challenges require you to add access modifiers (`private`, `static`, `final`) or structure the class a certain way. The Javadoc calls these out explicitly. Re-read the "Rules" section.

#### VS Code does not show Run Test buttons

- Install **Extension Pack for Java**.
- Reload: `Ctrl+Shift+P` → **Developer: Reload Window**.
- Open the folder that contains `pom.xml`.

#### IntelliJ shows red errors but `mvnw test` works

**File → Invalidate Caches → Invalidate and Restart**, or right-click `pom.xml` → **Maven → Reload project**.

#### Test reports on disk

After a test run, detailed reports are in:

```text
target/surefire-reports/
```

### 6.3.10 Progress Checklist

The notes keep one tick-box (`- [ ]`) per challenge so you can mark each one done. Here they are grouped per topic.

#### Phase 1: Foundations

- **Classes & Objects:** Car, LibraryBook, MovieTicket
- **Constructors:** StudentAdmission, PizzaOrder, GymMembership
- **`this` Keyword:** EmailBuilder, CricketTeam, RoomBooking
- **Access Modifiers:** UserAccount

#### Phase 2: Core Pillars

- **Encapsulation:** ReportCard, DigitalWallet, EmployeeSalary
- **Inheritance:** Vehicle (+ Bike, Truck), Employee (+ Manager, Intern)
- **Polymorphism:** Payment (+ UpiPayment, CardPayment, CashPayment, PaymentProcessor), Notifier (+ SmsNotifier, EmailNotifier)

#### Phase 3: Intermediate OOP

- **`static` Keyword:** TicketCounter, UnitConverter, AppConfig
- **`final` Keyword:** TaxRules, GpsLocation

#### Phase 4: Modern and Practical OOP

- **Interfaces:** SmartHome (+ Switchable, Dimmable, SmartLight, SmartFan), ShippingPartner (+ BlueDartPartner, IndiaPostPartner)
- **Enums:** CoffeeSize, OrderStatus
- **Records:** Money, TemperatureReading

Good luck. Start with `Car.java` and run `.\mvnw.cmd test -Dtest=CarTest`!

---

# Notes to Double Check

These are the places in your notes that look unfinished, unclear or possibly wrong. They are also marked in the sections above.

**1. SOLID Principles**

- OCP notification example: the problem is in `single_responsibility/example4/problem`, the fix in `open_close/example4/better` (split across two principle folders).
- LSP bird example: main notes have `Penguin` throwing, the interview readme has `Ostrich` throwing and `Penguin` doing nothing (both are valid LSP breaks).
- Strategy notes say "an interface (class)" for `UPICompatible` / `RefundCompatible`, which is unclear (they are interfaces in code).
- Strategy notes stop mid-sentence twice ("we put these functions into the" and "two seperate classes one for the").
- `best/` readme builds the strategy inside the card (`new BankAccountRefundStrategy()`), which the notes themselves list as the "hard-wiring" caveat.
- "Where the examples live" says OCP/SRP examples have a runnable `Main.java`, but `single_responsibility/example4/problem` and `open_close/example4/better` have none.

**2. Dependency Inversion**

- Example 3: only the per-type registry lines are shown; no code for rules that apply to every expense (e.g. the $200 cap) and no `TripRule` implementation.

**3. Prototype Pattern**

- The brute force code uses `e.getBody.replace(---, "...")` (missing `()`, `---` placeholder); the notes also call it "regex".
- The copy constructor example creates and returns a new `Email`, which a real constructor cannot do.
- The last bullet "The driver class should not be the one" is unfinished.

**4. Builder Pattern**

- Setter pseudo-code uses `x = null` (assignment) instead of `x == null` (4.1).
- "Now i dont want to do validations in the setters rather than constructors" is unclear, and "This solution brings more solutions" likely means "problems" (4.2).
- Example strings miss the closing quote (`"Sanket)`), `setFirstName` is mixed with `age(27)`, and the age check silently returns on a bad value (4.4, 4.6).
- In Solution 5, `build()` calls `new User()` without passing the builder (4.5).
- In Solution 6, `lastname(y)` is written in a different case from `firstName` and `lastName` used in the call (4.6).
- Solution 7 is unfinished: "We can make" (4.7).

**5. Interview Questions**

- "graceful and extendible" is unfinished (probably "way").
- 5.6: the Pub-Sub point ("Seperate layer of Pub subs") is unfinished.

**6. Java**

- "developed by James" (probably James Gosling) and "platform => OS and proc." is shorthand.
- JME is written as "Java Micro Environment" (usually Micro Edition).
- The comment `// public means` in the code examples is unfinished.
- Keywords has only an example program, and Operators has only a list of names.
- The notes use the folder name `chaicode-java-labs` and Windows paths (`C:\coding-room`), but the folder in this repo is `java` (6.2.2, 6.2.5).
- The Windows setup steps (PowerShell policy, `JAVA_HOME`) are Windows-only, and the commands use `.\mvnw.cmd` first. On macOS use `./mvnw` (6.2.3).
- The "Conditionals challenges" table sits outside the original table of contents, and the checklist merges For, While and Do-While loops under one "Loops" heading (6.2.6, 6.2.8).
- 6.3 intro: notes say "14 topics" but the topics table lists only 12 (28 challenges).
- 6.3 intro: "sealed payment results" is mentioned but no sealed type appears in the topics table or challenge index.
- 6.3.4 / 6.3.8: an `abstraction` package (`DeliveryOrder`, `FoodDelivery`, `GroceryDelivery`) exists in the source but is missing from the notes' tables, index and checklist.
- 6.3.5: Phase 4 is called "Modern OOP" in the intro and "Modern & Practical OOP" in the headings.
- 6.3.2 Step 3: the example path and project name `chaicode-java-oops-labs` differ from the real folder name `oops`.

---

# Glossary

| Term | Meaning |
| ---- | ------- |
| **SOLID** | Five design principles: SRP, OCP, LSP, ISP, DIP. |
| **SRP** | Single Responsibility Principle: one reason to change per class. |
| **OCP** | Open/Closed Principle: open for extension, closed for modification. |
| **LSP** | Liskov Substitution Principle: a child can replace its parent without breaking the program. |
| **ISP** | Interface Segregation Principle: no class should depend on methods it does not use. |
| **DIP** | Dependency Inversion Principle: depend on abstractions, not concrete classes. |
| **Monster class / god class** | A class that does many unrelated jobs. |
| **Strategy pattern** | A family of interchangeable algorithms, each in its own class behind one interface. |
| **Context** | The object that holds a strategy and delegates the work to it (Order, Checkout, Cart, Ride, Ticket). |
| **Concrete strategy** | One class that implements the strategy interface in its own way. |
| **Design pattern** | A named, reusable solution to a common design problem. |
| **Gang of Four (GoF)** | The authors of the classic design patterns book, who defined Strategy. |
| **Polymorphism** | Calling the same method on different types and getting each type's own behaviour. |
| **Dynamic dispatch** | The runtime picks the right method for the actual object. |
| **Precondition / postcondition** | What must be true before a method runs / what it guarantees afterwards. |
| **Invariant** | A rule about an object's state that must always hold. |
| **is-a vs behaves-as** | A real-world "is a" link is not enough for inheritance. The child must behave like the parent. |
| **Fat interface** | An interface with too many methods for most of its implementers. |
| **Role interface** | A small interface for one capability (Printer, Scanner, Flyable). |
| **Composition root** | The place (like `Main`) where objects are created and wired together. |
| **Composite strategy** | A strategy that holds a list of other strategies, for example for split payment. |
| **Decorator** | A wrapper that adds behaviour around another object, for example surge pricing around a fare strategy. |
| **State pattern** | Like Strategy in shape, but the object moves between states itself. |
| **Factory** | Code that decides which object to create. |
| **DRY** | Don't Repeat Yourself: write shared logic once. |
| **Sealed interface** | A Java interface with a fixed, closed set of implementers. |
| **Lambda** | A short inline function, such as `(a, b) -> a - b`. |
| **Abstraction** | An interface or abstract class that describes what to do without saying how. |
| **Repository** | A class that hides how data is saved or loaded (for example MySQL or Mongo). |
| **Constructor injection** | Passing a dependency into a class through its constructor instead of creating it inside. |
| **Dependency injection (DI)** | A technique where something outside the class hands it the objects it needs. |
| **IoC (Inversion of Control)** | The wider idea that a framework or the caller controls how objects are created and flow. |
| **Registry** | A lookup that says which rules apply to which type. |
| **Fake / stub** | A simple stand-in object used in tests instead of the real one. |
| **OCP (Open/Closed Principle)** | Open for extension, closed for modification. |
| **SRP (Single Responsibility Principle)** | A class should have one reason to change. |
| **Prototype pattern** | Create new objects by copying an existing one that knows how to copy itself. |
| **Copy constructor** | A constructor that builds a new object from an existing object of the same class. |
| **Expensive constructor** | A constructor that does slow work (DB connection, file IO) every time it runs. |
| **Tight coupling** | Two pieces of code that depend heavily on each other's details. |
| **Driver class** | The class (like `Main`) that runs the example and creates the objects. |
| **Builder pattern** | A design pattern where a separate `Builder` object collects and validates the values step by step, then creates the final object. |
| **Immutable object** | An object whose values cannot change after it is created, so setters cannot be used on it. |
| **Constructor overloading** | Having several constructors in one class that take different parameters. |
| **Constructor bloating** | A constructor (or many constructors) that grows too large because of many parameters and validations. |
| **Method chaining** | Calling methods one after another on the same object, because each method returns that object. |
| **Getter / setter** | Methods that read (get) or change (set) a private property of an object. |
| **Algo Easy** | A problem where the algorithm is simple and the focus is on design quality. |
| **Extendible** | Easy to add new features without rewriting existing code. |
| **OOPS** | Object-oriented programming (the notes' spelling). |
| **Feature requirements** | What the solution should do. |
| **Non-feature requirements** | The solution requirements: how far to build it, where the data lives, and how it runs (CLI or REST API). |
| **v0** | The first shippable version of a product. |
| **Service layer** | The layer that holds the business logic. |
| **Repository layer** | The only layer that talks to the DB. It holds the DB queries. |
| **Controller layer** | Accepts the request, calls the service, shapes the response and sends it back. |
| **DTO** | Data Transfer Object: data moving into or out of the system. |
| **Pub-Sub** | Publish-subscribe: a messaging layer where publishers send events and subscribers receive them. |
| **WORA** | Write Once, Run Anywhere: the same compiled Java code runs on any OS with a JVM. |
| **Bytecode** | The platform-independent `.class` code that `javac` produces. |
| **javac** | The Java compiler. |
| **JVM** | Java Virtual Machine: runs bytecode on a machine. |
| **JIT compiler** | Compiles bytecode to machine code while the program runs. |
| **Class loader** | The JVM part that loads `.class` files into memory. |
| **Garbage collector** | The JVM part that frees memory of unused objects. |
| **JDK** | Java Development Kit: tools to write and compile Java, includes the JRE. |
| **JRE** | Java Runtime Environment: the class libraries plus the JVM needed to run Java. |
| **JSE / JEE / JME** | Java Standard, Enterprise and Micro editions. |
| **Identifier** | The name of a variable, class, method, package or interface. |
| **Statically typed** | The type of every variable is fixed and declared before compilation. |
| **Primitive type** | A basic built-in type such as `int`, `double`, `char`, `boolean`. |
| **Non-primitive type** | A type such as `String`, an array, a class, an interface or an enum. |
| **Maven Wrapper (`mvnw`)** | A script in the project that downloads and runs the right Maven version, so Maven need not be installed globally. |
| **JUnit** | A Java testing framework. The labs use it to check your solutions. |
| **Javadoc** | The documentation comment at the top of a Java file. Here it holds each challenge's story and rules. |
| **`JAVA_HOME`** | An environment variable that points to the JDK install folder. |
| **Surefire reports** | The folder (`target\surefire-reports\`) where Maven writes detailed test results. |
| **Maven** | Build tool that compiles the code, downloads libraries and runs tests. |
| **Reflection** | Inspecting a class at run time, e.g. to check that a field is `private`. |
| **Compact constructor** | Short constructor form of a record, used for validating its fields. |
| **Constant-specific method body** | An enum constant that has its own overriding method. |
