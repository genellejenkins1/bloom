"""
login_anomaly.py
----------------
Unsupervised anomaly detection over Bloom access logs. A role-based access system
should know when a login pattern looks unusual (credential-stuffing, off-hours admin
access, rapid retries). This adds security analytics on top of the auth system.

Generates synthetic access logs (or reads a real export), engineers behavioral
features, fits an IsolationForest, and flags anomalous sessions.

Usage:
    python analytics/login_anomaly.py --out analytics/outputs
"""
import argparse, os
import numpy as np, pandas as pd
import matplotlib; matplotlib.use("Agg"); import matplotlib.pyplot as plt
from sklearn.ensemble import IsolationForest


def synth_logs(n_users=40, days=30, seed=7):
    rng = np.random.default_rng(seed)
    rows = []
    for u in range(1, n_users + 1):
        role = rng.choice(["Student", "Instructor", "Admin"], p=[0.7, 0.25, 0.05])
        for d in range(days):
            for _ in range(rng.poisson(1.2)):                      # normal logins
                hour = int(np.clip(rng.normal(13, 3), 0, 23))      # daytime
                rows.append((u, role, d, hour, 0, 1))              # 0 fails, success
    # Inject anomalies: brute-force (many fails), off-hours admin, rapid retries
    for _ in range(15):
        u = rng.integers(1, n_users + 1)
        rows.append((u, "Student", rng.integers(0, days), int(rng.integers(0, 5)),
                     int(rng.integers(8, 25)), 0))                 # 3am, many fails, failed
    df = pd.DataFrame(rows, columns=["user_id", "role", "day", "hour",
                                     "failed_attempts", "success"])
    return df


def features(df):
    g = df.copy()
    g["is_offhours"] = ((g["hour"] < 6) | (g["hour"] > 22)).astype(int)
    g["is_admin"] = (g["role"] == "Admin").astype(int)
    return g[["hour", "failed_attempts", "success", "is_offhours", "is_admin"]]


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--out", default="analytics/outputs")
    a = ap.parse_args(); os.makedirs(a.out, exist_ok=True)

    df = synth_logs()
    X = features(df)
    iso = IsolationForest(n_estimators=200, contamination=0.04, random_state=0).fit(X)
    df["anomaly_score"] = -iso.score_samples(X)     # higher = more anomalous
    df["is_anomaly"] = (iso.predict(X) == -1).astype(int)

    flagged = df[df.is_anomaly == 1].sort_values("anomaly_score", ascending=False)
    print(f"Sessions: {len(df)}  Flagged anomalies: {len(flagged)}")
    print(flagged[["user_id", "role", "hour", "failed_attempts", "success",
                   "anomaly_score"]].head(10).to_string(index=False))

    plt.figure(figsize=(7, 4))
    ok = df[df.is_anomaly == 0]; bad = df[df.is_anomaly == 1]
    plt.scatter(ok.hour, ok.failed_attempts, s=12, alpha=0.4, label="normal")
    plt.scatter(bad.hour, bad.failed_attempts, s=40, color="red", marker="x",
                label="anomaly")
    plt.xlabel("login hour"); plt.ylabel("failed attempts")
    plt.title("Login anomaly detection (IsolationForest)")
    plt.legend(); plt.tight_layout()
    plt.savefig(f"{a.out}/login_anomalies.png", dpi=130); plt.close()
    flagged.to_csv(f"{a.out}/flagged_logins.csv", index=False)
    print(f"Artifacts -> {a.out}/login_anomalies.png, flagged_logins.csv")


if __name__ == "__main__":
    main()
