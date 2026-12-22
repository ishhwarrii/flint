# Flint

A Redis-inspired in-memory key-value database, built from scratch in Java.

## Status

Early development. The core commands work over a plain-text TCP connection.

**Done**
- In-memory key-value storage
- `SET`, `GET`, `DEL`, `EXISTS` commands
- Quote-aware command parsing
- Single-client TCP server on port 6380
- RESP reply encoder (not yet used by the server)

**Planned**
- RESP request parsing and server integration
- Multiple concurrent clients
- Key expiry (TTL)
- LRU eviction
- Snapshot persistence

## About

Flint is a learning project implementing a simplified in-memory
key-value store with a custom TCP server and protocol, inspired by Redis.
It is not intended to be production-ready or performance-equivalent to Redis.

## Getting started

Requires JDK 25 and Maven.

```bash
mvn test
mvn compile
java -cp target/classes com.ishhwarrii.flint.Main
```

Then connect from another terminal with `ncat localhost 6380`:

```
SET name "Flint KV"
OK
GET name
Flint KV
DEL name
1
```

## License

Released under the [MIT License](LICENSE).
