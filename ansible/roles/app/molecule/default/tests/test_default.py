def test_docker_is_running(host):
    service = host.service("docker")
    assert service.is_running
    assert service.is_enabled


def test_application_container_is_running(host):
    result = host.run("sudo docker ps --filter name=calculator-api --format '{{.Names}}'")
    assert result.rc == 0
    assert "calculator-api" in result.stdout


def test_application_port_is_open(host):
    assert host.socket("tcp://0.0.0.0:8080").is_listening
