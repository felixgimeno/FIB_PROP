# FIB_PROP — Hidato

Java desktop implementation of the [Hidato](https://en.wikipedia.org/wiki/Hidato) puzzle game developed for the Programming Projects (PROP) course at FIB (UPC). Forked from `dfolque99/HidatoRep`.

## Project Structure

- `Hidato/src/` — Complete three-layer Java application:
  - `CapaDomini/` — Domain model and algorithms (`Hidato`, `Cell`, `HidatoController`, backtracking + Warnsdorff `SolverController`, UHC + backtracking `GeneratorController`, `DifficultyController`, `Game`, `Ranking`, `User`, `Position`/`Utils`).
  - `CapaPersistencia/` — File-based serialization controllers for boards, games, rankings, and users.
  - `CapaPresentacio/` — Swing GUI (`HidatoMain`, board editor, gameplay, login, rankings, stats).
- `tests/CapaDomini/HidatoDomainTest.java` — Automated unit and integration tests for geometry, board validation, solving (including `VOID` holes and unsolvable boards), hints, generation, difficulty estimation, board repository, and rankings.
- `src/domini/` — Early historical prototype snapshot preserved for reference (superseded by `Hidato/src/`).

## Build & Test

Requires JDK 21 (or compatible JDK):

```bash
make build
make test
```

Launch the desktop GUI (requires a graphical display):

```bash
java -cp build/classes CapaPresentacio.HidatoMain
```

Clean build outputs:

```bash
make clean
```

## License

Licensed under the Apache License, Version 2.0 (`Apache-2.0`). See [LICENSE](LICENSE) for the full license text.
