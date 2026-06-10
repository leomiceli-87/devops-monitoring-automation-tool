# Future AWS Deployment

This directory documents a possible infrastructure direction without provisioning real resources.
No Terraform modules, state, credentials, account IDs, or deployable infrastructure are included.

## Proposed Architecture

- Amazon ECR stores the application image built by CI.
- Amazon ECS on Fargate runs the container in private subnets.
- An Application Load Balancer terminates TLS and routes API traffic.
- Amazon RDS for PostgreSQL stores endpoint configuration and check history.
- AWS Secrets Manager injects database credentials into the ECS task.
- CloudWatch Logs collects standard output and DOWN alert messages.
- CloudWatch Container Insights and application metrics support dashboards and alarms.
- Amazon SNS becomes a `NotificationService` adapter for email or downstream integrations.

## Terraform Modules

A future implementation could separate:

- `network`: VPC, public/private subnets, routing, and security groups
- `database`: RDS PostgreSQL, subnet group, backups, and parameter group
- `compute`: ECS cluster, task definition, service, autoscaling, and IAM roles
- `load-balancing`: ALB, target group, listener, and ACM certificate
- `observability`: log groups, dashboards, metric alarms, and SNS topics
- `registry`: ECR repository and lifecycle policy

## Operational Considerations

The application currently assumes one scheduler instance. Before increasing ECS desired count
above one, add distributed locking or move check dispatch to EventBridge/SQS. RDS credentials
should be injected from Secrets Manager, Terraform state should use an encrypted remote backend,
and deployment roles should use least-privilege IAM policies.

The container already exposes `/actuator/health/readiness`, suitable for the ALB target group
health check.
