output "alb_security_group_id" {
  description = "Security group of the load balancer"
  value       = aws_security_group.alb.id
}

output "service_security_group_id" {
  description = "Security group of the tasks"
  value       = aws_security_group.service.id
}

output "database_security_group_id" {
  description = "Security group of the database"
  value       = aws_security_group.database.id
}
