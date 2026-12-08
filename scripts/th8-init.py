"""Cross-platform initialization. Keeps existing credentials; never prints secrets."""
import pathlib, secrets, subprocess
root=pathlib.Path(__file__).resolve().parents[1]
subprocess.run(["java","scripts/Th5Keys.java"],cwd=root,check=True)
env=root/".env"
if env.exists():
    print(".env already exists; preserving database credentials.")
else:
    keys=root/".th5-local"
    names=["AUTH_DB_PASSWORD","ATHLETE_DB_PASSWORD","TOURNAMENT_DB_PASSWORD","MATCH_DB_PASSWORD","NOTIFICATION_DB_PASSWORD","RABBITMQ_PASSWORD"]
    values={k:secrets.token_urlsafe(32) for k in names}
    values["TH5_SERVICE_KEY"]=(keys/"service.key").read_text().strip()
    values["TH5_DEMO_PASSWORD"]=(keys/"demo-password.txt").read_text().strip()
    values["TH6_LAB_FAULTS"]="false"
    env.write_text("".join(k+"="+v+"\n" for k,v in values.items()),encoding="ascii")
    try: env.chmod(0o600)
    except OSError: pass
    print("TH8 local keys and .env ready. Never commit secrets.")
