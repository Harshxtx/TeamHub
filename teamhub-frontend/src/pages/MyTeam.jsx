import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import PageHeader from "../components/PageHeader";
import Loading from "../components/Loading";
import EmptyState from "../components/EmptyState";
import { teamApi } from "../api/api";
import { useAuth } from "../context/AuthContext";

export default function MyTeam() {
  const [team, setTeam] = useState(null);
  const [loading, setLoading] = useState(true);
  const [leaving, setLeaving] = useState(false);
  const { user } = useAuth();

  useEffect(() => {
    let alive = true;

    async function load() {
      try {
        const response = await teamApi.getMine();
        if (alive) setTeam(response.data || null);
      } catch (err) {
        if (alive && err.response?.status === 404) setTeam(null);
        else if (alive) setTeam(null);
      } finally {
        if (alive) setLoading(false);
      }
    }

    load();
    return () => { alive = false; };
  }, []);

  async function leaveTeam() {
    if (!window.confirm("Leave this team? You can join another team afterward.")) return;

    setLeaving(true);
    try {
      await teamApi.leave(team.id);
      setTeam(null);
    } catch {
      // TeamDetails provides the same action with a detailed server error.
    } finally {
      setLeaving(false);
    }
  }

  if (loading) return <Loading />;

  const isLeader = team && Number(team.leaderId) === Number(user?.id);

  return (
    <>
      <PageHeader title="My Team" subtitle="View your current team and its details." />
      {team ? (
        <div className="panel my-team-card">
          <div className="team-avatar large">{(team.name || "T").charAt(0).toUpperCase()}</div>
          <div>
            <h2>{team.name}</h2>
            <p>{team.description || "No description."}</p>
            <p className="muted">{team.memberCount ?? 0}/{team.teamSize ?? "?"} members</p>
            <div className="button-row">
              <Link className="button primary" to={`/teams/${team.id}`}>View Team</Link>
              {!isLeader && (
                <button type="button" className="button danger-outline" onClick={leaveTeam} disabled={leaving}>
                  {leaving ? "Leaving..." : "Leave Team"}
                </button>
              )}
            </div>
          </div>
        </div>
      ) : (
        <EmptyState
          title="You are not in a team yet"
          text="Discover open teams or create your own."
          action={<div className="button-row"><Link className="button primary" to="/discover">Discover Teams</Link><Link className="button secondary" to="/create-team">Create Team</Link></div>}
        />
      )}
    </>
  );
}
