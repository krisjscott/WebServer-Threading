# Java WebServer — Threading Models

A hands-on learning project that implements the same TCP echo server in three progressively more scalable threading models, and benchmarks them with Apache JMeter.

---

## Project Structure

```
Webserver/
├── SingleThreaded/
│   ├── Server.java       # One client at a time
│   └── Client.java
├── Multithreaded/
│   ├── Server.java       # One new thread per client
│   └── Client.java       # Spawns 10 concurrent client threads
├── Pooling/
│   └── Server.java       # Fixed thread pool (10 threads)
├── TCP Sampler.jmx       # JMeter TCP test plan
└── Thread Group.jmx      # JMeter thread group config
```

---

## Concepts Covered

### 1. Single-Threaded Server (`SingleThreaded/`)

The server opens a `ServerSocket` and handles one client at a time inside a `while(true)` loop. It blocks on `accept()` until a client connects, handles it, closes the client socket, then loops back.

**Key facts:**
- Only one client is served at a time; every other client waits in the OS accept queue.
- Simple and easy to reason about — no concurrency concerns.
- `setSoTimeout(10000)` causes `accept()` to throw `SocketTimeoutException` after 10 s of inactivity; the catch block prints the stack trace and the loop retries.
- `PrintWriter` must be constructed with `getOutputStream()` + `autoFlush=true` so data is actually written to the socket — **not** with `socket.toString()`.

**Bottleneck:** one slow client blocks all others.

---

### 2. Multi-Threaded Server (`Multithreaded/`)

Every accepted connection is handed off to a **new `Thread`** immediately, so the main loop is free to call `accept()` again right away.

```java
Socket acceptedSocket = serverSocket.accept();
Thread thread = new Thread(() -> server.getConsumer().accept(acceptedSocket));
thread.start();
```

The `Consumer<Socket>` lambda encapsulates the per-client logic (write response → close socket). The old anonymous-class form is left as a comment to show the lambda equivalence.

**Key facts:**
- True concurrency — many clients served simultaneously.
- Thread creation has overhead: each connection pays the JVM cost of spawning and garbage-collecting a `Thread` object.
- Unbounded: 10 000 concurrent clients → 10 000 threads → possible OOM / OS thread limit exhaustion.

**Bottleneck:** uncontrolled thread growth under heavy load.

---

### 3. Thread-Pool Server (`Pooling/`)

Uses a **`ExecutorService` backed by a fixed thread pool** (`Executors.newFixedThreadPool(10)`). Incoming sockets are submitted as tasks; the pool queues them if all 10 threads are busy.

```java
server.threadPool.execute(() -> {
    server.handleClient(acceptedSocket);
});
```

**Key facts:**
- Bounded concurrency: at most 10 threads are ever active, regardless of connection rate.
- JVM reuses threads — no per-connection thread creation cost.
- Excess connections wait in an internal `LinkedBlockingQueue` instead of crashing the server.
- `threadPool.shutdown()` in the `finally` block ensures graceful drain on exit.

**Bottleneck:** under extreme load, the queue grows without bound (can still OOM, but far later than the multithreaded approach).

---

## Sockets & I/O Primer

| Class | Role |
|---|---|
| `ServerSocket` | Listens on a port; `accept()` returns a connected `Socket` |
| `Socket` | Represents one TCP connection (client ↔ server) |
| `PrintWriter(out, true)` | Writes text to the socket; `autoFlush=true` sends data immediately |
| `BufferedReader` | Reads lines from the socket input stream |

---


### Resource / Logic

| File | Issue | Fix |
|---|---|---|
| `Pooling/Server.java` | Field initialized to `newCachedThreadPool()` then immediately overwritten in the constructor | Removed the field initializer; the constructor assignment alone is sufficient |
| `Pooling/Server.java` | `clientSocket` not closed after `handleClient` writes; only the `PrintWriter` was in the try-with-resources | Add `clientSocket.close()` or wrap it in try-with-resources |

#
### Naming Conventions

| File | Variable | Issue |
|---|---|---|
| `SingleThreaded/Server.java` | `Socket` | Local variable shadowed the `Socket` class name; renamed to `serverSocket` |
| `SingleThreaded/Client.java` | `Line` | Should be `line` (Java local variables are camelCase, lowercase first letter) |
| `Multithreaded/Client.java` | `Line` | Same |

---

## Running the Servers

Compile from the project root:

```bash
javac SingleThreaded/*.java
javac Multithreaded/*.java
javac Pooling/*.java
```

Run a server, then the matching client in a second terminal:

```bash
# Single-threaded
java SingleThreaded.Server
java SingleThreaded.Client

# Multi-threaded (client spawns 10 threads)
java Multithreaded.Server
java Multithreaded.Client

# Thread-pool
java Pooling.Server
```

---

## Load Testing with JMeter

The project includes two JMeter test plans:

- **`TCP Sampler.jmx`** — sends raw TCP messages to port 8080.
- **`Thread Group.jmx`** — configures concurrent virtual users.

Observations from testing:
- **Single-threaded**: requests queue up; throughput is limited to one request at a time.
- **Multi-threaded**: handles concurrent load well but thread count scales linearly with connections.
- **Thread-pool**: stable under load; thread count stays constant at the pool size (10); excess requests are queued internally.

---

## Key Takeaways

1. **Always write to `getOutputStream()`** — never to `socket.toString()`.
2. **Close the client socket, not the server socket**, to keep accepting more connections.
3. **Unbounded thread creation is dangerous** — a thread pool is the production-safe pattern.
4. **`autoFlush=true` on `PrintWriter`** ensures responses are sent without an explicit `flush()` call.
5. **`setSoTimeout`** prevents `accept()` from blocking forever, making the server more resilient to idle periods.
