"""
semantic_help_search.py
-----------------------
Semantic search + optional RAG question-answering over Bloom's help-article knowledge
base. A Python AI companion to the JavaFX app.

Retrieval is pluggable:
  * default  -> TF-IDF + cosine (runs offline, zero downloads)
  * embeddings -> sentence-transformers if installed (set --backend embeddings)
This mirrors a production embeddings/pgvector pipeline; swap the vectorizer for
pgvector + an embedding model and the retrieval logic is unchanged.

Optional LLM answer (RAG): if OPENAI_API_KEY/ANTHROPIC_API_KEY is set, the top
articles are passed to the model to compose an answer; otherwise an extractive answer
(best-matching article) is returned.

Usage:
    python analytics/semantic_help_search.py "how do I reset my password"
    python analytics/semantic_help_search.py "invite a new teacher" --role admin --k 3
"""
import argparse, json, os
from pathlib import Path
import numpy as np
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.metrics.pairwise import cosine_similarity

HERE = Path(__file__).parent


def load_articles(role=None):
    arts = json.load(open(HERE / "data" / "help_articles.json"))
    if role and role != "all":
        arts = [a for a in arts if a["role"] in (role, "all")]
    return arts


class TfidfIndex:
    def __init__(self, docs):
        self.vec = TfidfVectorizer(stop_words="english")
        self.M = self.vec.fit_transform(docs)

    def query(self, q):
        return cosine_similarity(self.vec.transform([q]), self.M)[0]


class EmbeddingIndex:
    """Optional: sentence-transformers embeddings (production-style)."""
    def __init__(self, docs):
        from sentence_transformers import SentenceTransformer
        self.model = SentenceTransformer("all-MiniLM-L6-v2")
        self.E = self.model.encode(docs, normalize_embeddings=True)

    def query(self, q):
        e = self.model.encode([q], normalize_embeddings=True)
        return (self.E @ e[0])


def llm_answer(question, contexts):
    ctx = "\n\n".join(f"[{c['title']}] {c['body']}" for c in contexts)
    prompt = (f"Answer the user's question using ONLY the help articles below. "
              f"Be concise and cite the article title.\n\nArticles:\n{ctx}\n\n"
              f"Question: {question}\nAnswer:")
    if os.getenv("OPENAI_API_KEY"):
        try:
            from openai import OpenAI
            r = OpenAI().chat.completions.create(model="gpt-4o-mini",
                messages=[{"role": "user", "content": prompt}], temperature=0.2)
            return r.choices[0].message.content.strip(), "LLM (OpenAI)"
        except Exception as e:
            print(f"[OpenAI unavailable: {e}]")
    if os.getenv("ANTHROPIC_API_KEY"):
        try:
            import anthropic
            r = anthropic.Anthropic().messages.create(model="claude-haiku-4-5-20251001",
                max_tokens=250, messages=[{"role": "user", "content": prompt}])
            return r.content[0].text.strip(), "LLM (Anthropic)"
        except Exception as e:
            print(f"[Anthropic unavailable: {e}]")
    # Extractive fallback: lead sentences of the top article
    top = contexts[0]
    return f"{top['body']} (Source: \"{top['title']}\")", "extractive fallback"


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("question")
    ap.add_argument("--role", default=None)
    ap.add_argument("--k", type=int, default=3)
    ap.add_argument("--backend", choices=["tfidf", "embeddings"], default="tfidf")
    a = ap.parse_args()

    arts = load_articles(a.role)
    docs = [f"{x['title']}. {x['body']}" for x in arts]
    index = EmbeddingIndex(docs) if a.backend == "embeddings" else TfidfIndex(docs)
    scores = index.query(a.question)
    order = np.argsort(scores)[::-1][:a.k]
    top = [arts[i] for i in order]

    print(f"Top {a.k} matches ({a.backend}):")
    for i in order:
        print(f"  {scores[i]:.3f}  {arts[i]['title']}  [{arts[i]['role']}]")
    ans, mode = llm_answer(a.question, top)
    print(f"\nAnswer [{mode}]:\n{ans}")


if __name__ == "__main__":
    main()
