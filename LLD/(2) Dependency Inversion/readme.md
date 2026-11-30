# Dependency Inversion Principle

- The principle says that higher-level objects should never depend on concrete implementations of a lower-level object. In simple words, one class should avoid, as much as possible, any dependency on other concrete classes.
- Service classes are those which contain the core business logic. They are the main algorithm-driven classes.

> 💡 **Added explanation:** the principle in one line: high-level and low-level classes should both depend on an abstraction (an interface), not on each other's concrete classes. The examples below show this step by step.
