<p align="center">
  <img src="https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21"/>
  <img src="https://img.shields.io/badge/Version-1.2.15-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white" alt="Version 1.2.15"/>
  <img src="https://img.shields.io/badge/License-Apache_2.0-151515?style=for-the-badge&logo=apache&logoColor=white" alt="License"/>
</p>

<h1 align="center">erwin</h1>

<p align="center">
  <b>A lightweight and practical Java utility library</b><br>
  <i>Focused on exception guards, null-safe access, Lambda adapters, reflection helpers, and Stream forking</i>
</p>

<p align="center">
  <a href="./README_zh.md">中文</a>
</p>

---

## Module Matrix

```
erwin
├── exception : Conditional exception guards and message formatting
├── lang      : Null-safe access, variable validation, and generic type resolution
├── lambda    : Checked-exception Lambda adapters and LambdaMetafactory helpers
└── stream    : Fork one Stream into multiple result pipelines
```

---

## 60-Second Setup

```xml
<dependency>
    <groupId>io.github.fbbzl</groupId>
    <artifactId>erwin</artifactId>
    <version>1.2.15</version>
</dependency>
```

Requires Java 21 or later.

```bash
mvn test
mvn package
```

---

## Core Powers

### Conditional Guards

`Throws` provides condition-based exception throwing, while `Vars` adds a require-style validation layer on top of it.

```java
import org.fz.erwin.exception.Throws;
import org.fz.erwin.lang.Vars;

Vars.requireNotBlank(username);
Vars.requireNotEmpty(userList);

Throws.ifTrue(pageSize > 100, "page size must be <= {}", 100);
Throws.ifEmpty(userList, "user list can not be empty");
```

### Null-Safe Access

`NullSafe` wraps a potentially null access chain in a Lambda. It is handy for simple read paths where nested null checks would be noisy.

```java
import org.fz.erwin.lang.NullSafe;

Integer length = NullSafe.nullDefault(
        () -> user.getProfile().getName().length(),
        0
);
```

### Checked Exception Lambda Adapters

`Try` adapts functions that throw checked exceptions into standard JDK functional interfaces, wrapping failures as runtime exceptions.

```java
import org.fz.erwin.lambda.Try;

List<String> contents = paths.stream()
        .map(Try.apply(Files::readString))
        .toList();
```

### Lambda Metadata and Reflection Helpers

`LambdaMetas` uses `LambdaMetafactory` to create functional entry points for constructors, getters, and setters.

```java
import org.fz.erwin.lambda.LambdaMetas;

Supplier<User> constructor = LambdaMetas.lambdaConstructor(User.class);
Function<User, String> getter = LambdaMetas.lambdaGetter(User.class, String.class, "getName");
BiConsumer<User, String> setter = LambdaMetas.lambdaSetter(User.class, String.class, "setName");
```

### Stream Forking

`StreamForks` lets multiple Stream pipelines consume the same source data and collect different results from a single entry point.

```java
import org.fz.erwin.stream.StreamForks;

StreamForks.ForkResult result = StreamForks.of(List.of(1, 2, 3, 4))
        .fork("sum", stream -> stream.mapToInt(Integer::intValue).sum())
        .fork("even", stream -> stream.filter(i -> i % 2 == 0).toList())
        .done();

Integer sum = result.get("sum");
List<Integer> even = result.get("even");
```

---

## Tech Stack

| Technology | Version |
|------------|---------|
| Java | 21 |
| Lombok | 1.18.48 |
| Apache Commons Lang | 3.22.0 |
| Apache Commons Collections | 4.6.0 |
| Apache Commons IO | 2.22.0 |
| Apache Commons Codec | 1.23.0 |
| Apache Commons Text | 1.15.0 |
| Guava | 33.8.0-jre |
| Failsafe | 3.3.2 |

---

## License

[Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0)

<p align="center">
  <sub>Made with love by <a href="https://github.com/fbbzl">fengbinbin</a></sub>
</p>

