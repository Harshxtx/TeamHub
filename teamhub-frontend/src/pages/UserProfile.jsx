import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import PageHeader from "../components/PageHeader";
import Loading from "../components/Loading";
import { userApi } from "../api/api";

export default function UserProfile() {
  const { userId } = useParams();
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    userApi.getById(userId)
      .then((response) => setProfile(response.data))
      .catch((err) => setError(err.response?.data?.message || "Could not load profile."))
      .finally(() => setLoading(false));
  }, [userId]);

  if (loading) return <Loading />;
  if (!profile) return <div className="alert error">{error || "Profile not found."}</div>;

  const details = [["College", profile.collegeName], ["Course", profile.course], ["Branch", profile.branch], ["Section", profile.section], ["Roll number", profile.rollNo]];

  return (
    <>
      <PageHeader title="Member Profile" subtitle="View this TeamHub member's profile." />
      <div className="profile-layout">
        <section className="panel profile-main">
          <div className="profile-heading">
            <div className="avatar xlarge">{(profile.name || "U").charAt(0).toUpperCase()}</div>
            <div><h2>{profile.name || "Student"}</h2><p>{profile.email || ""}</p></div>
          </div>
          {profile.bio && <><h3>About</h3><p>{profile.bio}</p></>}
          <div className="form-grid">
            {details.filter(([, value]) => value).map(([label, value]) => <div key={label}><label>{label}</label><p>{value}</p></div>)}
          </div>
        </section>
        <aside className="panel">
          <h2>Skills</h2>
          <div className="tag-row large-tags">
            {(profile.skills || []).length === 0 ? <span className="muted">No skills added.</span> : profile.skills.map((skill) => <span className="tag" key={skill.id}>{skill.name}</span>)}
          </div>
        </aside>
      </div>
    </>
  );
}
