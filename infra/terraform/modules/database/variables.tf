variable "name" {
  description = "Prefix of the resources"
  type        = string
}

variable "subnet_ids" {
  description = "Private subnets"
  type        = list(string)
}

variable "security_group_id" {
  description = "Security group of the database"
  type        = string
}

variable "port" {
  description = "Port of the database"
  type        = number
}

variable "instance_class" {
  description = "RDS instance class"
  type        = string
}

variable "multi_az" {
  description = "Keep a standby in another availability zone"
  type        = bool
}

variable "backup_retention_days" {
  description = "Days to keep backups"
  type        = number
}

variable "deletion_protection" {
  description = "Protect the database from being destroyed"
  type        = bool
}
