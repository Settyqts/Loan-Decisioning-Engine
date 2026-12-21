import { useState } from "react";
import { apiRequest } from "../services/api";

function BackendConnection() {
  const [username, setUsername] = useState("lde_api_user");
  const [password, setPassword] = useState("");
  const [status, setStatus] = useState("");
  const [loading, setLoading] = useState(false);
  const [connected, setConnected] = useState(false);

  async function testConnection(event) {
    event.preventDefault();
    setLoading(true);
    setStatus("");
    setConnected(false);

    try {
      const result = await apiRequest("/api/approvals/1", {
        username,
        password,
      });

      setConnected(true);
      setStatus(
        `Connection successful. Application 1 returned ${result.length ?? 1} approval record(s).`
      );
    } catch (error) {
      setStatus(error.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <section className="backend-connection">
      <h2>Backend API Connection</h2>
      <p>Connect the dashboard to the LDE Java backend.</p>

      <form onSubmit={testConnection}>
        <label htmlFor="api-username">API Username</label>
        <input
          id="api-username"
          value={username}
          onChange={(event) => setUsername(event.target.value)}
          required
        />

        <label htmlFor="api-password">API Password</label>
        <input
          id="api-password"
          type="password"
          value={password}
          onChange={(event) => setPassword(event.target.value)}
          required
        />

        <button type="submit" disabled={loading}>
          {loading ? "Connecting..." : "Test Backend Connection"}
        </button>
      </form>

      {status && (
        <p className={connected ? "connection-success" : "connection-error"}>
          {status}
        </p>
      )}
    </section>
  );
}

export default BackendConnection;
