variable "project" {
  description = "Project name, used as prefix of every resource"
  type        = string
  default     = "franchise-api"
}

variable "environment" {
  description = "Environment to deploy"
  type        = string

  validation {
    condition     = contains(["dev", "staging", "prod"], var.environment)
    error_message = "Environment must be dev, staging or prod."
  }
}

variable "region" {
  description = "AWS region"
  type        = string
  default     = "us-east-2"
}

variable "vpc_cidr" {
  description = "CIDR block of the VPC"
  type        = string
}

variable "image_tag" {
  description = "Tag of the image published in ECR"
  type        = string
}

variable "task_cpu" {
  description = "CPU units of each task"
  type        = number
}

variable "task_memory" {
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

variable "db_instance_class" {
  description = "RDS instance class"
  type        = string
}

variable "db_multi_az" {
  description = "Keep a standby database in another availability zone"
  type        = bool
}

variable "db_backup_retention_days" {
  description = "Days to keep automatic backups"
  type        = number
}

variable "deletion_protection" {
  description = "Protect the database from being destroyed"
  type        = bool
}
