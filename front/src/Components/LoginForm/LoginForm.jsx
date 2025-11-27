import React, { useState } from "react";
import "./LoginForm.css";
import { FaUser, FaLock } from "react-icons/fa6";
import axios from "axios";
import { useNavigate } from "react-router-dom";
import { API_URL } from "../../api";

const LoginForm = () => {
  const [form, setForm] = useState({ correo: "", contraseña: "" });
  const [msg, setMsg] = useState("");
  const navigate = useNavigate();

  const handleChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setMsg("");

    try {
      const res = await axios.post(`${API_URL}/login`, {
        email: form.correo,
        password: form.contraseña,
      });

      setMsg(res.data.message || "OTP enviado a tu correo");
      navigate("/verify-otp", { state: { correo: res.data.email || form.correo } });
    } catch (err) {
      if (err.response && err.response.data) {
        setMsg(err.response.data);
      } else {
        setMsg("Error al iniciar sesión");
      }
    }
  };

  return (
    <div className="wrapper">
      <form onSubmit={handleSubmit}>
        <h1>Login</h1>

        <div className="input-box">
          <input
            type="email"
            name="correo"
            placeholder="Correo"
            value={form.correo}
            onChange={handleChange}
            required
          />
          <FaUser className="icon" />
        </div>

        <div className="input-box">
          <input
            type="password"
            name="contraseña"
            placeholder="Contraseña"
            value={form.contraseña}
            onChange={handleChange}
            required
          />
          <FaLock className="icon" />
        </div>

        <button type="submit">Login</button>

        {msg && <p className="message">{msg}</p>}

        <div className="register-link">
          <p>
            ¿No tienes una cuenta? <a href="/register">Regístrate</a>
          </p>
        </div>
      </form>
    </div>
  );
};

export default LoginForm;
