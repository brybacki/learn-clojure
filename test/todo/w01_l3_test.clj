(ns todo.w01-l3-test
  "Check for lesson w01-l3: a Ring handler is a plain function."
  (:require
   [clojure.test :refer [deftest is]]
   [todo.handler :as handler]))

(deftest health-test
  (let [response (handler/handler {:request-method :get, :uri "/api/health"})]
    (is (= 200 (:status response)))
    (is (= "application/json" (get-in response [:headers "Content-Type"])))
    (is (= "{\"status\":\"ok\"}" (:body response)))))

(deftest not-found-test
  (let [response (handler/handler {:request-method :get, :uri "/no-such-page"})]
    (is (= 404 (:status response)))))
