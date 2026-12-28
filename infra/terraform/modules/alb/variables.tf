variable "name" {
  description = "Prefix of the resources"
  type        = string
}

variable "vpc_id" {
  description = "VPC id"
  type        = string
}

variable "subnet_ids" {
  description = "Public subnets"
  type        = list(string)
}

variable "security_group_id" {
  description = "Security group of the load balancer"
  type        = string
}

variable "container_port" {
  description = "Port of the application"
  type        = number
}
