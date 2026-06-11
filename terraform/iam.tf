resource "aws_iam_role" "database_backup" {
  name               = "${local.name_prefix}-database-backup-role"
  assume_role_policy = data.aws_iam_policy_document.ec2_assume_role.json

  tags = {
    Name = "${local.name_prefix}-database-backup-role"
  }
}

resource "aws_iam_policy" "database_backup_s3" {
  name        = "${local.name_prefix}-database-backup-s3-policy"
  description = "Allow the database instance to write and restore backups from the project S3 bucket."
  policy      = data.aws_iam_policy_document.database_backup_s3.json
}

resource "aws_iam_role_policy_attachment" "database_backup_s3" {
  role       = aws_iam_role.database_backup.name
  policy_arn = aws_iam_policy.database_backup_s3.arn
}

resource "aws_iam_instance_profile" "database_backup" {
  name = "${local.name_prefix}-database-backup-profile"
  role = aws_iam_role.database_backup.name
}

resource "aws_iam_role" "app_ecr" {
  name               = "${local.name_prefix}-app-ecr-role"
  assume_role_policy = data.aws_iam_policy_document.ec2_assume_role.json

  tags = {
    Name = "${local.name_prefix}-app-ecr-role"
  }
}

resource "aws_iam_policy" "app_ecr_read" {
  name        = "${local.name_prefix}-app-ecr-read-policy"
  description = "Allow application instances to pull the Calculator API image from ECR."
  policy      = data.aws_iam_policy_document.app_ecr_read.json
}

resource "aws_iam_role_policy_attachment" "app_ecr_read" {
  role       = aws_iam_role.app_ecr.name
  policy_arn = aws_iam_policy.app_ecr_read.arn
}

resource "aws_iam_instance_profile" "app_ecr" {
  name = "${local.name_prefix}-app-ecr-profile"
  role = aws_iam_role.app_ecr.name
}
