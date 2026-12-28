locals {
  name           = "${var.project}-${var.environment}"
  container_port = 8080
  database_port  = 5432
}

module "network" {
  source   = "./modules/network"
  name     = local.name
  vpc_cidr = var.vpc_cidr
}

module "security" {
  source         = "./modules/security"
  name           = local.name
  vpc_id         = module.network.vpc_id
  container_port = local.container_port
  database_port  = local.database_port
}

module "ecr" {
  source = "./modules/ecr"
  name   = local.name
}

module "alb" {
  source            = "./modules/alb"
  name              = local.name
  vpc_id            = module.network.vpc_id
  subnet_ids        = module.network.public_subnet_ids
  security_group_id = module.security.alb_security_group_id
  container_port    = local.container_port
}

module "database" {
  source                = "./modules/database"
  name                  = local.name
  subnet_ids            = module.network.private_subnet_ids
  security_group_id     = module.security.database_security_group_id
  port                  = local.database_port
  instance_class        = var.db_instance_class
  multi_az              = var.db_multi_az
  backup_retention_days = var.db_backup_retention_days
  deletion_protection   = var.deletion_protection
}

module "iam" {
  source             = "./modules/iam"
  name               = local.name
  ecr_repository_arn = module.ecr.repository_arn
  log_group_arn      = module.ecs.log_group_arn
  secret_arn         = module.database.secret_arn
}

module "ecs" {
  source             = "./modules/ecs"
  name               = local.name
  region             = var.region
  image              = "${module.ecr.repository_url}:${var.image_tag}"
  container_port     = local.container_port
  cpu                = var.task_cpu
  memory             = var.task_memory
  min_tasks          = var.min_tasks
  max_tasks          = var.max_tasks
  subnet_ids         = module.network.public_subnet_ids
  security_group_id  = module.security.service_security_group_id
  target_group_arn   = module.alb.target_group_arn
  execution_role_arn = module.iam.execution_role_arn
  task_role_arn      = module.iam.task_role_arn

  environment = {
    SPRING_PROFILES_ACTIVE = "aws"
    DB_HOST                = module.database.host
    DB_PORT                = tostring(local.database_port)
    DB_NAME                = module.database.database_name
    DB_USERNAME            = module.database.username
    DB_SSL_MODE            = "require"
    DB_SECRET_NAME         = module.database.secret_name
  }

  depends_on = [module.alb]
}
