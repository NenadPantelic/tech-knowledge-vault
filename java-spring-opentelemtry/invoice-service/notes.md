A GraalVM Native Image is a complete, platform-specific executable. You do not need to ship a Java Virtual Machine in 
order to run a native image.

- GraalVM is not directly aware of dynamic elements of your code and must be told about reflection, resources,
serialization, and dynamic proxies.

```shell
gradle nativeCompile
```

Install SDKMAN - on Linux it's very simple. For Windows:
1. install WSL before
2. Git Bash with some supplements
- Install Java version
```
sdk list java
sdk install java <version>
sdk use java <version>
```

- RestTemplate and KafkaTemplate are auto-instrumented by default