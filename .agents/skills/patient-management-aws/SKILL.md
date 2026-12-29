---
name: patient-management-aws
description: Plan, implement, import, review, deploy or troubleshoot AWS infrastructure for this Patient Management microservices repository. Use for Terraform and LocalStack migration, VPC networking, ECS on EC2, Auto Scaling, ECR, IAM, Cloud Map, Secrets Manager, CloudWatch, PostgreSQL, Kafka and state recovery. Skip unrelated Spring feature work.
---

# Patient Management on AWS

Use $terraform-skill as the foundation where installed. Read its SKILL.md and the relevant module, security, state or testing reference for Terraform work. Apply its diagnosis, version checks, reviewed plans and rollback discipline. If unavailable, use the controls below and identify any missing version-specific guidance.

Work from the repository containing Infrastructure/terraform and the five service directories. Recheck the current branch, working changes, Terraform files, README, Dockerfiles, Spring profiles, Java clients and deployment overrides before relying on this snapshot. Preserve ongoing work. Distinguish declared infrastructure, state bindings, observed resources and proposals. A roadmap or state entry alone cannot establish what is running.

## Select the task

- For Terraform composition, LocalStack separation, drift, imports or migrations read [Terraform ownership](references/terraform.md).
- For a design, rollout, scale change or incident read [AWS deployment](references/deployment.md).
- For ports, runtime configuration, DNS, data contracts and acceptance checks read [Service contracts](references/services.md).
- For a complete deployment use all three. Trace every dependency from the calling task through DNS, routing, security groups, IAM, runtime settings and observable proof.

## Execution boundaries

1. Determine whether the request is for design, changes, planning or execution. Identify the environment, region, account, provider endpoints, workspace, backend key, versions and local or CI runner. Resolve uncertain targets before contacting a cloud account or changing state. Continue offline analysis when possible.
2. Start with the smallest coherent change. For adoption map ownership before proposing creation. Estimate cost drivers including idle hosts, NAT, endpoints, load balancing, managed databases, brokers and logs. Respect the requested budget and availability target.
3. Keep credentials, private keys, tokens, patient data, raw plans and state outside reports, commits and build contexts. Use synthetic test data. Treat existing state, backups and key files as sensitive. Avoid broad staging.
4. Validate at the level actually available. Require a reviewed plan and authorization for production changes. For destruction show the complete destroy plan including dependent deletions and obtain explicit confirmation. Never auto-approve destruction.
5. Report evidence, assumptions, risks, tradeoffs, affected addresses, commands run, remaining checks and rollback. Distinguish syntax validation from a successful deployment. Never claim a healthy release from Terraform apply alone.
