output "load_balancer_public_ip" {
  description = "Public IP of the load balancer."
  value       = aws_instance.load_balancer.public_ip
}

output "load_balancer_domain" {
  description = "sslip.io domain pointing to the load balancer public IP."
  value       = local.load_balancer_domain
}

output "app_private_ips" {
  description = "Private IPs of the application instances used by nginx."
  value       = aws_instance.app[*].private_ip
}

output "database_private_ip" {
  description = "Private IP of the PostgreSQL instance."
  value       = aws_instance.database.private_ip
}

output "backup_bucket_name" {
  description = "S3 bucket used for database backups."
  value       = aws_s3_bucket.backups.bucket
}

output "ecr_repository_url" {
  description = "ECR repository URL used to store the Calculator API Docker image."
  value       = aws_ecr_repository.app.repository_url
}

output "docker_login_command" {
  description = "Command used to authenticate Docker to ECR from WSL."
  value       = "aws ecr get-login-password --region ${var.aws_region} | docker login --username AWS --password-stdin ${local.ecr_registry}"
}

output "docker_build_command" {
  description = "Command used from the repository root to build the application image."
  value       = "docker build -t ${local.application_image} ."
}

output "docker_push_command" {
  description = "Command used to push the application image to ECR."
  value       = "docker push ${local.application_image}"
}

output "ansible_inventory_directory" {
  description = "Generated Ansible inventory directory."
  value       = "${path.module}/generated/ansible"
}

output "ansible_deploy_command" {
  description = "Command to run the Ansible deployment from the ansible directory."
  value       = "cd ../ansible && ansible-playbook -i ../terraform/generated/ansible playbooks/site.yml"
}

output "ssh_load_balancer_command" {
  description = "SSH command for the load balancer instance."
  value       = "ssh -i ${local.ssh_private_key_path} ${var.ansible_user}@${aws_instance.load_balancer.public_ip}"
}
