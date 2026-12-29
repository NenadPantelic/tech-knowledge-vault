- Agent
java -javaagent:../opentelemetry-javaagent.jar -jar build/libs/order-service-0.0.1-SNAPSHOT.jar
![](../images/project.png)


### Integrate Jaeger

![](../images/project_jaeger.png)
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



You can containerize your application easily with one command:
```
gradle jib --image=<MY IMAGE>
```
This builds and pushes a container image for your application to a container registry. If you encounter authentication issues, see Authentication Methods.

To build to a Docker daemon, use:
```
gradle jibDockerBuild
```
If you would like to set up Jib as part of your Gradle build, follow the guide below.

Configuration
Configure the plugin by setting the image to push to:

- Using Google Container Registry (GCR)...
Make sure you have the docker-credential-gcr command line tool. Jib automatically uses docker-credential-gcr for obtaining credentials. See Authentication Methods for other ways of authenticating.

For example, to build the image `gcr.io/my-gcp-project/my-app`, the configuration would be:
```
jib.to.image = 'gcr.io/my-gcp-project/my-app'
```
- Using Amazon Elastic Container Registry (ECR)...
Make sure you have the docker-credential-ecr-login command line tool. Jib automatically uses docker-credential-ecr-login for obtaining credentials. See Authentication Methods for other ways of authenticating.

For example, to build the image `aws_account_id.dkr.ecr.region.amazonaws.com/my-app`, the configuration would be:
```
jib.to.image = 'aws_account_id.dkr.ecr.region.amazonaws.com/my-app'
```
- Using Docker Hub Registry...
Make sure you have a docker-credential-helper set up. For example, on macOS, the credential helper would be docker-credential-osxkeychain. See Authentication Methods for other ways of authenticating.

For example, to build the image `my-docker-id/my-app`, the configuration would be:
```
jib.to.image = 'my-docker-id/my-app'
```
- Using JFrog Container Registry (JCR) or JFrog Artifactory...
Make sure you have a docker-credential-helper set up. For example, on macOS, the credential helper would be docker-credential-osxkeychain. See Authentication Methods for other ways of authenticating.

For example, to build the image `my-company-docker-local.jfrog.io/my-app`, the configuration would be:
```
jib.to.image = 'my-company-docker-local.jfrog.io/my-app'
```
- Using Azure Container Registry (ACR)...
Make sure you have a ACR Docker Credential Helper installed and set up. For example, on Windows, the credential helper would be docker-credential-acr-windows. See Authentication Methods for other ways of authenticating.

For example, to build the image `my_acr_name.azurecr.io/my-app`, the configuration would be:
```
jib.to.image = 'my_acr_name.azurecr.io/my-app'
```
- Build Your Image
Build your container image with:
```
gradle jib
```

```shell

// Build & push to registry:   ./gradlew jib
// Build to local Docker:      ./gradlew jibDockerBuild
// Build to tarball:           ./gradlew jibBuildTar

```


- https://github.com/GoogleContainerTools/jib/tree/master/jib-gradle-plugin

- `java -cp @/app/jib-classpath-file @/app/jib-main-class-file`

### Integrate Zipkin
- Jaeger and Zipkin provide APIs, OTEL agent pushes trace to these APIs

![](../images/project_jaeger_zipkin.png)


### Integrate Prometheus and Grafana
![](../images/project_jaeger_zipkin_prometheus_grafana.png)

###
The OpenTelemetry Collector offers a vendor-agnostic implementation of how to receive, process and export telemetry data. It removes the need to run, operate, and maintain multiple agents/collectors. This works with improved scalability and supports open source observability data formats (e.g. Jaeger, Prometheus, Fluent Bit, etc.) sending to one or more open source or commercial backends.

![](../images/otel-collector.png)


- Loki for logs

### Integrate Grafana Tempo
![](../images/project_grafana_tempo.png)


##### Understanding exemplars
- Exemplars are discrete points traceable by their ID

https://grafana.com/docs/grafana/latest/fundamentals/exemplars/
https://grafana.com/blog/intro-to-exemplars-which-enable-grafana-tempos-distributed-tracing-at-massive-scale/



![](../images/project_collector_prometheus.png)


![](../images/opentelemetry_graalvm.png)

```
./gradlew clean build jibDockerBuild -x test
```