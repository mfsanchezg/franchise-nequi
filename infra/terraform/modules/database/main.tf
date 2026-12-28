locals {
  # Increase it to generate a new password in both the secret and the database
  password_version = 2

  username = "franchise_user"
}

ephemeral "random_password" "database" {
  length  = 32
  special = false
}

resource "aws_secretsmanager_secret" "database" {
  name_prefix             = "${var.name}-database-"
  description             = "Database password of ${var.name}"
  recovery_window_in_days = var.deletion_protection ? 7 : 0
}

resource "aws_secretsmanager_secret_version" "database" {
  secret_id = aws_secretsmanager_secret.database.id
  secret_string_wo = jsonencode({
    DB_USERNAME = local.username
    DB_PASSWORD = ephemeral.random_password.database.result
  })
  secret_string_wo_version = local.password_version
}

resource "aws_db_subnet_group" "this" {
  name       = var.name
  subnet_ids = var.subnet_ids
}

resource "aws_db_instance" "this" {
  identifier                = var.name
  engine                    = "postgres"
  engine_version            = "16"
  instance_class            = var.instance_class
  allocated_storage         = 20
  storage_type              = "gp3"
  storage_encrypted         = true
  db_name                   = "franchises"
  username                  = local.username
  password_wo               = ephemeral.random_password.database.result
  password_wo_version       = local.password_version
  port                      = var.port
  db_subnet_group_name      = aws_db_subnet_group.this.name
  vpc_security_group_ids    = [var.security_group_id]
  publicly_accessible       = false
  multi_az                  = var.multi_az
  backup_retention_period   = var.backup_retention_days
  deletion_protection       = var.deletion_protection
  skip_final_snapshot       = !var.deletion_protection
  final_snapshot_identifier = "${var.name}-final"
}
