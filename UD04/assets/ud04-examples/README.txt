# Unit 4 examples

The examples of the notes of Unit 4 (files 2 to 5), already written, in a Maven project. It has the same
`pom.xml` as the [starter project](../ud04-starter.zip). Use it to run and compare the examples. You learn
more if you write them yourself in the starter project.

It does not include:

- The **solutions of the exercises**: they are in the notes, folded under each exercise.
- The **Spring Boot** examples of section 3.9: they need other dependencies.
- The **short fragments** without a file name: they show one change to a class of this project
  (for example, using `SqliteContactRepository` in `ContactsApp`, section 3.7).

`VirtualWeather`, `InjectionDemo` and `WeatherApp` have some extra lines that the notes leave out
(imports, records, a `main()`), so that they run on their own.

## How to run them

Open the `pom.xml` in IntelliJ IDEA (**File → Open**, **Open as Project**) and run a class with the green arrow
next to its `main()`, or with Maven:

```bash
./mvnw compile exec:java -Dexec.mainClass=WeatherNow        # in PowerShell: .\mvnw.cmd ... "-Dexec.mainClass=WeatherNow"
./mvnw compile javafx:run -Djavafx.mainClass=WeatherApp     # the JavaFX example
```

To start `WeatherApp` with the green arrow, use the `main()` of its inner class `WeatherApp.Launcher`.
`WeatherApp` itself has no `main()`: a class that extends `Application` and runs from the classpath stops
with "JavaFX runtime components are missing" (in Spanish, Java shows a wrong message about `main()`).

The clients of file 2 need Internet access. `ContactsSmokeTest` and `LatencyTest` need `ContactsApp`
running in another window (port 7070).

## Classes

| Class | What it is | Section |
|---|---|---|
| `WeatherNow` | First request with `HttpClient` | 2.1 |
| `JsonDemo` | Jackson: JSON text ↔ Java objects | 2.3 |
| `WeatherJson` | The answer of Open-Meteo in records | 2.3 |
| `TodoClient` | `POST`, `PUT` and `DELETE` | 2.4 |
| `Retry` | Retries with exponential backoff (no `main()`) | 2.5 |
| `ParallelWeather` | Five requests at the same time with `sendAsync()` | 2.6 |
| `VirtualWeather` | The same with virtual threads | 2.6 |
| `ApiClient` | A reusable client (no `main()`) | 2.7 |
| `WeatherApp` | A JavaFX client (run `WeatherApp.Launcher`) | 2.8 |
| `JdkServer` | A service with the server of the JDK | 3.1 |
| `HelloJavalin` | First service with Javalin | 3.2 |
| `Contact`, `NewContact` | Records of the contacts service | 3.4 |
| `ContactRepository`, `InMemoryContactRepository` | Where the contacts are stored | 3.5 |
| `ContactController`, `ContactsApp` | The contacts service | 3.5 |
| `ApiError` | One format for all the errors | 3.6 |
| `SqliteContactRepository` | The contacts in SQLite | 3.7 |
| `ContactsSmokeTest` | Tests of the service with `HttpClient` | 3.8 |
| `RequestStats` | Metrics of the service (no `main()`) | 4.6 |
| `LatencyTest` | A load test | 4.7 |
| `InjectionDemo` | SQL injection, and how to avoid it | 5.1 |
| `PasswordHasher` | Storing passwords (no `main()`) | 5.3 |
| `TokenService` | Opaque tokens (no `main()`) | 5.4 |
| `Role` | Roles in Javalin (no `main()`) | 5.5 |
| `FieldCipher` | Encrypting stored data (no `main()`) | 5.6 |
