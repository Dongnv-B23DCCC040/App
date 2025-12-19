const express = require("express");
const router = express.Router();
const controller = require("../controllers/auth.controller");

// Định nghĩa các API:
// POST: /api/auth/register
router.post("/register", controller.register);

// POST: /api/auth/login
router.post("/login", controller.login);

// POST: /api/auth/google-login
router.post("/google-login", controller.googleLogin);

module.exports = router;


