# learn-clojure

A scratch project for learning Clojure. Code lives under `src/`, one namespace
per file. Start with [src/learn_clojure/hello.clj](src/learn_clojure/hello.clj).

How this project was set up, step by step and with Java analogies:
[docs/setup.md](docs/setup.md).

## Lessons

This repo is also a 12-week course: build a small todo app with the libraries
and patterns of the Metabase backend. The plan is in [docs/plan.md](docs/plan.md).
The lesson pages start at [docs/index.html](docs/index.html); with GitHub Pages
on, they are at <https://brybacki.github.io/learn-clojure/>.

Each lesson has a check test in `test/todo/`. Run one lesson's check:

```sh
clojure -X:test :nses '[todo.w01-l2-test]'
```

Start the REPL with the tests on the classpath:

```sh
clojure -M:test:nrepl
```

## Prerequisites

This project uses the official Clojure CLI (`clojure`) with a `deps.edn` file.
Tool versions are pinned in `mise.toml`, so with [mise](https://mise.jdx.dev)
installed and activated in your shell, `java` and `clojure` resolve automatically
inside this directory.

Check that it works:

```sh
clojure --version
```

Without mise, install Java 21+ and the Clojure CLI following
<https://clojure.org/guides/install_clojure>.

## Run it from the command line

```sh
clojure -M -m learn-clojure.hello
clojure -M -m learn-clojure.hello Ada
```

## The REPL workflow

The point of Clojure is to keep a REPL running and send code to it from the
editor. You do not restart anything to see a change. You edit a function,
evaluate it, and call it again.

The loop is:

1. Start a REPL connected to this project.
2. Open a file and load it into the REPL.
3. Put the cursor in a form, evaluate it, read the result inline.
4. Change the code, re-evaluate, repeat.

Every namespace in this repo has a `(comment ...)` block at the bottom. Nothing
inside it runs when the file loads. It is a scratchpad: put the cursor inside a
form there and evaluate it.

### Plain terminal REPL

```sh
clojure
```

Then:

```clojure
(require 'learn-clojure.hello :reload)
(learn-clojure.hello/greet "REPL")
```

Use `:reload` after editing a file to pick up changes.

### VS Code with Calva

1. Install the [Calva](https://marketplace.visualstudio.com/items?itemName=betterthantomorrow.calva) extension.
2. Open this folder in VS Code.
3. Run **Calva: Start a Project REPL and Connect (aka Jack-In)**
   (`Ctrl+Option+C Ctrl+Option+J` on macOS, `Ctrl+Alt+C Ctrl+Alt+J` elsewhere,
   or from the command palette).
4. Pick **deps.edn** as the project type. When asked for aliases, select
   `:nrepl` or none. Calva injects its own nREPL dependencies either way.
5. Open `src/learn_clojure/hello.clj`.
6. Load the file: **Calva: Load/Evaluate Current File and its Requires**
   (`Ctrl+Option+C Enter` on macOS, `Ctrl+Alt+C Enter` elsewhere).
7. Put the cursor inside `(greet "Clojure")` in the `comment` block and
   evaluate it: **Calva: Evaluate Top Level Form** (`Option+Enter` on macOS,
   `Alt+Enter` elsewhere). The result appears inline next to the form and in
   the REPL output window.

Useful commands. On macOS, read `Alt` as `Option`; VS Code shows the key as
`⌥`.

| Action                          | macOS                          | Windows / Linux        |
| ------------------------------- | ------------------------------ | ---------------------- |
| Evaluate top-level form         | `Option+Enter`                 | `Alt+Enter`            |
| Evaluate current form           | `Ctrl+Enter`                   | `Ctrl+Enter`           |
| Load current file               | `Ctrl+Option+C Enter`          | `Ctrl+Alt+C Enter`     |
| Switch REPL ns to current file  | `Ctrl+Option+C Option+N`       | `Ctrl+Alt+C Alt+N`     |
| Clear inline results            | `Escape`                       | `Escape`               |

Alternative: start the REPL yourself with `clojure -M:nrepl` and use
**Calva: Connect to a Running REPL Server in the Project**. Calva reads the
port from the `.nrepl-port` file the server writes.

### IntelliJ with Cursive

1. Install the [Cursive](https://cursive-ide.com) plugin and restart IntelliJ.
2. **File → Open** and choose this folder. Cursive detects `deps.edn` and
   imports it as a Clojure Deps project.
3. Create a run configuration: **Run → Edit Configurations → + → Clojure REPL
   → Local**. Set **Type of REPL** to `nREPL` and **Run with** to `Deps`.
   Optionally tick the `nrepl` alias.
4. Run the configuration. A REPL tool window opens.
5. Open `src/learn_clojure/hello.clj` and use **Tools → REPL → Load File in
   REPL** (`Cmd+Shift+L` / `Ctrl+Shift+L`).
6. Put the cursor inside a form in the `comment` block and use
   **Tools → REPL → Send top form to REPL** (`Cmd+Shift+P` / `Ctrl+Shift+P`).
   The result appears in the REPL window.

Useful commands:

| Action                          | Shortcut (macOS / other)              |
| ------------------------------- | ------------------------------------- |
| Send top form to REPL           | `Cmd+Shift+P` / `Ctrl+Shift+P`        |
| Load file in REPL               | `Cmd+Shift+L` / `Ctrl+Shift+L`        |
| Switch REPL ns to current file  | `Cmd+Shift+N` / `Ctrl+Shift+N`        |
| Sync files in REPL              | `Cmd+Shift+M` / `Ctrl+Shift+M`        |

Alternative: start `clojure -M:nrepl` in a terminal and create a **Clojure
REPL → Remote** run configuration. Cursive can read the port from
`.nrepl-port`.

## Adding a new experiment

1. Create `src/learn_clojure/<topic>.clj`.
2. Start it with `(ns learn-clojure.<topic>)`. The file name uses underscores,
   the namespace uses dashes.
3. Add a `(comment ...)` block at the bottom for things to evaluate by hand.
4. Load the file in the REPL and start evaluating.

## Links

- [Clojure cheatsheet](https://clojure.org/api/cheatsheet)
- [Clojure for the Brave and True](https://www.braveclojure.com)
- [Calva user guide](https://calva.io)
- [Cursive user guide](https://cursive-ide.com/userguide/)
- [deps.edn and the Clojure CLI](https://clojure.org/reference/deps_and_cli)
