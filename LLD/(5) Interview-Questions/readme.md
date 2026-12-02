# Interview Questions

- Problem statement => Algo Easy
- We have to implement a working solution that handles the code base in a graceful and extendible
- Are you considering the SOLID, OOPS and design patterns principles or not?

> 💡 **Added explanation:** the second bullet looks unfinished; it probably ends with "way" ("in a graceful and extendible way").

## Types of problems

1. Management system
2. Game related
3. Infra questions → designing a cache, designing a logger, designing a distributed queue, etc.
4. Product → Splitwise, BookMyShow (booking flow)
5. E-commerce like Flipkart

## What the Code Should Look Like

- The code should be in a state where, as v0 of a product, it can be shipped.

## Interview Tips

- Always ask clarifying questions while reading the question.
- If there is a take-home assignment, there is a good chance you have to write unit tests, even if it is not mentioned. It is better to write the test cases.

## Requirement Analysis

### Feature Requirements

- Sometimes they are already given, and sometimes you have to figure them out.
- ![Uber feature requirements](./uber.png)
- Feature requirements are not given when the problem is not well defined.
- What the solution should do.

### Non-Feature Requirements

- These are the solution requirements.
- Are we expected to deliver a working, running solution, or just focus on the initial entities and other classes, because that is the passing criteria?
- How do you want the data to be handled? Should we set up an in-memory DB, or do we need to connect to a prod DB?
- What is the mode of running expected? Should we make a CLI application, or do we need to expose network APIs like a REST API?
- We are expected to produce running code + CLI/REST API + DB interaction (in-memory, SQL, anything).

## Design Approach

- First, start by figuring out the DB schemas.
- Any DB interaction should happen via the repository pattern (repository layer).

### Why a Repository Layer?

- Business logic lives in the **service layer**.
  - If anything changes in the DB, say from SQL to Mongo, we would have to change the service layer.
  - This goes against the SOLID principles. The only reason I should change the service logic is the business logic, that's it.
- If you write the DB logic in the service layer, then changing the schema means touching the service layer, and the tests for the service will also change.
- So we make a new layer called the **repository layer**.
  - Its only responsibility is the DB queries, that's it.
  - Only the repository layer calls the DB, that's it.
- If it is in-memory storage, then we can call it the memory manager class inside the RAM.
  - It is a HashMap (a booking map), and this will communicate with the repository layer, just like before.

> 💡 **Added explanation:** The SOLID principle here is the Single Responsibility Principle: a class should have only one reason to change.

## Layers and Other Points

- In the majority of cases, they go with SQL.
- **Controller layer:** it should be there. It accepts the request, calls the service, does the response modifications, and sends the response back to the top.
- **Exception handling:** it should also be handled, and there should be exception classes as well.
- **DTO layer:** any data that is transferred inside the system, whatever is coming in and whatever is going out of the system, is a DTO layer.
- **Schema / Models:** this layer is also important. This is where the DB connection will go.
- **Separate layer of Pub-Sub.**

> 💡 **Added explanation:** DTO stands for Data Transfer Object: a simple object used to carry data between layers, separate from the DB models.

> 💡 **Added explanation:** The Pub-Sub point is unfinished. Pub-Sub (publish-subscribe) is a messaging layer where publishers send events and subscribers receive them without knowing each other.

## Q. Design Splitwise

### Requirement Analysis

- The user should be able to create an expense and add the people who are part of that expense.
- The app should be able to support different splitting logic, like whether the split should be done equally or unequally.
- There should be a way that tells the user how much they owe to someone and how much money they are owed.
- The user can create a group to share expenses.
- Different split methods should be available individually or in groups (strategy pattern).

> 💡 **Added explanation:** The strategy pattern lets us define each split method (equal, unequal, etc.) as its own class behind a common interface, so a new split method can be added without changing the existing code.

### Non-Feature Requirement Analysis

- Do I need to produce a workable solution, or should it be just a class?
- Which format does the data need to be stored in, like in memory or in a database?
- Do I expose APIs for all the functionalities?
