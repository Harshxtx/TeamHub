import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import PageHeader from "../components/PageHeader";
import { teamApi } from "../api/api";
import Loading from "../components/Loading";
import { Link } from "react-router-dom";

export default function CreateTeam() {
  const navigate = useNavigate();

  const [form, setForm] = useState({
    name: "",
    description: "",
    teamSize: "",
  });

  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const [checkingTeam, setCheckingTeam] = useState(true);
  const [existingTeam, setExistingTeam] = useState(null);

  useEffect(() => {
    let alive = true;
    teamApi.getMine()
      .then((response) => {
        if (alive) setExistingTeam(response.data || null);
      })
      .catch((err) => {
        // 404 means the user is not currently in a team.
        if (err.response?.status !== 404 && alive) {
          setError(err.response?.data?.message || "Could not check your current team.");
        }
      })
      .finally(() => {
        if (alive) setCheckingTeam(false);
      });

    return () => { alive = false; };
  }, []);

  async function submit(e) {
    e.preventDefault();
    setError("");
    setLoading(true);

    try {
      const response = await teamApi.create({
        name: form.name,
        description: form.description,
        teamSize: Number(form.teamSize),
      });

      const id = response.data?.id;

      navigate(id ? `/teams/${id}` : "/my-team");
    } catch (err) {
      setError(
          err.response?.data?.message || "Could not create the team."
      );
    } finally {
      setLoading(false);
    }
  }

  if (checkingTeam) return <Loading />;

  if (existingTeam) {
    return (
      <>
        <PageHeader
          title="You already have a team"
          subtitle="Each student can belong to one team at a time."
        />
        <div className="panel form-panel narrow">
          <h2>{existingTeam.name}</h2>
          <p>{existingTeam.description || "You are already a member of this team."}</p>
          <div className="button-row">
            <Link className="button primary" to={`/teams/${existingTeam.id}`}>View Team</Link>
            <Link className="button secondary" to="/my-team">My Team</Link>
          </div>
        </div>
      </>
    );
  }

  return (
      <>
        <PageHeader
            title="Create New Team"
            subtitle="Create your team first, then add requirements."
        />

        <form className="panel form-panel narrow" onSubmit={submit}>
          {error && <div className="alert error">{error}</div>}

          <label>Team name</label>

          <input
              required
              value={form.name}
              onChange={(e) =>
                  setForm({ ...form, name: e.target.value })
              }
              placeholder="Enter team name"
          />

          <label>Description</label>

          <textarea
              rows="6"
              value={form.description}
              onChange={(e) =>
                  setForm({ ...form, description: e.target.value })
              }
              placeholder="Tell others about your team and project..."
          />

          <label>Team size</label>

          <input
              type="number"
              required
              min="1"
              value={form.teamSize}
              onChange={(e) =>
                  setForm({ ...form, teamSize: e.target.value })
              }
              placeholder="Enter maximum team size"
          />

          <button
              className="button primary"
              disabled={loading}
          >
            {loading ? "Creating..." : "Create Team"}
          </button>
        </form>
      </>
  );
}