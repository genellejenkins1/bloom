# Bloom — ML / AI Analytics Companion (Python)

A Python layer that adds data-science and AI capabilities on top of the JavaFX
role-based access app. Each module runs standalone on synthetic demo data, or can be
pointed at the real `appDatabase.db` / a help-article export.

| Module | File | Skills showcased | Status |
|---|---|---|---|
| Semantic search + RAG over help articles | `semantic_help_search.py` | embeddings/vector search, retrieval, LLM RAG (pgvector-ready) | runs |
| Login anomaly detection | `login_anomaly.py` | unsupervised ML (IsolationForest), security analytics, feature engineering | runs |
| Usage analytics dashboard | `usage_analytics.py` | SQL, pandas, data visualization | runs |

## Run
```bash
pip install scikit-learn pandas numpy matplotlib
# Semantic help search (offline TF-IDF; embeddings backend optional)
python analytics/semantic_help_search.py "how do I reset my password" --k 3
python analytics/semantic_help_search.py "invite a teacher" --role admin --backend tfidf
#   -> set OPENAI_API_KEY/ANTHROPIC_API_KEY for an LLM-composed answer (RAG)
#   -> pip install sentence-transformers and use --backend embeddings for vector search

# Login anomaly detection
python analytics/login_anomaly.py

# Usage analytics (builds a demo SQLite, or pass --db appDatabase.db)
python analytics/usage_analytics.py
```

## How this maps to production
- **Semantic search** uses TF-IDF by default so it runs with zero downloads, but the
  retrieval interface is identical to an embeddings backend. Swapping in
  `sentence-transformers` (or an API embedding model) + **pgvector** turns this into the
  embedding pipeline / recommendation pattern described on my resume — same code path.
- **Anomaly detection** engineers behavioral features (off-hours, failed-attempt
  counts, privilege level) and flags outliers; in production the app would write a real
  `AccessLog` table and this would run on a schedule.
- **Usage analytics** queries the same `Users` / `Invitations` schema the Java app uses.

> Demo data is synthetic. No real credentials or user data are included.
