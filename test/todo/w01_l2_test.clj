(ns todo.w01-l2-test
  "Check for lesson w01-l2: a todo is a map."
  (:require
   [clojure.test :refer [deftest is testing]]
   [todo.todo :as todo]))

(deftest new-todo-test
  (is (= {:id 1, :title "Buy milk", :done? false}
         (todo/new-todo 1 "Buy milk"))))

(deftest complete-test
  (let [t (todo/new-todo 1 "Buy milk")]
    (testing "complete returns a map with :done? true"
      (is (true? (:done? (todo/complete t)))))
    (testing "the old map keeps :done? false"
      (todo/complete t)
      (is (false? (:done? t))))))

(deftest rename-test
  (let [t (todo/new-todo 1 "Buy milk")]
    (is (= {:id 1, :title "Buy oat milk", :done? false}
           (todo/rename t "Buy oat milk")))))
