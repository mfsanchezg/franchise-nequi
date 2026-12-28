variable "name" {
  description = "Prefix of the resources"
  type        = string
}

variable "ecr_repository_arn" {
  description = "Repository the tasks can pull from"
  type        = string
}

variable "log_group_arn" {
  description = "Log group the tasks can write to"
  type        = string
}

variable "secret_arn" {
  description = "Secret the application can read"
  type        = string
}
