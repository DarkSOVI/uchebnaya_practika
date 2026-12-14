"""Проверки физической модели. Запуск из корня: python db/test_schema.py -v"""
import sqlite3
import unittest
from pathlib import Path


class PhysicalModelTests(unittest.TestCase):
    def setUp(self):
        self.db = sqlite3.connect(":memory:")
        self.addCleanup(self.db.close)
        schema = Path(__file__).with_name("schema.sql")
        self.db.executescript(schema.read_text(encoding="utf-8"))
        self.db.executescript("""
            INSERT INTO Language VALUES ('en','English'),('ru','Русский');
            INSERT INTO Customer VALUES (1,'Студия А'),(2,'Студия Б');
            INSERT INTO Employee VALUES (1,'Анна','менеджер',NULL),(2,'Олег','переводчик',7);
            INSERT INTO Competence VALUES (2,'ru');
            INSERT INTO Project VALUES
                (1,'Игра',1,1,'en','2026-12-15','архив',1,200),
                (2,'Патч',1,1,'en','2026-12-21','новый',NULL,NULL),
                (3,'Демо',2,1,'en','2026-12-21','новый',NULL,NULL);
            INSERT INTO Segment VALUES
                (1,1,'ui','START','Start',1,12),(2,1,'ui','EXIT','Exit',1,12);
            INSERT INTO Translation VALUES
                (1,1,'ru',2,'Старт','готов',NULL,1),(2,2,'ru',2,'Выход','черновик',NULL,0);
        """)

    def test_segment_key(self):
        with self.assertRaises(sqlite3.IntegrityError):
            self.db.execute("INSERT INTO Segment VALUES (3,1,'ui','START','Go',1,NULL)")
        self.db.execute("INSERT INTO Segment VALUES (3,1,'hud','START','Go',1,NULL)")

    def test_translation_unique(self):
        with self.assertRaises(sqlite3.IntegrityError):
            self.db.execute("UPDATE Translation SET segment_id=1 WHERE translation_id=2")

    def test_competence(self):
        with self.assertRaises(sqlite3.IntegrityError):
            self.db.execute("UPDATE Translation SET translator_id=1 WHERE translation_id=1")

    def test_memory(self):
        query = "SELECT target_text FROM ProjectMemory WHERE project_id=? AND language_code='ru'"
        self.assertEqual(self.db.execute(query, (2,)).fetchall(), [('Старт',)])
        self.assertEqual(self.db.execute(query, (3,)).fetchall(), [])

    def test_defect(self):
        with self.assertRaises(sqlite3.IntegrityError):
            self.db.execute("INSERT INTO Defect VALUES (1,99,NULL,'TAGS','Незакрытый тег')")
        self.db.execute("INSERT INTO Defect VALUES (1,1,NULL,'TAGS','Незакрытый тег')")
        self.assertEqual(self.db.execute("PRAGMA foreign_key_check").fetchall(), [])


if __name__ == "__main__":
    unittest.main()
