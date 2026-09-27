import { useEffect, useState } from "react";
import { ArrowRight, Search, PlusCircle, Users } from "lucide-react";
import { Link } from "react-router-dom";
import PageHeader from "../components/PageHeader";
import TeamCard from "../components/TeamCard";
import Loading from "../components/Loading";
import { userApi, teamApi } from "../api/api";
import { useAuth } from "../context/AuthContext";

export default function Home() {
  const { user, setUser } = useAuth();
  const [teams, setTeams] = useState([]);
  const [loading, setLoading] = useState(true);
  const [myTeam, setMyTeam] = useState(null);

  useEffect(() => {
    let alive = true;
    async function load() {
      try {
        if (user?.id) {
          const [recommendationResult, myTeamResult] = await Promise.allSettled([
            userApi.recommendations(user.id),
            teamApi.getMine(),
          ]);

          if (alive) {
            if (recommendationResult.status === "fulfilled") {
              setTeams(recommendationResult.value.data || []);
            } else {
              setTeams([]);
            }

            if (myTeamResult.status === "fulfilled") {
              setMyTeam(myTeamResult.value.data || null);
            } else {
              setMyTeam(null);
            }
          }
        } else {
          if (alive) {
            setTeams([]);
            setMyTeam(null);
          }
        }
      } catch {
        if (alive) setTeams([]);
      } finally {
        if (alive) setLoading(false);
      }
    }
    load();
    return () => { alive = false; };
  }, [user?.id]);

  const skills = user?.skills || [];

  return (
    <>
      <PageHeader
        title={`Hello, ${user?.name || "Student"} 👋`}
        subtitle="Find the right team or create your own."
      />

      <div className="quick-grid">
        <Link to="/discover" className="quick-card">
          <div className="quick-icon blue"><Search size={22} /></div>
          <div><h3>Find Teams</h3><p>Discover teams looking for members with your skills.</p></div>
          <ArrowRight />
        </Link>
        <Link to={myTeam ? "/my-team" : "/create-team"} className="quick-card">
          <div className="quick-icon green"><PlusCircle size={22} /></div>
          <div>
            <h3>{myTeam ? "My Team" : "Create Team"}</h3>
            <p>{myTeam ? "You already belong to a team." : "Start your own team and invite members."}</p>
          </div>
          <ArrowRight />
        </Link>
        <Link to="/my-team" className="quick-card">
          <div className="quick-icon purple"><Users size={22} /></div>
          <div><h3>My Team</h3><p>View and manage your current team.</p></div>
          <ArrowRight />
        </Link>
      </div>

      <div className="section-heading">
        <div>
          <h2>Recommended Teams for You</h2>
          <p className="muted">Based on the skills in your profile.</p>
        </div>
        <Link to="/discover" className="text-link">View all</Link>
      </div>

      {skills.length === 0 && (
        <div className="info-banner">
          You haven't added any skills yet. <Link to="/profile">Complete your profile</Link> to get better team recommendations.
        </div>
      )}

      {loading ? <Loading /> : skills.length === 0 ? (
        <div className="empty-state compact">
          <h3>Add your skills to get recommendations</h3>
          <p>Once you add skills to your profile, TeamHub will show teams that match them.</p>
          <Link className="button primary" to="/profile">Complete Profile</Link>
        </div>
      ) : teams.length === 0 ? (
        <div className="empty-state compact">
          <h3>No matching recommendations yet</h3>
          <p>Explore all open teams or add more skills to your profile.</p>
          <Link className="button primary" to="/discover">Discover Teams</Link>
        </div>
      ) : (
        <div className="team-grid">
          {teams.slice(0, 6).map((item, index) => {
            const team = item.team || {
              id: item.teamId,
              name: item.teamName,
              description: item.description,
              teamSize: item.teamSize,
              memberCount: item.memberCount,
              requirements: item.requirements || item.matchedRequirements || [],
            };
            return (
              <TeamCard
                key={team.id || index}
                team={team}
                match={item.matchPercentage ?? item.match ?? null}
                matchedRequirements={item.matchedRequirements || []}
              />
            );
          })}
        </div>
      )}
    </>
  );
}