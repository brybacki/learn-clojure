# Setting up a Clojure project from scratch

This is how this repository was set up, step by step. Each step names the
closest Java equivalent. Clojure runs on the JVM, so most of the Java ecosystem
carries over: the same JDK, the same Maven repositories, the same `.jar` files.

## Overview of the pieces

| Clojure                        | Java equivalent                       | Notes                                                        |
| ------------------------------ | ------------------------------------- | ------------------------------------------------------------ |
| JDK                            | JDK                                   | Identical. Clojure is a `.jar` that runs on the JVM.         |
| Clojure CLI (`clojure`, `clj`) | `mvn` / `gradle`                      | Resolves dependencies, builds a classpath, starts the JVM.   |
| `deps.edn`                     | `pom.xml` / `build.gradle`            | Declares source paths, dependencies and aliases.             |
| Alias in `deps.edn`            | Maven profile / Gradle task           | A named set of extra deps and JVM or main options.           |
| Maven Central, Clojars         | Maven Central                         | Clojars is a second repository for Clojure libraries.        |
| `~/.m2/repository`             | `~/.m2/repository`                    | The same local cache. Shared with your Java projects.        |
| `.cpcache/`                    | `target/`                             | Cached classpath computations. Safe to delete.               |
| Namespace                      | Package + class                       | One namespace per file. Holds functions instead of methods.  |
| `src/learn_clojure/hello.clj`  | `src/main/java/learn/clojure/Hello.java` | Path mirrors the namespace name, with `-` becoming `_`.   |
| `-main`                        | `public static void main`             | Entry point when run from the command line.                  |
| nREPL                          | JDWP debug port / JShell              | A socket the editor connects to. Sends code, gets results.   |
| mise                           | SDKMAN / jenv                         | Installs and pins tool versions per directory.               |

There is also Leiningen (`lein`), an older build tool with a `project.clj`
file. It relates to the Clojure CLI roughly as Gradle relates to Maven. Many
tutorials still use it. This project uses the Clojure CLI, which is the
official tool.

## Step 1: install a JDK and the Clojure CLI

Any JDK 21 or newer works. The Clojure CLI is a shell script plus a small
`.jar`. It downloads Clojure itself as a normal Maven dependency.

This project pins both with mise. Install mise, then run once in the project
directory:

```sh
mise install
```

The versions are read from `mise.toml`:

```toml
[tools]
java = "temurin-25.0.3+9.0.LTS"
clojure = "1.12.3.1577"
```

Java analogy: this is `.sdkmanrc` or `.java-version`, extended to cover the
build tool as well as the JDK.

Without mise, follow <https://clojure.org/guides/install_clojure>. On macOS:

```sh
brew install clojure/tools/clojure
```

Check:

```sh
java -version
clojure --version
```

## Step 2: create `deps.edn`

Create a file named `deps.edn` at the project root:

```clojure
{:paths ["src"]
 :deps {org.clojure/clojure {:mvn/version "1.12.3"}}
 :aliases
 {:nrepl {:extra-deps {nrepl/nrepl {:mvn/version "1.3.1"}
                       cider/cider-nrepl {:mvn/version "0.52.1"}}
          :main-opts ["-m" "nrepl.cmdline" "--middleware" "[cider.nrepl/cider-middleware]"]}}}
```

The file is EDN, a data format that is a subset of Clojure syntax. Curly braces
are a map, square brackets are a vector, words starting with `:` are keywords.

- `:paths` lists source directories. Java analogy: `src/main/java`, or
  `sourceSets` in Gradle. There is no compile step. The `.clj` files go on the
  classpath as they are and get compiled when loaded.
- `:deps` lists dependencies as `group/artifact {:mvn/version "x"}`. Java
  analogy: `<dependency>` in `pom.xml`. The coordinates are the same Maven
  coordinates. `org.clojure/clojure` is `groupId` `org.clojure`, `artifactId`
  `clojure`.
- `:aliases` are named additions you turn on from the command line with
  `-M:name` or `-A:name`. Java analogy: Maven profiles, or a Gradle task that
  adds a configuration. `:extra-deps` adds dependencies only when the alias is
  active. `:main-opts` are the arguments passed to `clojure.main`, here telling
  it to run the `nrepl.cmdline` namespace.

To resolve and download all dependencies without running anything:

```sh
clojure -P
clojure -P -M:nrepl
```

Java analogy: `mvn dependency:resolve`. Downloads go to `~/.m2/repository`.

## Step 3: create the first namespace

Create `src/learn_clojure/hello.clj`:

```clojure
(ns learn-clojure.hello
  "A first namespace.")

(defn greet
  "Return a greeting for `name`."
  [name]
  (str "Hello, " name "!"))

(defn -main
  [& args]
  (println (greet (or (first args) "World"))))

(comment
  (greet "Clojure")
  (-main))
```

Naming rules:

- The namespace `learn-clojure.hello` maps to the path `learn_clojure/hello.clj`
  under a `:paths` directory. Dots become directory separators, as in Java
  packages. Dashes become underscores, because `-` is not valid in a JVM class
  name.
- `ns` declares the namespace and is the first form in the file. Java analogy:
  the `package` line plus the `import` block. Requires of other namespaces go
  inside the `ns` form.
- `defn` defines a function in the namespace. Java analogy: a `public static`
  method. The string after the name is the docstring, like Javadoc.
- `-main` with the leading dash is the entry point that `clojure -M -m` looks
  for. `[& args]` is a varargs parameter, like `String... args`.
- `(comment ...)` is a form that evaluates to `nil` and ignores its contents.
  Code inside it does not run when the file loads. It is a scratchpad for
  things you send to the REPL by hand. Java has no equivalent. JShell
  sessions come closest.

Run it:

```sh
clojure -M -m learn-clojure.hello
clojure -M -m learn-clojure.hello Ada
```

`-M` means "run `clojure.main`". `-m` names the namespace whose `-main` to
call. Java analogy: `java -cp ... learn.clojure.Hello Ada`, with the classpath
built for you.

## Step 4: set up the REPL for the editor

A Java developer edits, compiles, restarts, and checks. A Clojure developer
starts one JVM at the beginning of the day and keeps it running. The editor
sends single functions or expressions into that JVM and shows the result. Code
changes take effect immediately, without a restart.

The protocol between editor and JVM is nREPL. The `:nrepl` alias in `deps.edn`
adds the nREPL server and the `cider-nrepl` middleware, which gives the editor
completion, documentation lookup, and navigation. Java analogy: starting the
JVM with `-agentlib:jdwp` so a debugger can attach, except here the connection
evaluates code rather than stepping through it.

Start the server:

```sh
clojure -M:nrepl
```

It prints a port and writes it to `.nrepl-port`. The editor reads that file to
connect. `.nrepl-port` is in `.gitignore`.

Both Calva and Cursive can also start the JVM themselves. Calva calls it
"jack-in". It runs the same command, injecting its own nREPL dependencies, so
the `:nrepl` alias is optional for them. It is useful when you want to start the
JVM in a terminal and connect from the editor, or when you use another editor.

Editor-specific steps are in the [README](../README.md#the-repl-workflow).

## Step 5: `.gitignore`

The relevant entries:

```
.cpcache/
.nrepl-port
target/
*.jar
*.class
```

`.cpcache/` is where the Clojure CLI caches computed classpaths, keyed by a
hash of `deps.edn`. Delete it if dependency resolution looks stale. The Leiningen
entries (`.lein-*`) do no harm and cover the case where you try `lein` later.

## Where to go next

- Add a namespace per topic under `src/learn_clojure/`, each with a `comment`
  block at the bottom.
- To add a library, find its Maven coordinates on <https://clojars.org> or
  Maven Central, add it to `:deps`, and restart the REPL. Any Java library
  works the same way, and you call it with Java interop:
  `(java.time.LocalDate/now)`.
- To run tests, add a `:test` alias with `io.github.cognitect-labs/test-runner`
  and a `test` path. The `clojure.test` namespace ships with Clojure, so no
  dependency is needed for writing tests. That is a topic for a later step.
- Reference: [deps.edn and the Clojure CLI](https://clojure.org/reference/deps_and_cli).
