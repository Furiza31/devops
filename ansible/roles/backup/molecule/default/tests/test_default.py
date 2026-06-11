def test_backup_packages_are_installed(host):
    assert host.package("postgresql-client").is_installed


def test_aws_cli_is_available(host):
    result = host.run("aws --version")
    assert result.rc == 0


def test_cron_is_running(host):
    service = host.service("cron")
    assert service.is_running
    assert service.is_enabled


def test_backup_script_and_secret_env_exist(host):
    script = host.file("/usr/local/bin/calculator-backup.sh")
    env_file = host.file("/etc/calculator-backup.env")
    assert script.exists
    assert script.mode == 0o700
    assert env_file.exists
    assert env_file.mode == 0o600


def test_backup_cron_is_registered(host):
    result = host.run("sudo crontab -l | grep 'calculator database backup'")
    assert result.rc == 0
