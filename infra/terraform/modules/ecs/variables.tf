variable "name" {
  description = "Prefix of the resources"
  type        = string
}

variable "region" {
  description = "AWS region"
  type        = string
}

variable "image" {
  description = "Image to run"
  type        = string
}

variable "container_port" {
  description = "Port of the application"
  type        = number
}

variable "cpu" {
  description = "CPU units of each task"
  type        = number
}

variable "memory" {
  description = "Memory of each task in MiB"
  type        = number
}

variable "min_tasks" {
  description = "Minimum number of tasks"
  type        = number
}

variable "max_tasks" {
  description = "Maximum number of tasks"
  type        = number
}

variable "subnet_ids" {
  description = "Subnets of the tasks"
  type        = list(string)
}

variable "security_group_id" {
  description = "Security group of the tasks"
  type        = string
}

variable "target_group_arn" {
  description = "Target group of the load balancer"
  type        = string
}

variable "execution_role_arn" {
  description = "Role used by ECS to start the tasks"
  type        = string
}

variable "task_role_arn" {
  description = "Role used by the application"
  type        = string
}

variable "environment" {
  description = "Non sensitive environment variables"
  type        = map(string)
}
