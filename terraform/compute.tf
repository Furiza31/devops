resource "aws_key_pair" "operator" {
  key_name   = "${local.name_prefix}-operator"
  public_key = file(local.ssh_public_key_path)
}

resource "aws_instance" "load_balancer" {
  ami                         = data.aws_ami.ubuntu.id
  instance_type               = var.load_balancer_instance_type
  subnet_id                   = aws_subnet.public.id
  vpc_security_group_ids      = [aws_security_group.load_balancer.id]
  key_name                    = aws_key_pair.operator.key_name
  associate_public_ip_address = true

  root_block_device {
    volume_size = var.root_volume_size
    volume_type = "gp3"
    encrypted   = true
  }

  tags = {
    Name = "${local.name_prefix}-lb"
    Role = "load_balancer"
  }
}

resource "aws_instance" "app" {
  count = var.app_instance_count

  ami                         = data.aws_ami.ubuntu.id
  instance_type               = var.app_instance_type
  subnet_id                   = aws_subnet.app[count.index % length(aws_subnet.app)].id
  vpc_security_group_ids      = [aws_security_group.app.id]
  key_name                    = aws_key_pair.operator.key_name
  iam_instance_profile        = aws_iam_instance_profile.app_ecr.name
  associate_public_ip_address = !var.enable_nat_gateway

  root_block_device {
    volume_size = var.root_volume_size
    volume_type = "gp3"
    encrypted   = true
  }

  tags = {
    Name = "${local.name_prefix}-app-${count.index + 1}"
    Role = "app"
  }
}

resource "aws_instance" "database" {
  ami                         = data.aws_ami.ubuntu.id
  instance_type               = var.database_instance_type
  subnet_id                   = aws_subnet.database.id
  vpc_security_group_ids      = [aws_security_group.database.id]
  key_name                    = aws_key_pair.operator.key_name
  iam_instance_profile        = aws_iam_instance_profile.database_backup.name
  associate_public_ip_address = !var.enable_nat_gateway

  root_block_device {
    volume_size = var.root_volume_size
    volume_type = "gp3"
    encrypted   = true
  }

  tags = {
    Name = "${local.name_prefix}-db"
    Role = "database"
  }
}
