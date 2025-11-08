import React, { useState } from 'react';
import api from '../api/axios';
import { useNavigate } from 'react-router-dom'; // ✅ for redirect after register

function Register() {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const navigate = useNavigate();

  const handleRegister = async () => {
  try {
    api.defaults.baseURL = "http://localhost:8080";
    const res = await api.post("/auth/register", {
      username,
      password,
      role: "ROLE_CUSTOMER",
    });


      // ✅ handle both text or JSON responses safely
      if (res.status === 200) {
        alert('User registered successfully!');
        setUsername('');
        setPassword('');
        navigate('/login'); // ✅ go to login page automatically
      } else {
        alert('Registration failed! Please try again.');
      }
    } catch (err) {
      console.error('Registration error:', err);
      alert(err.response?.data || 'Error during registration!');
    }
  };

  return (
    <div>
      <h2>User Registration</h2>

      <input
        type="text"
        placeholder="Enter username"
        value={username}
        onChange={e => setUsername(e.target.value)}
      /><br />

      <input
        type="password"
        placeholder="Enter password"
        value={password}
        onChange={e => setPassword(e.target.value)}
      /><br />

      <button onClick={handleRegister}>Register</button>
    </div>
  );
}

export default Register;
