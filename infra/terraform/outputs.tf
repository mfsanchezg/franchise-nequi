output "api_url" {
  description = "Public URL of the API"
  value       = "http://${module.alb.dns_name}"
}

output "ecr_repository_url" {
  description = "Repository where the image is pushed"
  value       = module.ecr.repository_url
}

output "ecs_cluster_name" {
  description = "ECS cluster name"
  value       = module.ecs.cluster_name
}

output "ecs_service_name" {
  description = "ECS service name"
  value       = module.ecs.service_name
}

output "log_group_name" {
  description = "CloudWatch log group of the application"
  value       = module.ecs.log_group_name
}
