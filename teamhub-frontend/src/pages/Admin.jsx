import { useEffect, useState } from "react";
import { adminApi } from "../api/api";
import { useAuth } from "../context/AuthContext";
import { useNavigate } from "react-router-dom";

export default function Admin() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [users, setUsers] = useState([]);
  const [teams, setTeams] = useState([]);
  const [tab, setTab] = useState("users");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    if (user?.role !== "ADMIN") return;
    Promise.all([adminApi.getUsers(), adminApi.getTeams()])
      .then(([u, t]) => { setUsers(u.data); setTeams(t.data); })
      .catch((err) => setError(err.response?.data?.message || "Could not load admin data."))
      .finally(() => setLoading(false));
  }, [user]);

  if (user?.role !== "ADMIN") {
    return <div className="page"><div className="alert error">Admin access required.</div><button className="button secondary" onClick={() => navigate("/")}>Go Home</button></div>;
  }

  async function removeUser(id, name) {
    if (!window.confirm(`Delete user ${name}? This cannot be undone.`)) return;
    try {
      await adminApi.deleteUser(id);
      setUsers((items) => items.filter((item) => item.id !== id));
      setTeams((items) => items.filter((item) => item.leaderId !== id));
    } catch (err) {
      setError(err.response?.data?.message || "Could not delete user.");
    }
  }

  async function removeTeam(id, name) {
    if (!window.confirm(`Delete team ${name}? This cannot be undone.`)) return;
    try {
      await adminApi.deleteTeam(id);
      setTeams((items) => items.filter((item) => item.id !== id));
    } catch (err) {
      setError(err.response?.data?.message || "Could not delete team.");
    }
  }

  async function editUser(item) {
    const name = window.prompt("Name", item.name);
    if (name === null) return;
    const email = window.prompt("Email", item.email);
    if (email === null) return;
    try {
      const response = await adminApi.updateUser(item.id, { name, email, role: item.role });
      setUsers((items) => items.map((u) => u.id === item.id ? response.data : u));
    } catch (err) {
      setError(err.response?.data?.message || "Could not update user.");
    }
  }

  async function editTeam(item) {
    const name = window.prompt("Team name", item.name);
    if (name === null) return;
    const description = window.prompt("Description", item.description || "");
    if (description === null) return;
    const sizeValue = window.prompt("Maximum team size", item.teamSize);
    if (sizeValue === null) return;
    const teamSize = Number(sizeValue);
    if (!Number.isInteger(teamSize) || teamSize < item.memberCount) {
      setError(`Team size must be a whole number and cannot be below ${item.memberCount}.`);
      return;
    }
    try {
      const response = await adminApi.updateTeam(item.id, { name, description, teamSize });
      setTeams((items) => items.map((t) => t.id === item.id ? response.data : t));
    } catch (err) {
      setError(err.response?.data?.message || "Could not update team.");
    }
  }

  if (loading) return <div className="page"><p className="muted">Loading admin dashboard...</p></div>;

  return (
    <div className="page admin-page">
      <div className="page-header">
        <div><span className="eyebrow">Administration</span><h1>Admin Dashboard</h1><p className="muted">Manage TeamHub users and teams.</p></div>
      </div>
      {error && <div className="alert error">{error}</div>}
      <div className="admin-tabs">
        <button className={`button ${tab === "users" ? "primary" : "secondary"}`} onClick={() => setTab("users")}>Users ({users.length})</button>
        <button className={`button ${tab === "teams" ? "primary" : "secondary"}`} onClick={() => setTab("teams")}>Teams ({teams.length})</button>
      </div>
      {tab === "users" ? (
        <div className="admin-table-wrap">
          <table className="admin-table"><thead><tr><th>Name</th><th>Email</th><th>Role</th><th>Actions</th></tr></thead><tbody>
            {users.map((item) => <tr key={item.id}><td>{item.name}</td><td>{item.email}</td><td>{item.role}</td><td className="admin-actions"><button className="button small secondary" onClick={() => editUser(item)}>Edit</button>{item.role !== "ADMIN" && <button className="button small danger-outline" onClick={() => removeUser(item.id, item.name)}>Delete</button>}</td></tr>)}
          </tbody></table>
        </div>
      ) : (
        <div className="admin-table-wrap">
          <table className="admin-table"><thead><tr><th>Team</th><th>Leader</th><th>Members</th><th>Actions</th></tr></thead><tbody>
            {teams.map((item) => <tr key={item.id}><td><strong>{item.name}</strong><div className="muted">{item.description || "No description"}</div></td><td>{item.leaderName}</td><td>{item.memberCount}/{item.teamSize}</td><td className="admin-actions"><button className="button small secondary" onClick={() => editTeam(item)}>Edit</button><button className="button small danger-outline" onClick={() => removeTeam(item.id, item.name)}>Delete</button></td></tr>)}
          </tbody></table>
        </div>
      )}
    </div>
  );
}
