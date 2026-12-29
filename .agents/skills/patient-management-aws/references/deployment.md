# AWS deployment and operations

Treat these as design and rollout steps. Verify existing resources before provisioning. Use references/services.md for the exact network flows and application checks.

## Network and ingress

1. Preserve the current two-AZ map where adopting it. Subnets under 10.0.0.0/16 use /24 third octets 1 and 2 for public, 11 and 12 for app, 21 and 22 for DB. Check overlaps, available task IPs, ENI quotas and stable AZ placement. Changing vpc_cidr alone leaves hardcoded subnet CIDRs unchanged.
2. Place an internet-facing ALB across public subnets routed through the internet gateway. Terminate HTTPS with a matching ACM certificate, redirect HTTP if wanted and restrict the gateway SG to the ALB on 4004. Use IP targets for awsvpc. Verify a real health path, success codes, startup grace and draining. Avoid exposing internal services, brokers or databases.
3. Place hosts and tasks in app subnets without public IPs. The current app route table has an S3 gateway endpoint. It lacks a general outbound route. Choose NAT with AZ-aware routing or sufficient private endpoints. Per-AZ NAT requires separate app route tables. Keep DB subnets isolated.
4. For private pulls check ECR API and Docker registry interface endpoints plus S3 gateway access for layers. Check regional ECS control, agent and telemetry endpoints for EC2 hosts, CloudWatch Logs, Secrets Manager and any required SSM, STS or KMS calls. Verify private DNS, endpoint policies, endpoint SG inbound 443 from callers, outbound rules and return paths. Inventory external APIs and patch sources separately.
5. Preserve VPC DNS support and hostnames. Use caller SG references per service contract. Add missing patient-to-billing and client-to-broker rules. Check NACL return ports, route associations and DNS before expanding access. Prefer Session Manager for administration.

## Identity, images and secrets

- Separate the deployment identity with scoped PassRole, EC2 instance profile for ECS agent registration and host operations, task execution role for pulls, logs and injected secrets, and per-service task roles for runtime AWS calls. Verify which principal actually performs each action on EC2, including the agent's logging configuration. Scope secret ARNs and KMS decrypt to the intended principals and key policies. Prevent tasks from inheriting host credentials.
- Create per-service ECR repositories with scanning, immutable release identifiers and lifecycle policies retaining rollback digests. Build from each service directory after checking Maven and protobuf dependencies. Verify CPU architecture, push to the confirmed account and region, record commit to digest mapping and deploy by digest.
- Store references to Secrets Manager in task definitions. Prefer managed credential generation or a secure provisioning flow outside Terraform state. Sensitive marking only redacts display. Verify secret JSON keys and supported agent version. After rotation deploy fresh tasks for injected values and test access before retiring prior credentials.

## Data dependencies

- For managed PostgreSQL use private RDS subnet groups across AZs, encrypted storage, appropriate Multi-AZ and deletion protection, backups and tested point-in-time recovery. Separate auth and patient users and databases or instances according to isolation needs. Permit 5432 only from intended callers. Size total connection pools for maximum tasks plus rollout surge. Run versioned, backward-compatible migrations once before dependent releases. Verify restore independently.
- For Kafka choose managed MSK or explicitly operated brokers based on cost, authentication, availability and operational ownership. Match subnet/AZ count to the selected mode. For self-managed brokers document durable volumes, stable advertised DNS, quorum, replication, patching and recovery. Avoid disposable broker storage on scaling application hosts. Define partitions, replication, minimum in-sync replicas, retention, encryption, ACLs and replay handling for patient-events. Check consumer parallelism against partitions.

## Compute and rollout

The README proposes Fargate. For an EC2-backed deployment use the following path. Confirm the selected model before implementing. Fargate omits the host launch template, instance profile and host ASG and needs compatible task sizes and networking.

1. Create the ECS cluster, private namespace and log groups. Use a versioned launch template with compatible ECS-optimized AMI, encrypted storage, IMDSv2, host SG and instance profile. Bootstrap the agent into the correct cluster without embedding credentials. Verify registered instances and agent connectivity.
2. Span an Auto Scaling group across app AZs. Attach an ECS capacity provider, associate it with the cluster and select it in the service strategy. Avoid simultaneously setting launch type. Set min, max, headroom, managed scaling, draining and compatible scale-in protection. Assign one controller for host desired capacity. Verify spare CPU, memory, ENIs and IPs for rolling deployments and AZ failure.
3. Define awsvpc tasks with per-service CPU, memory, ports, SGs, IAM, environment, secret references, awslogs and tested health checks. Set service capacity bounds independently of host bounds. Use application scaling based on CPU, memory, gateway requests or consumer lag where appropriate. Avoid Terraform resetting autoscaled counts. Keep lifecycle exceptions narrow.
4. Verify database migrations and broker readiness. Roll out billing, auth and analytics, then patient, then gateway. Check service events, Cloud Map registration, task health and ALB targets between waves. Configure deployment circuit breaker and rollback where supported. Resource creation order cannot prove runtime readiness.
5. Run acceptance checks before shifting traffic. Exercise host draining, service replacement and scaling in a permitted test environment. Record previous task revisions, image digests, launch template version and data compatibility.

## Observe and recover

Set CloudWatch retention, encryption, restricted read access and actionable alarms with owners. Track ALB unhealthy targets, latency and 5xx, ECS pending/running counts, stopped reasons, CPU, memory, ASG capacity, RDS connections, storage and Kafka lag, broker health and decode failures.

| Symptom | First checks |
| --- | --- |
| Tasks pending | Capacity strategy, registered hosts, placement constraints, CPU, memory, ENIs, subnet free IPs |
| Image or startup failure | Stopped reason, image digest, host and execution permissions, endpoint DNS, S3 route, secret version and log group |
| ALB failures | Target type, port 4004, SG chain, health path, grace period, gateway logs |
| Auth or billing failures | Static routes versus validation URL, Cloud Map records, gRPC port and TLS agreement |
| Missing analytics events | Producer acknowledgment, metadata listeners, topic ACLs, group assignment, serialization and caught parse exceptions |

On regression stop rollout, restore the last compatible task revision and digest, verify service stability and rerun synthetic checks. For host regressions reverse the launch template change and drain in batches. For infrastructure revert configuration and review a fresh plan. Handle data recovery separately using tested restore or forward migration and controlled Kafka replay with duplicate protection.
