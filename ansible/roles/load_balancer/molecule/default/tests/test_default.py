def test_nginx_is_running(host):
    service = host.service("nginx")
    assert service.is_running
    assert service.is_enabled


def test_https_port_is_open(host):
    assert host.socket("tcp://0.0.0.0:443").is_listening


def test_self_signed_certificate_exists(host):
    assert host.file("/etc/nginx/self-signed/molecule-calculator.local.crt").exists
    assert host.file("/etc/nginx/self-signed/molecule-calculator.local.key").exists
