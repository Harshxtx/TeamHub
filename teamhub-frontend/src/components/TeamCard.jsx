import { Link } from "react-router-dom";

export default function TeamCard({ team, match, matchedRequirements = [] }) {
  const members = team.memberCount ?? "?";
  const capacity = team.teamSize ?? "?";
  const requirements = team.requirements || team.matchedRequirements || [];
  const matchedSet = new Set(matchedRequirements.map((requirement) => String(requirement).trim().toLowerCase()));

  return (
    <div className="team-card">
      <div className="team-card-main">
        <div className="team-avatar">{(team.name || "T").charAt(0).toUpperCase()}</div>
        <div className="team-card-info">
          <div className="team-card-title-row">
            <h3>{team.name}</h3>
            {match != null && <span className="match-badge">{match}% match</span>}
          </div>
          <p>{team.description || "A TeamHub team looking for motivated members."}</p>
          {requirements.length > 0 && (
            <div className="team-wants">
              <strong>Looking for:</strong>
              <div className="tag-row">
                {requirements.slice(0, 5).map((requirement, index) => (
                  <span className={`tag ${matchedSet.has(String(requirement).trim().toLowerCase()) ? "matched" : ""}`} key={index}>{requirement}</span>
                ))}
              </div>
            </div>
          )}
          <div className="team-card-meta">{members}/{capacity} members</div>
        </div>
      </div>
      <Link className="button secondary small" to={`/teams/${team.id}`}>View Team</Link>
    </div>
  );
}
