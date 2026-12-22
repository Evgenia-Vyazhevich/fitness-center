java -jar target/fitness-center-1.0-SNAPSHOT.jar --monitor

prometheus.exe --config.file=monitoring/prometheus.yml --storage.tsdb.path=target/prometheus --web.listen-address=127.0.0.1:9090


$grafana = 'C:\tools\grafana'
$env:GF_PATHS_PROVISIONING = (Resolve-Path monitoring/provisioning).Path
$env:FITNESS_DASHBOARDS_PATH = (Resolve-Path monitoring/dashboards).Path
$env:GF_PATHS_DATA = (New-Item -ItemType Directory -Force target/grafana).FullName
$env:GF_SERVER_HTTP_ADDR = '127.0.0.1'
& "$grafana/bin/grafana-server.exe" --homepath "$grafana"
