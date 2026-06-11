variable "project_name" {
  description = "Project prefix used for AWS resource names."
  type        = string
  default     = "devops-calculator"
}

variable "environment" {
  description = "Environment name used in tags and generated Ansible inventory."
  type        = string
  default     = "dev"
}

variable "aws_region" {
  description = "AWS region where resources are created."
  type        = string
  default     = "eu-west-3"
}

variable "vpc_cidr" {
  description = "CIDR block for the project VPC."
  type        = string
  default     = "10.42.0.0/16"
}

variable "public_subnet_cidr" {
  description = "CIDR block for the load balancer public subnet."
  type        = string
  default     = "10.42.10.0/24"
}

variable "app_subnet_cidrs" {
  description = "CIDR blocks used by application instances."
  type        = list(string)
  default     = ["10.42.20.0/24", "10.42.21.0/24"]

  validation {
    condition     = length(var.app_subnet_cidrs) >= 2
    error_message = "At least two application subnets are required."
  }
}

variable "database_subnet_cidr" {
  description = "CIDR block used by the database instance."
  type        = string
  default     = "10.42.30.0/24"
}

variable "availability_zones" {
  description = "Optional list of availability zones. Defaults to the first available zones in the selected region."
  type        = list(string)
  default     = []
}

variable "enable_nat_gateway" {
  description = "When true, app and database instances stay private and use a NAT Gateway for egress. When false, they receive public IPs but are protected by security groups."
  type        = bool
  default     = false
}

variable "admin_cidr_blocks" {
  description = "CIDR blocks allowed to SSH to the instances. Use your public IP with /32."
  type        = list(string)
  default     = ["127.0.0.1/32"]
}

variable "http_cidr_blocks" {
  description = "CIDR blocks allowed to reach the load balancer on HTTP/HTTPS."
  type        = list(string)
  default     = ["0.0.0.0/0"]
}

variable "ssh_public_key_path" {
  description = "Local path to the SSH public key imported as an AWS key pair."
  type        = string
  default     = "~/.ssh/devops_project_aws.pub"
}

variable "ssh_private_key_path" {
  description = "Local path to the SSH private key written in the generated Ansible inventory."
  type        = string
  default     = "~/.ssh/devops_project_aws"
}

variable "ansible_user" {
  description = "SSH user used by Ansible on Ubuntu instances."
  type        = string
  default     = "ubuntu"
}

variable "load_balancer_instance_type" {
  description = "EC2 instance type for the software load balancer."
  type        = string
  default     = "t3.micro"
}

variable "app_instance_type" {
  description = "EC2 instance type for application nodes."
  type        = string
  default     = "t3.micro"
}

variable "database_instance_type" {
  description = "EC2 instance type for the PostgreSQL node."
  type        = string
  default     = "t3.micro"
}

variable "app_instance_count" {
  description = "Number of application instances. The project requires at least two."
  type        = number
  default     = 2

  validation {
    condition     = var.app_instance_count >= 2
    error_message = "The project requires at least two application instances."
  }
}

variable "root_volume_size" {
  description = "Root EBS volume size in GiB."
  type        = number
  default     = 16
}

variable "application_image" {
  description = "Optional Docker image deployed by Ansible. When null, Terraform uses the ECR repository it creates."
  type        = string
  default     = null
}

variable "application_image_tag" {
  description = "Docker image tag used when the image is pushed to the Terraform-managed ECR repository."
  type        = string
  default     = "latest"
}

variable "application_container_port" {
  description = "Port exposed by the application container."
  type        = number
  default     = 8080
}

variable "database_name" {
  description = "PostgreSQL database name configured by Ansible."
  type        = string
  default     = "calculator"
}

variable "database_user" {
  description = "PostgreSQL application user configured by Ansible."
  type        = string
  default     = "calculator"
}

variable "backup_bucket_name" {
  description = "Optional explicit S3 bucket name. If null, a name is generated with the AWS account id."
  type        = string
  default     = null
}

variable "backup_retention_days" {
  description = "Number of days before local database dumps are deleted by the backup script."
  type        = number
  default     = 30
}

variable "backup_cron_minute" {
  description = "Minute used by the database backup cron."
  type        = string
  default     = "0"
}

variable "backup_cron_hour" {
  description = "Hour used by the database backup cron."
  type        = string
  default     = "2"
}

variable "enable_letsencrypt" {
  description = "Use Let's Encrypt instead of a self-signed certificate on the load balancer."
  type        = bool
  default     = false
}

variable "letsencrypt_email" {
  description = "Email used by Certbot when enable_letsencrypt is true."
  type        = string
  default     = ""
}
