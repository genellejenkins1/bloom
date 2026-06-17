"""
usage_analytics.py
------------------
Operational analytics over Bloom's SQLite data, mirroring the real schema (Users,
Invitations + an AccessLog the production app would write). Demonstrates SQL +
pandas + visualization: role distribution, invitation-redemption funnel, login
trends, and help-article engagement.

Point it at the real appDatabase.db, or let it build a synthetic one for the demo.

Usage:
    python analytics/usage_analytics.py --out analytics/outputs
    python analytics/usage_analytics.py --db /path/to/appDatabase.db
"""
import argparse, os, sqlite3, tempfile
import numpy as np, pandas as pd
import matplotlib; matplotlib.use("Agg"); import matplotlib.pyplot as plt


def build_demo_db(path):
    rng = np.random.default_rng(3)
    con = sqlite3.connect(path); cur = con.cursor()
    cur.executescript("""
        DROP TABLE IF EXISTS Users; DROP TABLE IF EXISTS Invitations;
        DROP TABLE IF EXISTS AccessLog; DROP TABLE IF EXISTS HelpArticleViews;
        CREATE TABLE Users(user_id INTEGER PRIMARY KEY, username TEXT, role TEXT,
                           is_admin INT, is_set_up INT);
        CREATE TABLE Invitations(id INTEGER PRIMARY KEY, username TEXT, role TEXT,
                                 is_used INT);
        CREATE TABLE AccessLog(id INTEGER PRIMARY KEY, user_id INT, day INT, success INT);
        CREATE TABLE HelpArticleViews(id INTEGER PRIMARY KEY, article TEXT, role TEXT);
    """)
    roles = rng.choice(["Student", "Instructor", "Admin"], size=60, p=[0.7, 0.25, 0.05])
    for i, r in enumerate(roles, 1):
        cur.execute("INSERT INTO Users VALUES(?,?,?,?,?)",
                    (i, f"user{i}", r, int(r == "Admin"), int(rng.random() > 0.15)))
    # 80 invitations, ~70% redeemed
    for i in range(1, 81):
        r = rng.choice(["Student", "Instructor", "Admin"], p=[0.7, 0.25, 0.05])
        cur.execute("INSERT INTO Invitations VALUES(?,?,?,?)",
                    (i, f"invitee{i}", r, int(rng.random() < 0.7)))
    for d in range(30):
        for _ in range(rng.poisson(25)):
            cur.execute("INSERT INTO AccessLog(user_id,day,success) VALUES(?,?,?)",
                        (int(rng.integers(1, 61)), d, int(rng.random() > 0.1)))
    arts = ["Resetting your password", "Redeeming an invitation code",
            "Understanding roles", "Creating a help article", "Logging in"]
    for _ in range(300):
        cur.execute("INSERT INTO HelpArticleViews(article,role) VALUES(?,?)",
                    (rng.choice(arts), rng.choice(["Student", "Instructor", "Admin"])))
    con.commit(); return con


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--db", default=None)
    ap.add_argument("--out", default="analytics/outputs")
    a = ap.parse_args(); os.makedirs(a.out, exist_ok=True)
    demo_path = a.db or os.path.join(tempfile.gettempdir(), "demo_bloom.db")
    con = sqlite3.connect(a.db) if a.db else build_demo_db(demo_path)

    roles = pd.read_sql("SELECT role, COUNT(*) n FROM Users GROUP BY role", con)
    funnel = pd.read_sql("SELECT SUM(is_used) redeemed, COUNT(*)-SUM(is_used) pending "
                         "FROM Invitations", con).iloc[0]
    logins = pd.read_sql("SELECT day, COUNT(*) logins, SUM(success) ok "
                         "FROM AccessLog GROUP BY day", con)
    arts = pd.read_sql("SELECT article, COUNT(*) views FROM HelpArticleViews "
                       "GROUP BY article ORDER BY views DESC", con)

    print("Role distribution:\n", roles.to_string(index=False))
    print(f"\nInvitation funnel: {int(funnel.redeemed)} redeemed / "
          f"{int(funnel.redeemed + funnel.pending)} sent "
          f"({100*funnel.redeemed/(funnel.redeemed+funnel.pending):.0f}% redemption)")
    print("\nTop help articles:\n", arts.to_string(index=False))

    fig, ax = plt.subplots(2, 2, figsize=(11, 7))
    ax[0, 0].bar(roles.role, roles.n, color="#4285f4"); ax[0, 0].set_title("Users by role")
    ax[0, 1].pie([funnel.redeemed, funnel.pending], labels=["redeemed", "pending"],
                 autopct="%1.0f%%", colors=["#34a853", "#fbbc04"])
    ax[0, 1].set_title("Invitation redemption")
    ax[1, 0].plot(logins.day, logins.logins, label="logins")
    ax[1, 0].plot(logins.day, logins.ok, label="successful"); ax[1, 0].legend()
    ax[1, 0].set_title("Logins over time"); ax[1, 0].set_xlabel("day")
    ax[1, 1].barh(arts.article, arts.views, color="#a142f4")
    ax[1, 1].set_title("Help-article views"); ax[1, 1].invert_yaxis()
    plt.tight_layout(); plt.savefig(f"{a.out}/usage_dashboard.png", dpi=130); plt.close()
    print(f"\nDashboard -> {a.out}/usage_dashboard.png")


if __name__ == "__main__":
    main()
