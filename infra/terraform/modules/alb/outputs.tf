output "dns_name" {
  description = "Public DNS name"
  value       = aws_lb.this.dns_name
}

output "target_group_arn" {
  description = "Target group of the tasks"
  value       = aws_lb_target_group.this.arn
}
