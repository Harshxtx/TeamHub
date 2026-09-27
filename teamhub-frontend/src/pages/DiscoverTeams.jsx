import { useEffect, useMemo, useState } from "react";
import PageHeader from "../components/PageHeader";
import TeamCard from "../components/TeamCard";
import Loading from "../components/Loading";
import EmptyState from "../components/EmptyState";
import { teamApi } from "../api/api";

export default function DiscoverTeams() {
  const [teams, setTeams] = useState([]);
  const [query, setQuery] = useState("");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    teamApi.getAll()
      .then((response) => setTeams(response.data || []))
      .catch((err) => setError(err.response?.data?.message || "Could not load teams."))
      .finally(() => setLoading(false));
  }, []);

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    if (!q) return teams;
    return teams.filter((team) => {
      const skills = [...(team.skills || []), ...(team.techStack || []), ...(team.requirements || [])]
        .map((s) => typeof s === "string" ? s : s.name)
        .join(" ");
      return `${team.name || ""} ${team.description || ""} ${skills}`.toLowerCase().includes(q);
    });
  }, [teams, query]);

  return (
    <>
      <PageHeader title="Discover Teams" subtitle="Find teams that match your skills and interests." />
      <div className="search-panel">
        <input
          className="search-input"
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          placeholder="Search team name, skills, or tech stack..."
        />
      </div>

      {error && <div className="alert error">{error}</div>}
      {loading ? <Loading /> : filtered.length === 0 ? (
        <EmptyState title="No teams found" text={query ? "Try a different search." : "There are no teams to show yet."} />
      ) : (
        <div className="stack-list">
          {filtered.map((team) => <TeamCard key={team.id} team={team} />)}
        </div>
      )}
    </>
  );
}