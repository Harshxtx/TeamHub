import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { ArrowLeft, Users, Pencil, Trash2, Plus, X } from "lucide-react";
import PageHeader from "../components/PageHeader";
import Loading from "../components/Loading";
import { joinRequestApi, requirementApi, teamApi } from "../api/api";
import { useAuth } from "../context/AuthContext";

export default function TeamDetails() {
  const { teamId } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();

  const [team, setTeam] = useState(null);
  const [requirements, setRequirements] = useState([]);
  const [members, setMembers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [sending, setSending] = useState(false);
  const [editing, setEditing] = useState(false);
  const [saving, setSaving] = useState(false);
  const [deleting, setDeleting] = useState(false);
  const [teamForm, setTeamForm] = useState({ name: "", description: "", teamSize: "" });
  const [requirementForm, setRequirementForm] = useState({ requirement: "" });
  const [addingRequirement, setAddingRequirement] = useState(false);
  const [editingRequirementId, setEditingRequirementId] = useState(null);
  const [requirementEditForm, setRequirementEditForm] = useState({ requirement: "" });

  async function loadTeam() {
    setError("");
    try {
      const [teamRes, reqRes, membersRes] = await Promise.allSettled([
        teamApi.getById(teamId),
        requirementApi.getByTeam(teamId),
        teamApi.members(teamId),
      ]);

      if (teamRes.status === "fulfilled") {
        setTeam(teamRes.value.data);
        setTeamForm({
          name: teamRes.value.data?.name || "",
          description: teamRes.value.data?.description || "",
          teamSize: teamRes.value.data?.teamSize ?? "",
        });
      } else {
        setTeam(null);
      }

      if (reqRes.status === "fulfilled") setRequirements(reqRes.value.data || []);
      if (membersRes.status === "fulfilled") setMembers(membersRes.value.data || []);
    } catch {
      setError("Could not load team details.");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadTeam();
  }, [teamId]);

  async function requestJoin() {
    setMessage("");
    setError("");
    setSending(true);
    try {
      await joinRequestApi.create({ teamId: Number(teamId) });
      setMessage("Join request sent successfully.");
    } catch (err) {
      setError(err.response?.data?.message || "Could not send join request.");
    } finally {
      setSending(false);
    }
  }

  async function saveTeam(e) {
    e.preventDefault();
    setMessage("");
    setError("");
    setSaving(true);
    try {
      const response = await teamApi.update(teamId, {
        name: teamForm.name,
        description: teamForm.description,
        teamSize: Number(teamForm.teamSize),
      });
      setTeam(response.data);
      setEditing(false);
      setMessage("Team updated successfully.");
      await loadTeam();
    } catch (err) {
      setError(err.response?.data?.message || "Could not update the team.");
    } finally {
      setSaving(false);
    }
  }

  async function deleteTeam() {
    if (!window.confirm("Delete this team? This cannot be undone.")) return;

    setDeleting(true);
    setError("");
    try {
      await teamApi.delete(teamId);
      navigate("/my-team");
    } catch (err) {
      setError(err.response?.data?.message || "Could not delete the team.");
      setDeleting(false);
    }
  }

  async function addRequirement(e) {
    e.preventDefault();
    if (!requirementForm.requirement.trim()) return;

    setAddingRequirement(true);
    setError("");
    try {
      await requirementApi.create({
        teamId: Number(teamId),
        requirement: requirementForm.requirement.trim(),
      });
      setRequirementForm({ requirement: "" });
      setMessage("Requirement added successfully.");
      await loadTeam();
    } catch (err) {
      setError(err.response?.data?.message || "Could not add requirement.");
    } finally {
      setAddingRequirement(false);
    }
  }

  function startRequirementEdit(requirement) {
    setEditingRequirementId(requirement.id);
    setRequirementEditForm({
      requirement: requirement.requirement || "",
    });
  }

  async function saveRequirement(requirementId) {
    setError("");
    try {
      await requirementApi.update(requirementId, {
        teamId: Number(teamId),
        requirement: requirementEditForm.requirement.trim(),
      });
      setEditingRequirementId(null);
      setMessage("Requirement updated successfully.");
      await loadTeam();
    } catch (err) {
      setError(err.response?.data?.message || "Could not update requirement.");
    }
  }

  async function leaveTeam() {
    if (!window.confirm("Leave this team? You can join another team afterward.")) return;

    setError("");
    try {
      await teamApi.leave(teamId);
      navigate("/my-team");
    } catch (err) {
      setError(err.response?.data?.message || "Could not leave the team.");
    }
  }

  async function removeMember(userId, name) {
    if (!window.confirm(`Remove ${name} from the team?`)) return;
    setError("");
    try {
      await teamApi.removeMember(teamId, userId);
      setMessage(`${name} was removed from the team.`);
      await loadTeam();
    } catch (err) {
      setError(err.response?.data?.message || "Could not remove the member.");
    }
  }

  async function deleteRequirement(requirementId) {
    if (!window.confirm("Delete this requirement?")) return;

    setError("");
    try {
      await requirementApi.delete(requirementId);
      setMessage("Requirement deleted successfully.");
      await loadTeam();
    } catch (err) {
      setError(err.response?.data?.message || "Could not delete requirement.");
    }
  }

  if (loading) return <Loading />;
  if (!team) return <div className="alert error">{error || "Team not found."}</div>;

  const currentMember = members.find((member) => {
    const memberId = member.userId ?? member.user?.id ?? member.id;
    return Number(memberId) === Number(user?.id);
  });
  const isLeader = Number(team.leaderId) === Number(user?.id);
  const isFull = team.teamSize != null && members.length >= team.teamSize;

  let joinButtonText = "Join Request";
  if (isLeader) joinButtonText = "Your Team";
  else if (currentMember) joinButtonText = "Already a Member";
  else if (isFull) joinButtonText = "Team Full";

  return (
    <>
      <Link to="/discover" className="back-link"><ArrowLeft size={16} /> Back to Discover Teams</Link>

      <PageHeader
        title={team.name}
        subtitle={team.description || "TeamHub project team"}
        action={
          isLeader ? (
            <div className="button-row">
              <button type="button" className="button secondary" onClick={() => setEditing((value) => !value)}>
                {editing ? <X size={16} /> : <Pencil size={16} />}
                {editing ? "Cancel Edit" : "Edit Team"}
              </button>
              <button type="button" className="button danger" onClick={deleteTeam} disabled={deleting}>
                <Trash2 size={16} />
                {deleting ? "Deleting..." : "Delete Team"}
              </button>
            </div>
          ) : currentMember ? (
            <button type="button" className="button danger-outline" onClick={leaveTeam}>
              Leave Team
            </button>
          ) : (
            <button className="button primary" onClick={requestJoin} disabled={sending || isFull}>
              {sending ? "Sending..." : joinButtonText}
            </button>
          )
        }
      />

      {message && <div className="alert success">{message}</div>}
      {error && <div className="alert error">{error}</div>}

      {editing && isLeader && (
        <form className="panel form-panel" onSubmit={saveTeam}>
          <h2>Edit Team</h2>
          <label>Team name</label>
          <input
            required
            value={teamForm.name}
            onChange={(e) => setTeamForm({ ...teamForm, name: e.target.value })}
          />
          <label>Description</label>
          <textarea
            rows="4"
            value={teamForm.description}
            onChange={(e) => setTeamForm({ ...teamForm, description: e.target.value })}
          />
          <label>Team size</label>
          <input
            type="number"
            required
            min={members.length || 1}
            value={teamForm.teamSize}
            onChange={(e) => setTeamForm({ ...teamForm, teamSize: e.target.value })}
          />
          <div className="button-row">
            <button type="submit" className="button primary" disabled={saving}>
              {saving ? "Saving..." : "Save Changes"}
            </button>
            <button type="button" className="button secondary" onClick={() => setEditing(false)}>
              Cancel
            </button>
          </div>
        </form>
      )}

      <div className="detail-grid">
        <section className="panel">
          <h2>About this team</h2>
          <p>{team.description || "No description provided."}</p>
          <p className="muted">{members.length}/{team.teamSize ?? "?"} members</p>

          <h3>Current members</h3>
          {members.length === 0 ? <p className="muted">No member information available.</p> : (
            <div className="member-list">
              {members.map((member, i) => {
                const name = member.userName || member.user?.name || "Member";
                const role = member.teamRole || member.role || "MEMBER";
                return (
                  <div className="member-row" key={member.userId || member.id || i}>
                    <span className="avatar">{name.charAt(0).toUpperCase()}</span>
                    <div className="member-info">
                      <Link className="member-name-link" to={`/users/${member.userId}`}>{name}</Link>
                      <small>{role.charAt(0) + role.slice(1).toLowerCase()}</small>
                    </div>
                    {isLeader && role !== "LEADER" && (
                      <button type="button" className="button small danger-outline" onClick={() => removeMember(member.userId, name)}>Remove</button>
                    )}
                  </div>
                );
              })}
            </div>
          )}
        </section>

        <aside className="panel">
          <h2><Users size={19} /> Requirements</h2>

          {isLeader && (
            <form className="requirement-form" onSubmit={addRequirement}>
              <input
                placeholder="e.g. React developer"
                value={requirementForm.requirement}
                onChange={(e) => setRequirementForm({ ...requirementForm, requirement: e.target.value })}
              />
              <button className="button primary" disabled={addingRequirement}>
                <Plus size={16} /> {addingRequirement ? "Adding..." : "Add"}
              </button>
            </form>
          )}

          {requirements.length === 0 ? <p className="muted">No requirements added.</p> : (
            <div className="requirements-list">
              {requirements.map((r) => (
                <div className="requirement" key={r.id}>
                  {editingRequirementId === r.id ? (
                    <div className="requirement-edit">
                      <input
                        value={requirementEditForm.requirement}
                        onChange={(e) => setRequirementEditForm({ ...requirementEditForm, requirement: e.target.value })}
                      />
                      <div className="button-row">
                        <button type="button" className="button primary" onClick={() => saveRequirement(r.id)}>Save</button>
                        <button type="button" className="button secondary" onClick={() => setEditingRequirementId(null)}>Cancel</button>
                      </div>
                    </div>
                  ) : (
                    <>
                      <span>
                        <strong>{r.requirement}</strong>
                      </span>
                      {isLeader && (
                        <span className="button-row">
                          <button type="button" className="button small secondary" onClick={() => startRequirementEdit(r)}>Edit</button>
                          <button type="button" className="button small danger" onClick={() => deleteRequirement(r.id)}>Delete</button>
                        </span>
                      )}
                    </>
                  )}
                </div>
              ))}
            </div>
          )}
        </aside>
      </div>
    </>
  );
}
