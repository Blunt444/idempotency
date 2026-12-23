# Idempotency
A small idempotency key service built with java 21, redis and lua, used through a command line prompt.

if a payment request timeout, the client can't tell whether the request went through or not, retrying might charge the customer twice. With
an idempotency key, the client sends the same key on every retry and the server ask this service before doing the work. The service records who claimed the key and what the result was. It does not do the work itself.

# Prerequisites
- Java 21
- Maven
- Redis

**Note: For redis use docker desktop for convenience**

# Values with spaces or quotes
- Wrap a value that contains spaces in a single or double quotes.
- To include one kind of quote, wrap the value in the other kind: `"hi 'how'"` or `'hi "how"'` 



# Commands
Type these at the **idempotency>** prompt. Use **exit** or **quit** to leave.

| command | what it does |
|---|---|
| `claim -k <key> -b <body>` | Claims a key for a request |
| `complete -k <key> -t <token> -r <result>`| Saves the result of the work |
| `release -k <key> -t <token>` | Gives up a claim, for example when the work failes |

`claim` returns one of these statuses:

| Status | Meaningn |
|---|---|
| `Fresh` | New key. Do the work, then call `complete` with the token |
| `IN_PROGRESS` | Someone else holds the claim |
| `COMPLETED` | The work is done. The saved result is returned |
| `MISMATCH` | The key is in use with a different body |

### Examples
```text
claim -k order-12 -b '{"amount": 500}'
complete -k order-12 -t <token from claim> -r "payment ok"
claim -k order-12 -b '{"amount": 500}' # COMPLETED, returns "payment ok"
claim -k order-12 -b '{"amount": 900}' # MISMATCH
```

# Zine

The pdf of the zine format is available in **/images**

# Setup and running the application
1. Clone the repo
```bash
git clone https://github.com/Blunt444/idempotency.git 
```
2. Navigate to the root of the folder where pom.xl, readme.md and other files and folders are located.
3. Run the following command
```bash
docker run -d --name redis -p 6379:6379 redis:7
mvn compile exec:java
``` 

# Photos from live run


# Limitation

1. Redis localhost and port is hardcoded to localhost:6379
2. If the worker takes longer than 20 seconds, the claim expires and another caller can run it again.
3. After a completed key expires, the same request is treated as new.
4. Bodies are compared exactly, so different spacing or json field order counts as a different body 

# License
This project is licensed under the MIT License. See the [LICENSE](LICENSE) file