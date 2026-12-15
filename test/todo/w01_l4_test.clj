(ns todo.w01-l4-test
  "Check for lesson w01-l4: Jetty serves the handler."
  (:require
   [clojure.test :refer [deftest is]]
   [todo.server :as server])
  (:import
   (java.net URI)
   (java.net.http HttpClient HttpRequest HttpResponse$BodyHandlers)
   (org.eclipse.jetty.server Server)))

(defn- http-get [url]
  (let [response (.send (HttpClient/newHttpClient)
                        (.build (HttpRequest/newBuilder (URI. url)))
                        (HttpResponse$BodyHandlers/ofString))]
    {:status (.statusCode response)
     :body   (.body response)}))

(deftest server-test
  ;; port 0 asks the OS for a free port, so the test does not clash with a server you run on 3000
  (let [^Server jetty (server/start! {:port 0})
        port          (.getPort (.getURI jetty))]
    (try
      (is (= {:status 200, :body "{\"status\":\"ok\"}"}
             (http-get (str "http://localhost:" port "/api/health"))))
      (finally
        (server/stop!)))))
