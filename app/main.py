from fastapi import FastAPI

from app import models  # noqa: F401  (registers the tables)
from app.database import Base, engine

Base.metadata.create_all(bind=engine)

app = FastAPI(title="GridGuard", version="0.1.0")


@app.get("/health")
def health():
    return {"status": "ok"}