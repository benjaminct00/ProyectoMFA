import React, { useState } from "react";
import "./VerifyOtp.css";
import axios from "axios";
import { useLocation } from "react-router-dom";
import { API_URL } from "../../api";

const VerifyOtp = () => {
  const [otp, setOtp] = useState("");
  const [msg, setMsg] = useState("");
  const location = useLocation();
  const correo = location.state?.correo;

  const handleSubmit = async (e) => {
    e.preventDefault();
    setMsg("");

    try {
      const res = await axios.post(`${API_URL}/verify-otp`, {
        email: correo,
        otp,
      });
      setMsg(res.data || "Acceso exitoso ✅");
    } catch (err) {
      if (err.response && err.response.data) {
        setMsg(err.response.data);
      } else {
        setMsg("Error al verificar OTP");
      }
    }
  };

  return (
    <div className="wrapper">
      <form onSubmit={handleSubmit}>
        <h1>Verificar OTP</h1>

        <p>
          Hemos enviado un código a: <strong>{correo}</strong>
        </p>

        <div className="input-box">
          <input
            type="text"
            placeholder="Código OTP"
            value={otp}
            onChange={(e) => setOtp(e.target.value)}
            required
          />
        </div>

        <button type="submit">Verificar</button>

        {msg && <p className="message">{msg}</p>}
      </form>
    </div>
  );
};

export default VerifyOtp;
