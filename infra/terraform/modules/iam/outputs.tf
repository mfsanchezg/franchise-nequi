output "execution_role_arn" {
  description = "Role used by ECS to start the tasks"
  value       = aws_iam_role.execution.arn
}

output "task_role_arn" {
  description = "Role used by the application"
  value       = aws_iam_role.task.arn
}
