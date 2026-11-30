# Prototype Pattern

## Problem

- Let's say we have an object of a class, and we want to create a copy of this object.

## Scenario where this problem can come up

- Let's say we have a chess board.
- We have a piece class, and we might need to create multiple copies of the same piece, for example pawns.
- Instead of creating new instances of a pawn, we can create copies of one pawn.
- Maybe the constructor call is expensive, and that is why.

## Example of expensive constructor calls

- Examples: DB connection calls, file IO, and an email object (`Email` instance). These are constructor calls, and they are expensive constructor calls.
- Say we have an email class, and we create a new object every time we send an email.
  - The constructor does file IO to load the template file, and then does string manipulation to update the template for each user.
  - Here the file IO is expensive, because the body will be different and the recipients will be different.

## Solutions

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
- Now the copy object doesn't have to load the body again. It only replaces the regex portion, using `replace`.
- The base class will be in the driver class.
- The question is: are there any problems or issues in this approach?

Problems with this approach:

1. This approach violates the DRY principle. (To resolve DRY we would create a function for it.) Still, it violates the OCP.
2. OCP, why? If the attributes change tomorrow, then the copies will also have to be changed. It violates the SRP as well.

- There is also a tight coupling between the function and the class.

### Improvement 1

Problems:

1. We decided to put the function that creates the copies outside the class. But what if we put the new copy function inside the class itself? That can technically help us.
2. So the cloning of the object will be handled by the class only.

### Improvement 2

1. Solution: a copy constructor, as in C++, such that we write a class like this:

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

Problem with the current solution:

- Let's say we have a class A, and it has a copy constructor.
  - Class B extends class A.
  - The problem is: I want a copy of B.
  - I will do something like `B obj = new A(Sample)`.
- We cannot do this. B needs to have its own child constructor.
- If B has a copy constructor, then it will need an object of A.
- If we forget to add a copy constructor, that is also a problem.

### Improvement (final): the object copies itself

- How about the object whose copy has to be created gives its own cloning method?
- `sample.clone()`
- This method will be implemented in the corresponding class itself.
- The `Copiable` class is just the Prototype pattern.
- The driver class should not be the one

> 💡 **Added explanation:** Prototype pattern: new objects are made by copying an existing object (the prototype) through a method the object itself provides, instead of building them from scratch. The last bullet in the notes looks unfinished; it probably means the driver class should not be the one that creates the copies.
