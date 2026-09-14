(ns learn-clojure.hello
  "A first namespace. Evaluate the forms below one by one in the REPL.")

(defn greet
  "Return a greeting for `name`."
  [name]
  (str "Hello, " name "!"))

(defn -main
  "Entry point for `clojure -M -m learn-clojure.hello`."
  [& args]
  (println (greet (or (first args) "World"))))

(comment
  ;; A "rich comment" block. Nothing here runs on load.
  ;; Put the cursor inside a form and evaluate it in your editor.

  (greet "Clojure")
  ;; => "Hello, Clojure!"

  (map greet ["Ada" "Grace" "Rich"])

  (-main)
  ;; prints "Hello, World!"
  )
