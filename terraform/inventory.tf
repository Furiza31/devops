resource "local_file" "ansible_hosts" {
  filename = "${path.module}/generated/ansible/hosts.ini"
  content = templatefile("${path.module}/templates/hosts.ini.tftpl", {
    environment          = var.environment
    ansible_user         = var.ansible_user
    ssh_private_key_path = local.ssh_private_key_path
    use_proxy_jump       = var.enable_nat_gateway
    lb_public_ip         = aws_instance.load_balancer.public_ip
    app_hosts = [
      for instance in aws_instance.app : {
        ansible_host = var.enable_nat_gateway ? instance.private_ip : instance.public_ip
      }
    ]
    database_host = var.enable_nat_gateway ? aws_instance.database.private_ip : aws_instance.database.public_ip
  })
}

resource "local_file" "ansible_vars" {
  filename = "${path.module}/generated/ansible/group_vars/all/vars.yml"
  content = templatefile("${path.module}/templates/vars.yml.tftpl", {
    environment_name           = var.environment
    application_image          = local.application_image
    application_ecr_registry   = local.application_ecr_registry
    application_ecr_region     = var.aws_region
    application_container_port = var.application_container_port
    database_host              = aws_instance.database.private_ip
    database_name              = var.database_name
    database_user              = var.database_user
    database_allowed_cidrs     = local.app_database_cidrs
    load_balancer_domain       = local.load_balancer_domain
    load_balancer_tls          = local.load_balancer_tls
    letsencrypt_email          = var.letsencrypt_email
    enable_letsencrypt         = var.enable_letsencrypt
    load_balancer_backends     = local.app_backends
    backup_bucket_name         = aws_s3_bucket.backups.bucket
    backup_region              = var.aws_region
    backup_retention_days      = var.backup_retention_days
    backup_cron_minute         = var.backup_cron_minute
    backup_cron_hour           = var.backup_cron_hour
  })
}

resource "local_file" "ansible_vault_example" {
  filename = "${path.module}/generated/ansible/group_vars/all/vault.yml.example"
  content  = templatefile("${path.module}/templates/vault.yml.example.tftpl", {})
}
