from pathlib import Path


BASE_DIR = Path(__file__).resolve().parent.parent


def load_text_file(relative_path):
    file_path = BASE_DIR / relative_path
    return file_path.read_text(encoding="utf-8").strip()
