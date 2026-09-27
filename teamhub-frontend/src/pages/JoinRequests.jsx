import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import PageHeader from "../components/PageHeader";
import EmptyState from "../components/EmptyState";
import Loading from "../components/Loading";
import { joinRequestApi, teamApi } from "../api/api";
import { useAuth } from "../context/AuthContext";

function statusLabel(status) {
  if (!status) return "Pending";
  return status.charAt(0) + status.slice(1).toLowerCase();
}

export default function JoinRequests() {
  const { user } = useAuth();
  const [outgoing, setOutgoing] = useState([]);
  const [incoming, setIncoming] = useState([]);
  const [myTeam, setMyTeam] = useState(null);
  const [loading, setLoading] = useState(true);
  const [action, setAction] = useState(null);
  const [error, setError] = useState("");

  async function load() {
    setLoading(true);
    setError("");
    try {
      const [outgoingResult, teamResult] = await Promise.allSettled([joinRequestApi.getMine(), teamApi.getMine()]);
      if (outgoingResult.status === "fulfilled") setOutgoing(outgoingResult.value.data || []); else setOutgoing([]);
      const team = teamResult.status === "fulfilled" ? (teamResult.value.data || null) : null;
      setMyTeam(team);
      if (team?.id && Number(team.leaderId) === Number(user?.id)) {
        const incomingResult = await joinRequestApi.getForTeam(team.id);
        setIncoming(incomingResult.data || []);
      } else setIncoming([]);
    } catch (err) {
      setError(err.response?.data?.message || "Could not load join requests.");
    } finally { setLoading(false); }
  }

  useEffect(() => { load(); }, [user?.id]);

  async function respond(id, accept) {
    setAction(id); setError("");
    try {
      if (accept) await joinRequestApi.accept(id); else await joinRequestApi.reject(id);
      await load();
    } catch (err) { setError(err.response?.data?.message || "Could not update the request."); }
    finally { setAction(null); }
  }

  async function removeRequest(id) {
    if (!window.confirm("Remove this request from your list?")) return;
    setAction(id); setError("");
    try { await joinRequestApi.remove(id); await load(); }
    catch (err) { setError(err.response?.data?.message || "Could not remove the request."); }
    finally { setAction(null); }
  }

  if (loading) return <Loading />;

  return (
    <>
      <PageHeader title="Join Requests" subtitle="Track requests you sent and requests coming to your team." />
      {error && <div className="alert error">{error}</div>}

      <section className="panel">
        <h2>Requests I Sent</h2>
        {outgoing.length === 0 ? <EmptyState title="No outgoing requests" text="Requests you send to teams will appear here." /> : (
          <div className="request-list">
            {outgoing.map((request) => (
              <div className="request-card" key={request.id}>
                <div className="avatar large">{(request.teamName || "T").charAt(0).toUpperCase()}</div>
                <div className="request-content">
                  <h3>{request.teamName || "Team"}</h3>
                  <p>You requested to join this team.</p>
                  <span className={`request-status ${String(request.status || "PENDING").toLowerCase()}`}>{statusLabel(request.status)}</span>
                </div>
                <button type="button" className="button small secondary" disabled={action === request.id} onClick={() => removeRequest(request.id)}>Remove</button>
              </div>
            ))}
          </div>
        )}
      </section>

      <section className="panel" style={{ marginTop: "1.5rem" }}>
        <h2>Requests to My Team</h2>
        {!myTeam ? <EmptyState title="You don't have a team yet" text="Create or join a team to receive incoming requests." /> : incoming.length === 0 ? (
          <EmptyState title="No incoming requests" text="Requests from students who want to join your team will appear here." />
        ) : (
          <div className="request-list">
            {incoming.map((request) => {
              const applicantName = request.userName || "Student";
              return (
                <div className="request-card" key={request.id}>
                  <div className="avatar large">{applicantName.charAt(0).toUpperCase()}</div>
                  <div className="request-content">
                    <h3><Link className="member-name-link" to={`/users/${request.userId}`}>{applicantName}</Link></h3>
                    <p>Requested to join <strong>{request.teamName || myTeam.name}</strong>.</p>
                    <span className="request-status pending">Pending</span>
                  </div>
                  <div className="button-row">
                    <button type="button" className="button danger-outline" disabled={action === request.id} onClick={() => respond(request.id, false)}>Reject</button>
                    <button type="button" className="button success" disabled={action === request.id} onClick={() => respond(request.id, true)}>Accept</button>
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </section>
    </>
  );
}
