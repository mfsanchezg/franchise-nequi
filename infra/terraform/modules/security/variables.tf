variable "name" {
  description = "Prefix of the resources"
  type        = string
}

variable "vpc_id" {
  description = "VPC id"
  type        = string
}

variable "container_port" {
  description = "Port of the application"
  type        = number
}

variable "database_port" {
  description = "Port of the database"
  type        = number
}
