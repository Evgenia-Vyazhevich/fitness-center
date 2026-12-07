# Лабораторная работа № 6. Мониторинг фитнес-центра

Соберите проект из его корня командой `mvn verify`. Нужны Java 17+ и Maven. На Windows можно использовать `.\mvn.cmd`, если Maven установлен через расширение VS Code или указан в `MAVEN_HOME`.

Запустите три процесса в отдельных терминалах PowerShell из корня проекта. `prometheus.exe` и `grafana-server.exe` берутся из Windows-дистрибутивов. Для Grafana подставьте путь к распакованному каталогу.

```powershell
java -jar target/fitness-center-1.0-SNAPSHOT.jar --monitor
```

```powershell
prometheus.exe --config.file=monitoring/prometheus.yml --storage.tsdb.path=target/prometheus --web.listen-address=127.0.0.1:9090
```

```powershell
$grafana = 'C:\tools\grafana'
$env:GF_PATHS_PROVISIONING = (Resolve-Path monitoring/provisioning).Path
$env:FITNESS_DASHBOARDS_PATH = (Resolve-Path monitoring/dashboards).Path
$env:GF_PATHS_DATA = (New-Item -ItemType Directory -Force target/grafana).FullName
$env:GF_SERVER_HTTP_ADDR = '127.0.0.1'
& "$grafana/bin/grafana-server.exe" --homepath "$grafana"
```

1. Откройте [метрики приложения](http://127.0.0.1:8081/metrics) и [Prometheus Targets](http://127.0.0.1:9090/targets). Дождитесь статуса **UP**.
2. Выполните в Prometheus запросы `application_operations_total`, `application_operations_success_total`, `application_operations_error_total` и `fitness_training_enrollments_total`.
3. Откройте [дашборд «Фитнес-центр»](http://127.0.0.1:3000/d/fitness-center/fitness-center). Prometheus и панели появляются автоматически через provisioning.
4. После первого scrape выполните на свежем экземпляре приложения, собранном с профилем standard:

   ```powershell
   curl.exe -i -X POST http://127.0.0.1:8081/enroll
   curl.exe -i -X POST http://127.0.0.1:8081/enroll
   curl.exe -i -X POST http://127.0.0.1:8081/enroll
   ```

   Ответы 201, 201 и 409 означают две записи и один отказ. После следующего scrape общие счётчики покажут 3 операции, 2 успеха и 1 ошибку. Индивидуальная метрика по результатам покажет `enrolled=2` и `full=1`. При перезапуске приложения счётчики начинаются с нуля.

Logback записывает событие отказа с идентификаторами тренировки и клиента. Метрики показывают, сколько было отказов и как их число менялось. Checkstyle проверяет исходный код на этапе Jenkins Static Analysis.

После отправки коммита проверьте в Console Output Jenkins хеш Checkout и результаты Build, Static Analysis, Test и Package. Для повторной демонстрации запустите JAR, собранный из этого коммита.
