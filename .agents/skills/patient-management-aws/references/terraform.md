# Terraform ownership

## Establish the boundary

Inspect Infrastructure/terraform/{versions,provider,variables,main}.tf and .terraform.lock.hcl. At authoring the root requires Terraform >= 1.5.0 and hashicorp/aws ~> 6.0, locked at 6.75.0. Defaults are patient-management, ap-south-1 and 10.0.0.0/16. Confirm overrides. No explicit backend is declared and local state and backup files were present.

The provider sets test credentials, disables checks and redirects EC2 to LocalStack on port 4566. Other APIs can still reach AWS. Confirm every endpoint and emulator capability before extending this root. Treat emulator results as partial. Keep the current root and its state intact for local use. Compose a separate AWS environment root with real provider validation, allowed account IDs, short-lived role credentials and its own backend. Check inherited AWS endpoint overrides and profiles. Never transfer LocalStack IDs into AWS state.

For AWS, compare aws sts get-caller-identity against the intended account and role, accounting for provider assume_role and any separate backend role. Verify region, workspace and key independently. Use an isolated initialization directory per target. Never use reconfiguration to silence an unexplained backend prompt.

## Compose incrementally

Start from the actual graph. The existing root declares aws_vpc.main, six subnets, an internet gateway, route tables, associations, the public route, an S3 gateway endpoint and security groups. Its outputs are vpc_id and vpc_cidr. A security group named alb does not establish a running load balancer.

Suggested child module interfaces, introduced only as needed:

| Module | Inputs | Outputs consumed downstream |
| --- | --- | --- |
| network | CIDR, explicit AZ map, tier CIDRs, egress policy | VPC, per-AZ subnet and route table IDs |
| access | VPC, caller to listener rules | named SG IDs |
| registry | service keys, retention | repository URLs and ARNs |
| data | DB subnets, SGs, retention, encryption keys | DB endpoints, secret ARNs, broker endpoints |
| platform | app subnets, host profile, launch template, capacity bounds | cluster, capacity provider, Cloud Map namespace |
| ingress | public subnets, ALB SG, certificate, gateway port | target group ARN, load balancer DNS |
| service | cluster, digest, roles, task SG, subnet IDs, environment, secret ARNs, optional discovery and target | service name, task revision, log group |
| observability | service names, target group, DB and broker identifiers | alarms and dashboard |

Keep provider configuration and backend in the root. Declare provider requirements in children. Use typed inputs, stable logical keys such as patient-service, pinned external modules and explicit outputs. Keep SG rule ownership consistent and avoid mixing inline and standalone rules for the same SG. Separate rule resources from group creation to break cycles when needed. Preserve existing AZ assignments, tags and names during refactors. Avoid coupling state splits to module moves or provider upgrades.

## Choose the correct operation

- Already tracked in this state and changing address: use a moved block. Example only after declaring the matching module and removing the old declaration:

~~~hcl
moved {
  from = aws_vpc.main
  to   = module.network.aws_vpc.main
}
~~~

  Map every moved subnet, association, rule owner and reference. Expect moves with no remote replacement. Retain migration history for environments still on old addresses.
- Exists remotely and unowned: verify account, region, provider alias, tags, dependencies, actual settings and ownership across states. Check the pinned provider's import format for each resource, especially compound IDs. Define matching configuration before importing. Example for an AWS root that declares aws_vpc.main and a verified string variable:

~~~hcl
import {
  to = aws_vpc.main
  id = var.existing_vpc_id
}
~~~

  Use individual blocks at the 1.5 floor. Review import count and reject unintended edits, replacements and deletes. Importing the VPC does not adopt its subnets. Reconcile defaults and tags explicitly. Apply the reviewed import plan only with authorization, verify the binding and run a normal plan for convergence.
- Owned elsewhere: consume narrow outputs or data sources. For ownership transfer freeze both writers, back up both states and coordinate release and adoption with no concurrent apply. Never import one object into two live owners.
- Drift: compare a reviewed refresh-only plan with a normal plan. Decide whether configuration or the live change should prevail. Refresh-only apply updates state and cannot repair infrastructure.

## Validation and recovery

From the selected root, run terraform version, terraform fmt -check -recursive and, in a clean isolated copy with local module paths preserved, terraform init -backend=false then terraform validate. Respect the lock file and review changes. Initialization may require network access. Run terraform test only after checking runtime support, fixtures, credentials, costs and potential resource creation.

For an authorized connected plan, initialize the intended backend, check terraform workspace show, terraform providers and terraform state list. Supply the approved environment inputs. In PowerShell set $planPath to a protected absolute path outside the repository and run:

~~~powershell
terraform plan -input=false -lock-timeout=5m -detailed-exitcode -out="$planPath"
~~~

Exit 0 means unchanged, 2 means changes, 1 means error. Review terraform show "$planPath" privately including replacements, policy changes, routes and data retention. Only apply the exact approved artifact with terraform apply "$planPath". Replan after changes to configuration, state or target. Run a second plan and service checks.

Use encrypted versioned remote state with blocked public access, least privilege, separate environment keys and locking compatible with the actual CLI. Native S3 use_lockfile requires Terraform >= 1.10. Verify all runners before upgrading locking. Bootstrap the backend separately. For a same-environment migration freeze writers, retain a protected state version, verify destination ownership, use terraform init -migrate-state and compare lineage, serial, address inventory and plan before retiring the source.

For a stuck lock confirm the owning runner has stopped and the exact lock ID before authorized force-unlock. Never bypass a live lock. For a bad import stop writers, confirm the mistaken binding, remove the import intent and detach only that binding under review without deleting the object. For corruption preserve the current version, compare known-good versions and reconcile intervening real changes before controlled recovery. Avoid manual JSON edits or forced pushes. Restoring state cannot undo remote mutations or recover database rows.
