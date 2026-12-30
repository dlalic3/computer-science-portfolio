# Java Project Status Microservice

An original local HTTP JSON API using the JDK's lightweight HTTP server. The data is read-only and fictional; no production deployment is claimed.

```sh
java HealthApi.java --test
java HealthApi.java 8080
```

In another terminal:
```sh
curl http://127.0.0.1:8080/health
curl http://127.0.0.1:8080/projects
curl http://127.0.0.1:8080/projects/101
```

| Method | Route | Behavior |
| --- | --- | --- |
| GET | /health | 200 and service status |
| GET | /projects | 200 and JSON list |
| GET | /projects/{id} | 200 or 404 if missing |
| Other methods | Any route | 405 with Allow header |

Integration checks start a real local server on an ephemeral port and use Java HttpClient to verify HTTP responses. If 8080 is occupied, start the app on 8081. The server binds only to loopback. No external libraries required; JDK 17+.

Future work: database-backed storage, authentication, structured request logging, concurrency and deployment checks.
