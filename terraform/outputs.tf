output "vpc_id" {
  description = "ID of the VoyageCraft VPC"
  value       = aws_vpc.voyagecraft_vpc.id
}

output "alb_dns_name" {
  description = "Public URL of the Application Load Balancer"
  value       = aws_lb.api_alb.dns_name
}

output "rds_endpoint" {
  description = "PostgreSQL RDS connection endpoint"
  value       = aws_db_instance.postgres.endpoint
}

output "ecs_cluster_name" {
  description = "ECS Fargate Cluster Name"
  value       = aws_ecs_cluster.main.name
}
