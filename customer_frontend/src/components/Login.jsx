import React, { useState } from "react";
import api from "../api/axios";
import { useNavigate } from "react-router-dom";

function Login() {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const navigate = useNavigate();

  const handleLogin = async () => {
    try {
      const res = await api.post("/auth/login", { username, password });

      // backend now returns jwt, username, role
      const { jwt, role } = res.data;

      if (!jwt) {
        alert("Login failed! No token received.");
        return;
      }

      // save to localStorage
      localStorage.setItem("token", jwt);
      localStorage.setItem("role", role);
      localStorage.setItem("username", username);

      alert("Login successful!");

      // redirect by role
      if (role === "ROLE_ADMIN") navigate("/customers");
      else navigate("/profile");

    } catch (err) {
      console.error("Login error:", err);
      alert(err.response?.data || "Invalid credentials or server error");
    }
  };

  return (
    <div>
      <h2>Login</h2>
      <input
        type="text"
        placeholder="Enter username"
        value={username}
        onChange={(e) => setUsername(e.target.value)}
      /><br />

      <input
        type="password"
        placeholder="Enter password"
        value={password}
        onChange={(e) => setPassword(e.target.value)}
      /><br />

      <button onClick={handleLogin}>Login</button>
    </div>
  );
}

export default Login;
