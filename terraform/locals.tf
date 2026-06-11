locals {
  name_prefix = "${var.project_name}-${var.environment}"

  common_tags = {
    Project     = var.project_name
    Environment = var.environment
    ManagedBy   = "terraform"
  }

  availability_zones = length(var.availability_zones) > 0 ? var.availability_zones : slice(data.aws_availability_zones.available.names, 0, length(var.app_subnet_cidrs))

  ssh_public_key_path  = pathexpand(var.ssh_public_key_path)
  ssh_private_key_path = pathexpand(var.ssh_private_key_path)

  backup_bucket_name = var.backup_bucket_name != null && var.backup_bucket_name != "" ? var.backup_bucket_name : "${local.name_prefix}-backups-${data.aws_caller_identity.current.account_id}"

  ecr_registry             = split("/", aws_ecr_repository.app.repository_url)[0]
  application_image        = var.application_image != null && var.application_image != "" ? var.application_image : "${aws_ecr_repository.app.repository_url}:${var.application_image_tag}"
  application_ecr_registry = var.application_image != null && var.application_image != "" ? "" : local.ecr_registry

  load_balancer_domain = "${replace(aws_instance.load_balancer.public_ip, ".", "-")}.sslip.io"
  load_balancer_tls    = var.enable_letsencrypt ? "letsencrypt" : "self_signed"

  app_backends = [
    for instance in aws_instance.app : {
      host = instance.private_ip
      port = var.application_container_port
    }
  ]

  app_database_cidrs = [
    for instance in aws_instance.app : "${instance.private_ip}/32"
  ]
}
