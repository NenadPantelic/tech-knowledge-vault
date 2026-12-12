- Agent
java -javaagent:../opentelemetry-javaagent.jar -jar build/libs/order-service-0.0.1-SNAPSHOT.jar


- If the exporter is not configured, it will try to send metrics to otel collectors

- Windows
```shell
# for metrics, traces and logs
java -javaagent:../opentelemetry-javaagent.jar "-Dotel.traces.exporter=logging" "-Dotel.metrics.exporter=logging" "-Dotel.logs.exporter=logging" -jar build/libs/order-service-0.0.1-SNAPSHOT.jar
```

- Linux
```shell
# for metrics, traces and logs
java -javaagent:../opentelemetry-javaagent.jar \
    -Dotel.traces.exporter=logging \
    -Dotel.metrics.exporter=logging \ 
    -Dotel.logs.exporter=logging \
     -jar build/libs/order-service-0.0.1-SNAPSHOT.jar
```
