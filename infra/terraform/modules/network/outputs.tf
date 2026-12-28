output "vpc_id" {
  description = "VPC id"
  value       = aws_vpc.this.id
}

output "public_subnet_ids" {
  description = "Subnets with internet access"
  value       = aws_subnet.public[*].id
}

output "private_subnet_ids" {
  description = "Subnets without internet access"
  value       = aws_subnet.private[*].id
}
