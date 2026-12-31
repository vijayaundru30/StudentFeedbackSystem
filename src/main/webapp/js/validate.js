/*
 * Client-side validation using the JavaScript DOM (Week 2 topic).
 * The same rules are enforced again on the server in Feedback.validate(),
 * because browser checks can always be bypassed.
 */
(function () {
  "use strict";

  var form = document.getElementById("feedbackForm");
  if (!form) { return; }

  var EMAIL = /^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/;
  var ROLL = /^[A-Za-z0-9]{3,20}$/;

  // field id -> function returning an error message ("" when valid)
  var rules = {
    studentName: function (v) {
      if (!v.trim()) { return "Name is required."; }
      if (v.trim().length > 80) { return "Name must be at most 80 characters."; }
      return "";
    },
    rollNo: function (v) {
      if (!v.trim()) { return "Roll number is required."; }
      if (!ROLL.test(v.trim())) { return "Use 3-20 letters or digits."; }
      return "";
    },
    email: function (v) {
      if (!v.trim()) { return "Email is required."; }
      if (!EMAIL.test(v.trim())) { return "Enter a valid email address."; }
      return "";
    },
    course: function (v) { return v ? "" : "Please select a course."; },
    faculty: function (v) { return v ? "" : "Please select a faculty member."; },
    teaching: rating,
    content: rating,
    interaction: rating,
    overall: rating,
    comments: function (v) {
      return v.length > 1000 ? "Comments must be at most 1000 characters." : "";
    }
  };

  function rating(v) {
    var n = parseInt(v, 10);
    return (n >= 1 && n <= 5) ? "" : "Choose a rating from 1 to 5.";
  }

  function showError(id, message) {
    var input = document.getElementById(id);
    var holder = input.closest(".field");
    var out = document.getElementById(id + "Error");
    holder.classList.toggle("invalid", message !== "");
    out.textContent = message;
  }

  function checkField(id) {
    var message = rules[id](document.getElementById(id).value);
    showError(id, message);
    return message === "";
  }

  // validate a field when the user leaves it
  Object.keys(rules).forEach(function (id) {
    var el = document.getElementById(id);
    el.addEventListener("blur", function () { checkField(id); });
    el.addEventListener("input", function () {
      if (el.closest(".field").classList.contains("invalid")) { checkField(id); }
    });
  });

  // live character counter for comments
  var comments = document.getElementById("comments");
  var counter = document.getElementById("commentCount");
  comments.addEventListener("input", function () {
    counter.textContent = comments.value.length + " / 1000";
  });

  form.addEventListener("submit", function (event) {
    var firstBad = null;
    Object.keys(rules).forEach(function (id) {
      if (!checkField(id) && !firstBad) { firstBad = id; }
    });
    if (firstBad) {
      event.preventDefault();
      document.getElementById(firstBad).focus();
    }
  });

  form.addEventListener("reset", function () {
    Object.keys(rules).forEach(function (id) { showError(id, ""); });
    counter.textContent = "0 / 1000";
  });
})();
