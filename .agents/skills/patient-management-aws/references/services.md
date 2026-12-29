# Service contracts

Check each service's src/main/resources/application.* and Dockerfile, active profile and task overrides. Recheck Java property injection and actual listening sockets. EXPOSE alone proves no listener.

| Caller | Destination | Runtime contract |
| --- | --- | --- |
| Public HTTPS listener | api-gateway TCP 4004 | Spring gateway behind ALB. Route only intended paths. |
| api-gateway | auth-service HTTP 4005 | /auth/** strips the first segment. JwtValidationGatewayFilterFactory separately uses auth-service.url and /validate. Set AUTH_SERVICE_URL with scheme and port. |
| api-gateway | patient-service HTTP 4000 | /api/patients and descendants strip /api and use JwtValidation. Restrict public API docs routes deliberately. |
| patient-service | billing-service gRPC 9001 | Set BILLING_SERVICE_ADDRESS to DNS hostname without scheme and BILLING_SERVICE_GRPC_PORT to 9001. Billing also declares HTTP 4001. Keep it private. |
| auth-service and patient-service | PostgreSQL TCP 5432 | Verify each JDBC URL, driver, database, migration permissions and credentials independently. |
| patient-service and analytics-service | Kafka broker listeners | Producer and consumer both initiate outbound connections. Topic patient-events, consumer group analytics-service. |

Create private Cloud Map DNS in the same VPC. With awsvpc use task IP A records and explicit ports. Register the relevant ECS services, verify deregistration on rollout and test FQDN resolution from a task. Gateway route URIs currently use bare auth-service and patient-service names. Supply environment-specific route configuration with namespace-qualified names or prove short-name resolution. Changing AUTH_SERVICE_URL alone leaves the two static routes unchanged. Account for JVM DNS caching and stale gRPC channels during task replacement.

## Data and privacy checks

- Supply SPRING_DATASOURCE_URL, SPRING_DATASOURCE_USERNAME and SPRING_DATASOURCE_PASSWORD where Spring Boot datasource binding applies. Verify real JDBC dependencies and TLS trust. Auth JwtUtil requires jwt.secret, normally JWT_SECRET. Check key format and coordinated rotation across replicas.
- Patient defaults to localhost:9094. Set SPRING_KAFKA_BOOTSTRAP_SERVERS for both clients to the selected listener list. Verify all advertised broker addresses from both tasks. Match TLS, SASL mechanism, client libraries and topic/group permissions to the broker setup.
- Inspect KafkaProducer.java and KafkaConsumer.java. The producer sends event.toString() while analytics parses event.getBytes() as binary protobuf. Test a synthetic round trip including non-ASCII text. Align serialization and deserialization end to end, for example protobuf bytes with byte-array serializers. Plan compatibility with queued events and older consumers before switching.
- Analytics Dockerfile exposes 4002 but the inspected properties do not set server.port. Confirm a real endpoint before adding an HTTP health check. For a worker monitor consumer membership, successful processing and lag.
- Analytics currently logs event contents, names, email and IDs. Remove or redact sensitive logging before forwarding logs. Check billing and application exceptions too. The billing client uses plaintext gRPC. Review transport encryption and coordinate both ends before enforcing TLS. Never log bearer tokens, secret values or patient payloads.

## Acceptance

Check integration-test and api-requests for hardcoded targets, fixtures and writes before running them. In an authorized test environment use synthetic users and records. Verify login, rejected missing or invalid tokens, authorized patient reads, then one controlled creation. Confirm the billing RPC outcome, PostgreSQL persistence and successful analytics decode using non-sensitive correlation evidence. A healthy target or decreasing lag alone does not prove downstream processing. Clean up fixtures using the approved test procedure.
