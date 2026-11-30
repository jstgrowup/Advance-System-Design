# Builder Pattern

## Question

We want to create a `User` class with multiple attributes like first name, last name, age, email, password, etc. We also need to add a bunch of validations, and some of them might combine two or more attributes.

```java
class User {
    String firstName;
    String lastName;
    String email;
    String password;
    int age;
}
```

### Problem with public properties

- All the properties have public visibility.
- When a property is public, it can also be changed from outside.

```java
u = new User();
u.firstName = ...
```

- This is now possible, but maybe we don't want an empty `firstName`. That is our validation.
- If we keep things public, we can't enforce validations.

### Private properties with getters and setters

- Now let's assume all of these properties are private.
- No one will be able to modify the properties outside of the class.
- People won't even be able to access the properties outside the class.
- We can introduce getter and setter functions:

```java
void setFirstName(String x) {
    if (x = null or x.length() == 0) {
        throw
    }
    this.firstName = x
}
```

- But the issue is that the object is already created, because it was created using the default constructor.
- Until we manually call all the relevant setters, this object is invalid, as it does not go through any validations.

## Solution 2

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

- This solution brings more problems:
  1. There are so many attributes passed to the constructor that we have to remember the order of the parameters. Adding a new parameter is also a headache, and the client code will be less readable.
  2. Let's say we add a parameter called `company`, and it is not a mandatory parameter.
     - Because of that, we have to add a validation. Not every user is associated with a company, but if the user is associated with a company, then it should be a valid company only.
     - Now this `company` handling will create unmanageable code.
  3. We have to manually pass `null` for the params which are not required, every time during object creation.
- Now I don't want to do the validations in the setters rather than in the constructors.
- But what if it is an immutable object? Setters won't help.

## Solution 3

- We can make multiple constructors.
- Not every language supports multiple constructors. In Java it is called constructor overloading.
- If there are N versions of the constructor, with different orders of taking the params, we get a new problem.
- Now the problem is: we want a validation, but we don't want constructor bloating.

## Solution 4

- What if, rather than passing all the params in one go and getting confused about the order of the params, we wrap the params inside a data structure?
- So we club (group) the values together, and then we don't have any constraint on order (hashmap, unordered_map, dict, object).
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

- This will contain all the properties of our main `User` class.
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

```java
b = new Builder()
b.setFirstName("Sanket)
b.setLastName("Singh)
b.age(27)
u = new User(b)
```

## Solution 5 (slightly fancy)

```java
class Builder {
    Builder() {}

    User build() {
        return new User()
    }
}
```

Now the object creation looks like this:

```java
b = new Builder()
b.setFirstName("Sanket)
u = b.build()
```

## Solution 6 (slightly better)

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

## Solution 7

- The `User` constructor is public, so someone can call it with a `null`.
- If we want to technically ensure this, we can make it private. But the issue is that the builder will not be able to call it either.
- We can make

> 💡 **Added explanation:** the notes stop here. The usual fix is to make the `User` constructor private and put `Builder` inside `User` as a static nested class, because a nested class can call the private constructor.
