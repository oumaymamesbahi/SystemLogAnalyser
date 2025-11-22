# Log -> Filebeat -> Kafka -> Logstash: Test and debug commands

This README documents simple commands you can run to test the delivery and parsing pipeline used in this project.

Paths and assumptions
- Host log file: `C:\logs\test.log` (mounted into Filebeat as `/app/logs/test.log`)
- Docker compose file: `docker/docker-compose.yml`
- Filebeat container: `filebeat`
- Kafka container: `kafka`
- Logstash container: `logstash`

1) Append a well-formed log line from Windows PowerShell
```powershell
Add-Content -Path 'C:\logs\test.log' -Value '[2025-11-21 12:00] INFO: Manual test preserved user_id=999'
```

2) (Alternative) Append from inside the Filebeat container
```powershell
# Run from the repo root
docker compose -f docker/docker-compose.yml exec filebeat sh -c "printf '[2025-11-21 12:00] INFO: Manual test preserved user_id=999\n' >> /app/logs/test.log"
```

3) Check Filebeat logs for harvesting activity
```powershell
docker compose -f docker/docker-compose.yml logs --no-color --tail=200 filebeat
```
Look for lines mentioning `Harvester started for file` or events being published.

4) Inspect Kafka payloads (raw JSON values)
```powershell
docker compose -f docker/docker-compose.yml exec kafka /usr/bin/kafka-console-consumer --bootstrap-server localhost:9092 --topic app-logs --from-beginning --max-messages 10 --property print.value=true
```
The JSON printed should have a `message` field containing the original log line.

5) Tail Logstash logs and search for a parsed event (example: `user_id=999`)
```powershell
docker compose -f docker/docker-compose.yml logs --no-color -f logstash | Select-String -Pattern 'user_id=999'
```
You should see a rubydebug event like:
```
{
  "raw_message" => "[2025-11-21 12:00] INFO: Manual test preserved user_id=999",
  "msg" => "Manual test preserved",
  "level" => "info",
  "user_id" => 999,
  "@timestamp" => 2025-11-21T12:00:00.000Z,
  ...
}
```

6) Restart Logstash (to pick up a changed consumer `group_id` or config)
```powershell
docker compose -f docker/docker-compose.yml restart logstash
```

7) Reconsume-from-beginning testing note
- If `auto_offset_reset => "earliest"` is set and you use a new `group_id` for Logstash, the consumer will start from the beginning of the topic.
- To quickly test reconsumption: change the `group_id` in `docker/logstash/pipeline/logstash.conf` to a new unique value, then restart Logstash.

8) Malformed messages
- The pipeline tags messages missing a leading `[` with `_malformed` and writes them to `/usr/share/logstash/logs/malformed.log` inside the Logstash container.
- To inspect malformed events:
```powershell
# show last 50 lines of the malformed file inside the container
docker compose -f docker/docker-compose.yml exec logstash sh -c "tail -n 50 /usr/share/logstash/logs/malformed.log || true"
```

9) Quick tests for corner cases
- Missing bracket:
```powershell
Add-Content -Path 'C:\logs\test.log' -Value 'MALFORMED test no bracket user_id=2002'
```
- Extra spaces / double-colon:
```powershell
Add-Content -Path 'C:\logs\test.log' -Value '[2025-11-21 12:11] INFO::   Spaced   test   user_id=2003'
```
Then watch Logstash logs and the malformed file to see how they are handled.

Notes and best practices
- Prefer appending lines programmatically (single write, newline-terminated) instead of editing the log file in-place with editors that do atomic temp-file saves.
- Fixing the log writer to emit full newline-terminated lines atomically is the correct long-term solution.
- Use the `_malformed` tag to triage problematic writes until you fix the producer.

