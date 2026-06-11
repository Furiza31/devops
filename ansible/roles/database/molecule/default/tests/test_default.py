def test_postgresql_is_running(host):
    service = host.service("postgresql")
    assert service.is_running
    assert service.is_enabled


def test_postgresql_port_is_open(host):
    assert host.socket("tcp://0.0.0.0:5432").is_listening


def test_database_exists(host):
    result = host.run("sudo -u postgres psql -tAc \"SELECT 1 FROM pg_database WHERE datname = 'calculator_test'\"")
    assert result.rc == 0
    assert result.stdout.strip() == "1"
