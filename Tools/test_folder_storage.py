"""Regression checks for YiliGram dialog_filter layouts. Run with Python 3."""
import re
import sqlite3
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SOURCE = (ROOT / "TMessagesProj/src/main/java/org/telegram/messenger/MessagesStorage.java").read_text(encoding="utf-8")


class FolderStorageTest(unittest.TestCase):
    def check_layout(self, legacy):
        create = re.search(r'"(CREATE TABLE dialog_filter\([^"]+\))"', SOURCE)[1]
        alter = re.search(r'"(ALTER TABLE dialog_filter ADD COLUMN emoticon TEXT)"', SOURCE)[1]
        columns = re.search(r'FILTER_COLUMNS\s*=\s*"([^"]+)"', SOURCE)[1]
        write = re.search(r'REPLACE_FILTER\s*=\s*"([^"]+)" \+ FILTER_COLUMNS \+ "([^"]+)"', SOURCE)
        self.assertEqual(SOURCE.count("database.executeFast(REPLACE_FILTER)"), 2)
        db = sqlite3.connect(":memory:")
        self.addCleanup(db.close)
        db.execute(create.replace(", emoticon TEXT", "") if legacy else create)
        db.execute("INSERT INTO dialog_filter(id,title,entities,noanimate) VALUES(2,'Work',X'15C4B51C00000000',1)")
        for _ in range(2):
            if "emoticon" not in {row[1] for row in db.execute("PRAGMA table_info(dialog_filter)")}:
                db.execute(alter)
        read = "SELECT " + columns + " FROM dialog_filter WHERE id=2"
        entities = bytes.fromhex("15C4B51C00000000")
        self.assertEqual(db.execute(read).fetchone()[4:], ("Work", -1, None, entities, 1))
        values = (2, 1, 0, 4, "Work", -1, "W", entities, 1)
        db.execute(write[1] + columns + write[2], values)
        self.assertEqual(db.execute(read).fetchone(), values)

    def test_upgraded_database(self):
        self.check_layout(True)

    def test_new_database(self):
        self.check_layout(False)


if __name__ == "__main__":
    unittest.main()
