output "host" {
  description = "Database host"
  value       = aws_db_instance.this.address
}

output "database_name" {
  description = "Database name"
  value       = aws_db_instance.this.db_name
}

output "username" {
  description = "Database user"
  value       = aws_db_instance.this.username
}

output "secret_arn" {
  description = "Secret ARN"
  value       = aws_secretsmanager_secret.database.arn
}

output "secret_name" {
  description = "Secret name"
  value       = aws_secretsmanager_secret.database.name
}
