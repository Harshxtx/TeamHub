import { useEffect, useState } from "react";
import PageHeader from "../components/PageHeader";
import Loading from "../components/Loading";
import { userApi, skillApi } from "../api/api";
import { useAuth } from "../context/AuthContext";

const fields = [
  ["name", "Full name"],
  ["collegeName", "College"],
  ["course", "Course"],
  ["branch", "Branch"],
  ["section", "Section"],
  ["rollNo", "Roll number"],
];

export default function Profile() {
  const { user, setUser } = useAuth()
  const [availableSkills, setAvailableSkills] = useState([]);
  const [form, setForm] = useState({});
  const [editing, setEditing] = useState(false);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [newSkill, setNewSkill] = useState("");
  const [addingSkill, setAddingSkill] = useState(false);
  const [showCustomSkillForm, setShowCustomSkillForm] = useState(false)

  useEffect(() => {
    async function load() {
      if (!user?.id) {
        setLoading(false);
        return;
      }

      try {
        const response = await userApi.getById(user.id);

        const skillsResponse = await skillApi.getAll();

        console.log("SKILLS RESPONSE:", skillsResponse.data);

        setForm(response.data || user);
        setUser(response.data || user);
        setAvailableSkills(skillsResponse.data || []);
      }
      catch {
        setForm(user || {});
      }
      finally {
        setLoading(false);
      }
    }

    load();
  }, [user?.id]);

  if (loading) return <Loading />;

  async function save(e) {
    e.preventDefault();
    setSaving(true);
    setMessage("");
    setError("");
    try {
      const response = await userApi.update(user.id, {
        name: form.name,
        collegeName: form.collegeName,
        course: form.course,
        branch: form.branch,
        section: form.section,
        rollNo: form.rollNo,
        bio: form.bio,
        skillIds: form.skills?.map((s) => s.id),
      });
      const updated = response.data || form;
      setForm(updated);
      setUser(updated);

      setEditing(false);
      setShowCustomSkillForm(false);
      setNewSkill("");

      setMessage("Profile updated successfully.");
    } catch (err) {
      setError(err.response?.data?.message || "Could not update your profile.");
    } finally {
      setSaving(false);
    }
  }

  async function addCustomSkill() {
    if (!newSkill.trim()) return;

    setAddingSkill(true);
    setMessage("");
    setError("");

    try {
      const response = await skillApi.create({
        name: newSkill.trim(),
      });

      const createdSkill = response.data;

      setForm({
        ...form,
        skills: [...(form.skills || []), createdSkill],
      });

      setNewSkill("");
      setShowCustomSkillForm(false);
      setMessage("Custom skill added successfully.");
    }
    catch (err) {
      setError(
          err.response?.data?.message || "Could not add custom skill."
      );
    }
    finally {
      setAddingSkill(false);
    }
  }

  return (
    <>
      <PageHeader
        title="Profile"
        subtitle="Complete and edit your profile information."
        action={
            !editing && (
                <button
                    className="button primary"
                    onClick={() => {
                      setShowCustomSkillForm(false);
                      setNewSkill("");
                      setEditing(true);
                    }}
                >
                  Edit Profile
                </button>
            )
        }
      />

      {message && <div className="alert success">{message}</div>}
      {error && <div className="alert error">{error}</div>}

      <form className="profile-layout" onSubmit={save}>
        <section className="panel profile-main">
          <div className="profile-heading">
            <div className="avatar xlarge">{(form.name || "U").charAt(0).toUpperCase()}</div>
            <div>
              <h2>{form.name || "Student"}</h2>
              <p>{form.email}</p>
            </div>
          </div>

          <div className="form-grid">
            {fields.map(([key, label]) => (
              <div key={key}>
                <label>{label}</label>
                <input
                  disabled={!editing}
                  value={form[key] || ""}
                  onChange={(e) => setForm({ ...form, [key]: e.target.value })}
                />
              </div>
            ))}
          </div>

          <label>Bio</label>
          <textarea
            disabled={!editing}
            rows="5"
            value={form.bio || ""}
            onChange={(e) => setForm({ ...form, bio: e.target.value })}
            placeholder="Tell teams a little about yourself..."
          />

          {editing && (
            <div className="button-row">
              <button
                  type="button"
                  className="button secondary"
                  onClick={() => {
                    setShowCustomSkillForm(false);
                    setNewSkill("");
                    setEditing(false);
                  }}
              >
                Cancel
              </button>
              <button className="button primary" disabled={saving}>{saving ? "Saving..." : "Save Changes"}</button>
            </div>
          )}
        </section>

        <aside className="panel">
          <h2>Skills</h2>

          {editing ? (
              <>
                <div className="tag-row large-tags">
                  {availableSkills.map((skill) => {
                    const selected = form.skills?.some(
                        (userSkill) => userSkill.id === skill.id
                    );

                    return (
                        <button
                            type="button"
                            key={skill.id}
                            className={`tag ${selected ? "selected" : ""}`}
                            onClick={() => {
                              const currentSkills = form.skills || [];

                              if (selected) {
                                setForm({
                                  ...form,
                                  skills: currentSkills.filter(
                                      (userSkill) => userSkill.id !== skill.id
                                  ),
                                });
                              } else {
                                setForm({
                                  ...form,
                                  skills: [...currentSkills, skill],
                                });
                              }
                            }}
                        >
                          {selected ? "✓ " : ""}
                          {skill.name}
                        </button>
                    );
                  })}
                </div>

                <div className="custom-skill-section">
                  {!showCustomSkillForm ? (
                      <button
                          type="button"
                          className="button secondary"
                          onClick={() => setShowCustomSkillForm(true)}
                      >
                        + Add Custom Skill
                      </button>
                  ) : (
                      <div className="custom-skill-form">
                        <input
                            type="text"
                            placeholder="Enter custom skill"
                            value={newSkill}
                            onChange={(e) => setNewSkill(e.target.value)}
                        />

                        <div className="custom-skill-buttons">
                          <button
                              type="button"
                              className="button primary"
                              onClick={addCustomSkill}
                              disabled={addingSkill || !newSkill.trim()}
                          >
                            {addingSkill ? "Adding..." : "Add Skill"}
                          </button>

                          <button
                              type="button"
                              className="button secondary"
                              onClick={() => {
                                setNewSkill("");
                                setShowCustomSkillForm(false);
                              }}
                          >
                            Cancel
                          </button>
                        </div>
                      </div>
                  )}
                </div>
              </>
          ) : (
              <>
                {form.skills?.length ? (
                    <div className="tag-row large-tags">
                      {form.skills.map((skill) => (
                          <span className="tag" key={skill.id}>
            {skill.name}
          </span>
                      ))}
                    </div>
                ) : (
                    <p className="muted">No skills added yet.</p>
                )}
              </>
          )}
        </aside>
      </form>
    </>
  );
}