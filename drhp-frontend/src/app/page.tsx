"use client";

import { useState } from "react";
import "./globals.css";

export default function Home() {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [loggedIn, setLoggedIn] = useState(false);

  const handleLogin = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError("");

    try {
      // Stub for calling the backend /api/v1/auth/login
      // In production, we'd proxy this via Next.js API routes or fetch direct
      await new Promise((resolve) => setTimeout(resolve, 1000));
      
      if (username === "admin" && password === "password") {
        setLoggedIn(true);
      } else {
        setError("Invalid credentials. Try admin / password.");
      }
    } catch (err) {
      setError("Failed to connect to the server.");
    } finally {
      setLoading(false);
    }
  };

  if (loggedIn) {
    return (
      <div className="container" style={{ alignItems: "flex-start", paddingTop: "4rem" }}>
        <div className="glass-panel animate-fade-in" style={{ width: "100%", maxWidth: "1000px" }}>
          <h1>DRHP Dashboard</h1>
          <p>Welcome back, {username}. Your session is secured.</p>
          
          <div style={{ marginTop: "2rem", display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(250px, 1fr))", gap: "1.5rem" }}>
            <div className="glass-panel" style={{ padding: "1.5rem", background: "rgba(30, 41, 59, 0.4)" }}>
              <h3 style={{ color: "white", marginBottom: "0.5rem" }}>Filings Pipeline</h3>
              <p>2 Active Drafts</p>
            </div>
            <div className="glass-panel" style={{ padding: "1.5rem", background: "rgba(30, 41, 59, 0.4)" }}>
              <h3 style={{ color: "white", marginBottom: "0.5rem" }}>AI Extractions</h3>
              <p>15 Jobs Pending Verification</p>
            </div>
            <div className="glass-panel" style={{ padding: "1.5rem", background: "rgba(30, 41, 59, 0.4)" }}>
              <h3 style={{ color: "white", marginBottom: "0.5rem" }}>Audit Logs</h3>
              <p>Chain Integrity: <strong>Verified</strong></p>
            </div>
          </div>
          
          <button 
            className="btn-primary" 
            style={{ marginTop: "2rem", width: "auto" }}
            onClick={() => setLoggedIn(false)}
          >
            Logout
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="container">
      <div className="login-wrapper animate-fade-in">
        <div className="glass-panel">
          <div style={{ textAlign: "center", marginBottom: "2rem" }}>
            <h1>DRHP Platform</h1>
            <p>Merchant Banker Portal</p>
          </div>
          
          <form onSubmit={handleLogin}>
            <div>
              <input 
                type="text" 
                className="input-field" 
                placeholder="Username" 
                value={username}
                onChange={(e) => setUsername(e.target.value)}
                required
              />
            </div>
            <div>
              <input 
                type="password" 
                className="input-field" 
                placeholder="Password" 
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required
              />
            </div>
            
            {error && (
              <p style={{ color: "var(--danger)", fontSize: "0.875rem", marginBottom: "1rem", textAlign: "center" }}>
                {error}
              </p>
            )}
            
            <button type="submit" className="btn-primary" disabled={loading}>
              {loading ? "Authenticating..." : "Sign In"}
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}
